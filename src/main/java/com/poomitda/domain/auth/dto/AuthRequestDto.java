package com.poomitda.domain.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public final class AuthRequestDto {

  private AuthRequestDto() {}

  @Schema(description = "로그인 요청")
  public record LoginRequest(
      @Schema(
          description = "가입한 회원의 이메일",
          example = "user1-poomitda@example.com",
          format = "email",
          maxLength = 100,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @Email(message = "이메일 형식이 올바르지 않습니다.")
      @NotBlank(message = "이메일은 필수 입력 항목입니다.")
      @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
      String email,

      @Schema(
          description = "가입 시 설정한 비밀번호",
          example = "Example1234!",
          format = "password",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "비밀번호는 필수 입력 항목입니다.")
      String password
  ) {}
}