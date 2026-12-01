package com.poomitda.domain.member.dto;

import com.poomitda.global.constant.*;
import com.poomitda.global.request.PatchField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public final class MemberRequestDto {

  private MemberRequestDto() {}

  @Schema(description = "회원가입 요청")
  public record SignupRequest(
      @Schema(
          description = "가입할 이메일. 탈퇴 회원을 포함하여 중복될 수 없습니다.",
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
          description = "로그인에 사용할 비밀번호",
          example = "Example1234!",
          format = "password",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "비밀번호는 필수 입력 항목입니다.")
      String password,

      @Schema(
          description = "사용할 닉네임. 탈퇴 회원을 포함하여 중복될 수 없습니다.",
          example = "user1-poomitda",
          maxLength = 50,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "닉네임은 필수 입력 항목입니다.")
      @Size(max = 50, message = "닉네임은 50자 이하여야 합니다.")
      String nickname,

      @Schema(
          description = "선호 지역. 생략하거나 null을 전달하면 설정하지 않습니다.",
          example = "SEOUL",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      Region preferredRegion,

      @Schema(
          description = "선호 동물 종류. 생략하거나 null을 전달하면 설정하지 않습니다.",
          example = "DOG",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      Species preferredSpecies
  ) {}

  @Schema(description = "이메일 중복 확인 요청")
  public record CheckEmailRequest(
      @Schema(
          description = "중복 여부를 확인할 이메일",
          example = "user1-poomitda@example.com",
          format = "email",
          maxLength = 100,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @Email(message = "이메일 형식이 올바르지 않습니다.")
      @NotBlank(message = "이메일은 필수 입력 항목입니다.")
      @Size(max = 100, message = "이메일은 100자 이하여야 합니다.")
      String email
  ) {}

  @Schema(description = "닉네임 중복 확인 요청")
  public record CheckNicknameRequest(
      @Schema(
          description = "중복 여부를 확인할 닉네임",
          example = "user1-poomitda",
          maxLength = 50,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "닉네임은 필수 입력 항목입니다.")
      @Size(max = 50, message = "닉네임은 50자 이하여야 합니다.")
      String nickname
  ) {}

  @Schema(description = "내 정보 부분 수정 요청. 생략한 필드는 기존 값을 유지합니다.")
  public record UpdateMyInfoRequest(
      @Schema(
          description = "변경할 닉네임. 생략하면 유지하며 null이나 공백은 허용하지 않습니다. 최대 50자입니다.",
          implementation = String.class,
          example = "user1-poomitda-updated",
          minLength = 1,
          maxLength = 50,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      PatchField<
          @NotBlank(message = "닉네임은 null이거나 공백일 수 없습니다.")
          @Size(max = 50, message = "닉네임은 50자 이하여야 합니다.")
          String
      > nickname,

      @Schema(
          description = "변경할 선호 지역. 생략하면 유지하고 null을 전달하면 설정을 해제합니다.",
          implementation = Region.class,
          example = "BUSAN",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      PatchField<Region> preferredRegion,

      @Schema(
          description = "변경할 선호 동물 종류. 생략하면 유지하고 null을 전달하면 설정을 해제합니다.",
          implementation = Species.class,
          example = "CAT",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      PatchField<Species> preferredSpecies
  ) {}
}
