package com.letsgoip.photo;

import com.letsgoip.global.ApiException;
import com.letsgoip.global.TokenInterceptor;
import com.letsgoip.user.User;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 프로필 사진은 본인만 볼 수 있다. */
@RestController
@RequestMapping("/users/me/photo")
@RequiredArgsConstructor
public class PhotoController {

    private final UserPhotoRepository photoRepository;

    @Operation(summary = "내 프로필 사진", description = "사진이 없으면 image가 null이다.")
    @GetMapping
    public PhotoResponse get(@RequestAttribute(TokenInterceptor.USER) User user) {
        return new PhotoResponse(photoRepository.findById(user.getId()).map(UserPhoto::getImage).orElse(null));
    }

    @Operation(summary = "프로필 사진 바꾸기", description = "화면에서 작게 줄인 JPEG를 base64로 보낸다.")
    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void change(@RequestAttribute(TokenInterceptor.USER) User user, @Valid @RequestBody PhotoRequest request) {
        if (!isJpeg(request.image())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "이 사진은 쓸 수 없어요. 다른 사진을 골라주세요.");
        }
        photoRepository.save(new UserPhoto(user.getId(), request.image()));
    }

    @Operation(summary = "프로필 사진 지우기")
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void remove(@RequestAttribute(TokenInterceptor.USER) User user) {
        photoRepository.deleteAllByUserId(user.getId());
    }

    /** JPEG 파일은 항상 FF D8 FF로 시작한다. */
    private boolean isJpeg(byte[] image) {
        return image.length > 3 && image[0] == (byte) 0xFF && image[1] == (byte) 0xD8 && image[2] == (byte) 0xFF;
    }
}
