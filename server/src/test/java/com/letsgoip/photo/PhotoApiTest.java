package com.letsgoip.photo;

import static com.letsgoip.global.FixedClock.TODAY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.global.FixedClock;
import com.letsgoip.global.TestUsers;
import com.letsgoip.user.SchoolType;
import jakarta.persistence.EntityManager;
import java.util.Base64;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@Import({FixedClock.class, TestUsers.class})
@Transactional
class PhotoApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    TestUsers testUsers;
    @Autowired
    UserPhotoRepository photoRepository;
    @Autowired
    EntityManager entityManager;

    @BeforeEach
    void setUp() {
        testUsers.save("test-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
        testUsers.save("other-token", SchoolType.MEISTER, null, null, TODAY, TODAY.plusDays(30));
    }

    @Test
    void 사진을_넣고_바꾸고_지운다() throws Exception {
        photo("test-token").andExpect(status().isOk()).andExpect(jsonPath("$.image").isEmpty());

        send(jpeg(100)).andExpect(status().isNoContent());
        send(jpeg(UserPhoto.MAX_BYTES)).andExpect(status().isNoContent());
        photo("test-token").andExpect(jsonPath("$.image").value(encode(jpeg(UserPhoto.MAX_BYTES))));
        assertThat(photoRepository.count()).isEqualTo(1);

        mockMvc.perform(delete("/users/me/photo").header("X-User-Token", "test-token")).andExpect(status().isNoContent());
        photo("test-token").andExpect(jsonPath("$.image").isEmpty());
    }

    @Test
    void 사진은_본인만_볼_수_있다() throws Exception {
        send(jpeg(100)).andExpect(status().isNoContent());

        photo("other-token").andExpect(jsonPath("$.image").isEmpty());
        photo("wrong-token").andExpect(status().isUnauthorized());
    }

    @Test
    void 너무_크거나_사진이_아니면_안내한다() throws Exception {
        send(jpeg(UserPhoto.MAX_BYTES + 1)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("사진이 너무 커요. 다른 사진을 골라주세요."));
        send("<svg></svg>".getBytes()).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("이 사진은 쓸 수 없어요. 다른 사진을 골라주세요."));
        send(new byte[0]).andExpect(status().isBadRequest());
        assertThat(photoRepository.count()).isZero();
    }

    private byte[] jpeg(int size) {
        byte[] image = new byte[size];
        image[0] = (byte) 0xFF;
        image[1] = (byte) 0xD8;
        image[2] = (byte) 0xFF;
        return image;
    }

    private String encode(byte[] image) {
        return Base64.getEncoder().encodeToString(image);
    }

    private ResultActions send(byte[] image) throws Exception {
        return mockMvc.perform(put("/users/me/photo").header("X-User-Token", "test-token")
                .contentType(MediaType.APPLICATION_JSON).content("{\"image\": \"" + encode(image) + "\"}"));
    }

    /** DB에 저장된 값을 다시 읽는다. */
    private ResultActions photo(String token) throws Exception {
        entityManager.flush();
        entityManager.clear();
        return mockMvc.perform(get("/users/me/photo").header("X-User-Token", token));
    }
}
