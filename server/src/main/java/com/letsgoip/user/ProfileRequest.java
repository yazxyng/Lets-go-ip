package com.letsgoip.user;

import static com.letsgoip.user.SignupRequest.REGION;
import static com.letsgoip.user.SignupRequest.REGION_MESSAGE;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 마이페이지에서 이름과 거주 지역을 고칠 때 쓴다. */
public record ProfileRequest(
        @NotBlank(message = "이름을 적어주세요.")
        @Size(max = 20, message = "이름은 20자까지 쓸 수 있어요.") String name,
        @NotNull(message = REGION_MESSAGE)
        @Pattern(regexp = REGION, message = REGION_MESSAGE) String region) {

    /** 개인정보가 로그에 남지 않게 한다. */
    @Override
    public String toString() {
        return "ProfileRequest[]";
    }
}
