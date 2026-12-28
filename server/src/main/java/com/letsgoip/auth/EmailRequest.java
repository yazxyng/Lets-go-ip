package com.letsgoip.auth;

import com.letsgoip.user.SignupRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailRequest(
        @NotBlank(message = SignupRequest.EMAIL_MESSAGE)
        @Email(regexp = SignupRequest.EMAIL, message = SignupRequest.EMAIL_MESSAGE)
        @Size(max = 100, message = SignupRequest.EMAIL_MESSAGE) String email) {
}
