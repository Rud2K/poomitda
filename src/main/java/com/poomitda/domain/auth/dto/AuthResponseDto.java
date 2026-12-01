package com.poomitda.domain.auth.dto;

import com.poomitda.domain.member.entity.constant.MemberRole;
import io.swagger.v3.oas.annotations.media.Schema;

public final class AuthResponseDto {

  private AuthResponseDto() {}

  @Schema(description = "로그인 성공 응답 데이터")
  public record LoginResponse(
      @Schema(
          description = "발급된 Access Token",
          example = "example-access-token",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String accessToken,

      @Schema(
          description = "발급된 Refresh Token",
          example = "example-refresh-token",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String refreshToken,

      @Schema(
          description = "로그인한 회원의 ID",
          example = "3",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "로그인한 회원의 닉네임",
          example = "user1-poomitda",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname,

      @Schema(
          description = "로그인한 회원의 권한",
          example = "ROLE_USER",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      MemberRole role
  ) {}

  @Schema(description = "토큰 재발급 성공 응답 데이터")
  public record ReissueResponse(
      @Schema(
          description = "새로 발급된 Access Token",
          example = "example-reissued-access-token",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String accessToken,

      @Schema(
          description = "새로 발급된 Refresh Token. 이후 재발급에는 이 토큰을 사용합니다.",
          example = "example-reissued-refresh-token",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String refreshToken
  ) {}
}