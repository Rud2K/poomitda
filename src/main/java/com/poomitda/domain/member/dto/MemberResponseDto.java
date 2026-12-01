package com.poomitda.domain.member.dto;

import com.poomitda.domain.member.entity.constant.*;
import com.poomitda.global.constant.*;
import io.swagger.v3.oas.annotations.media.Schema;

public final class MemberResponseDto {

  private MemberResponseDto() {}

  @Schema(description = "회원가입 성공 응답 데이터")
  public record SignupResponse(
      @Schema(
          description = "가입한 회원의 ID",
          example = "3",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "가입한 회원의 이메일",
          example = "user1-poomitda@example.com",
          format = "email",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String email,

      @Schema(
          description = "가입한 회원의 닉네임",
          example = "user1-poomitda",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname
  ) {}

  @Schema(description = "내 정보 조회 응답 데이터")
  public record MyInfoResponse(
      @Schema(
          description = "회원 ID",
          example = "3",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "회원 이메일",
          example = "user1-poomitda@example.com",
          format = "email",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String email,

      @Schema(
          description = "회원 닉네임",
          example = "user1-poomitda",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname,

      @Schema(
          description = "선호 지역. 설정하지 않은 경우 null입니다.",
          example = "SEOUL",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Region preferredRegion,

      @Schema(
          description = "선호 동물 종류. 설정하지 않은 경우 null입니다.",
          example = "DOG",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Species preferredSpecies,

      @Schema(
          description = "회원 권한",
          example = "ROLE_USER",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      MemberRole role,

      @Schema(
          description = "회원 상태",
          example = "ACTIVE",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      MemberStatus status,

      @Schema(
          description = "평균 평점. 소수점 둘째 자리에서 반올림하며, 후기가 없으면 null입니다.",
          example = "4.5",
          types = {"number", "null"},
          format = "double",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Double averageRating,

      @Schema(
          description = "후기 수",
          example = "2",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int reviewCount
  ) {}

  @Schema(description = "내 정보 수정 성공 응답 데이터")
  public record UpdateMyInfoResponse(
      @Schema(
          description = "회원 ID",
          example = "3",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "수정 후 회원 닉네임",
          example = "user1-poomitda-updated",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname,

      @Schema(
          description = "수정 후 선호 지역. 설정하지 않은 경우 null입니다.",
          example = "BUSAN",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Region preferredRegion,

      @Schema(
          description = "수정 후 선호 동물 종류. 설정하지 않은 경우 null입니다.",
          example = "CAT",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Species preferredSpecies
  ) {}

  @Schema(description = "회원 공개 프로필 응답 데이터")
  public record PublicProfileResponse (
      @Schema(
          description = "조회한 회원의 ID",
          example = "3",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "회원 닉네임",
          example = "user1-poomitda",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname,

      @Schema(
          description = "회원 권한",
          example = "ROLE_USER",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      MemberRole role,

      @Schema(
          description = "회원이 작성한 공고 중 삭제되지 않은 공고 수. 모집 상태와 관계없이 집계합니다.",
          example = "0",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      long postCount,

      @Schema(
          description = "평균 평점. 소수점 둘째 자리에서 반올림하며, 후기가 없으면 null입니다.",
          example = "4.5",
          types = {"number", "null"},
          format = "double",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Double averageRating,

      @Schema(
          description = "후기 수",
          example = "2",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int reviewCount
  ) {}
}
