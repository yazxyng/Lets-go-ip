package com.letsgoip.school;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.letsgoip.user.SchoolType;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class SchoolApiTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    SchoolStore schoolStore;

    @Test
    void 학교_자료에_빠진_값이_없다() {
        assertThat(schoolStore.findAll()).hasSizeGreaterThan(500)
                .allSatisfy(school -> {
                    assertThat(school.name()).isNotBlank();
                    assertThat(school.type()).isNotNull();
                    assertThat(school.category()).isNotNull();
                    assertThat(school.address()).isNotBlank();
                    assertThat(school.foundation()).isNotNull();
                    assertThat(school.gender()).isNotNull();
                    assertThat(school.homepage()).matches("https?://[^/\\s]+.*");
                });
        assertThat(schoolStore.findAll()).extracting(School::region).containsOnlyElementsOf(Set.of("서울", "부산", "대구",
                "인천", "광주", "대전", "울산", "세종", "경기", "강원", "충북", "충남", "전북", "전남", "경북", "경남", "제주"));
    }

    @Test
    void 토큰_없이_이름으로_찾는다() throws Exception {
        mockMvc.perform(get("/schools").param("keyword", " 미림 마이스터고"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(1))
                .andExpect(jsonPath("$.schools[0].name").value("미림마이스터고등학교"))
                .andExpect(jsonPath("$.schools[0].type").value("MEISTER"));
        mockMvc.perform(get("/schools").param("keyword", "경민it"))
                .andExpect(jsonPath("$.schools[*].name").value(hasItem("경민IT고등학교")));
    }

    @Test
    void 학과_이름으로도_찾는다() throws Exception {
        mockMvc.perform(get("/schools").param("keyword", "임베디드 소프트웨어").param("region", "대전"))
                .andExpect(jsonPath("$.schools[*].name").value(hasItem("대덕소프트웨어마이스터고등학교")))
                .andExpect(jsonPath("$.schools[0].departments").isNotEmpty());
    }

    @Test
    void 분야로_찾는다() throws Exception {
        long expected = schoolStore.findAll().stream().filter(school -> school.hasField(Field.ROBOT)).count();
        mockMvc.perform(get("/schools").param("field", "ROBOT")).andExpect(jsonPath("$.totalCount").value(expected));
        mockMvc.perform(get("/schools").param("field", "없는 분야")).andExpect(status().isBadRequest());

        mockMvc.perform(get("/schools/fields")).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(Field.values().length)))
                .andExpect(jsonPath("$[0].field").value("SOFTWARE"))
                .andExpect(jsonPath("$[0].label").value("SW·AI"))
                .andExpect(jsonPath("$[*].schoolCount").value(everyItem(greaterThan(0))));
    }

    @Test
    void 학과_자료가_거의_모든_학교에_있고_대부분_분야가_정해진다() {
        assertThat(schoolStore.findAll()).filteredOn(school -> school.departments().isEmpty()).hasSizeLessThan(5);
        List<String> names = schoolStore.findAll().stream().flatMap(school -> school.departments().stream())
                .distinct().toList();
        assertThat(names).noneMatch(name -> name.contains("공통과정"));
        assertThat(names).filteredOn(name -> Arrays.stream(Field.values()).noneMatch(field -> field.matches(name)))
                .hasSizeLessThan(names.size() / 50);
    }

    @Test
    void 조건을_함께_쓴다() throws Exception {
        long expected = schoolStore.findAll().stream().filter(school -> school.region().equals("부산")
                && school.type() == SchoolType.MEISTER && school.category() == SchoolCategory.INDUSTRY).count();
        assertThat(expected).isPositive();

        mockMvc.perform(get("/schools").param("region", "부산").param("type", "MEISTER").param("category", "INDUSTRY"))
                .andExpect(jsonPath("$.totalCount").value(expected))
                .andExpect(jsonPath("$.schools[*].region").value(everyItem(is("부산"))));
    }

    @Test
    void 나눠서_보여준다() throws Exception {
        mockMvc.perform(get("/schools")).andExpect(jsonPath("$.schools", hasSize(20)))
                .andExpect(jsonPath("$.totalCount").value(schoolStore.findAll().size()));
        mockMvc.perform(get("/schools").param("page", "1").param("size", "5"))
                .andExpect(jsonPath("$.schools", hasSize(5)))
                .andExpect(jsonPath("$.schools[0].id").value(schoolStore.findAll().get(5).id()));
        mockMvc.perform(get("/schools").param("page", "999")).andExpect(jsonPath("$.schools", hasSize(0)));
        mockMvc.perform(get("/schools").param("size", "51")).andExpect(status().isBadRequest());
    }

    @Test
    void 없는_이름은_빈_목록을_준다() throws Exception {
        mockMvc.perform(get("/schools").param("keyword", "없는학교이름")).andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCount").value(0));
    }

    @Test
    void 상세_정보를_보여준다() throws Exception {
        School school = schoolStore.findAll().get(0);
        mockMvc.perform(get("/schools/" + school.id())).andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(school.name()))
                .andExpect(jsonPath("$.homepage").value(school.homepage()));
        mockMvc.perform(get("/schools/99999")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }
}
