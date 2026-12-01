package com.poomitda.domain.matching.dto;

import com.poomitda.domain.matching.entity.constant.*;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public final class ApplicationRequestDto {

  private ApplicationRequestDto() {}

  @Schema(description = "입양 또는 임시보호 신청 생성 요청")
  public record CreateApplicationRequest(
      @Schema(
          description = "신청할 공고의 ID. 양수여야 합니다.",
          example = "1",
          minimum = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "공고 ID는 필수 입력 항목입니다.")
      @Positive(message = "공고 ID는 양수여야 합니다.")
      Long postId,

      @Schema(
          description = "신청자의 직업. 공백만 입력할 수 없습니다.",
          example = "회사원",
          maxLength = 50,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "직업은 필수 입력 항목입니다.")
      @Size(max = 50, message = "직업은 50자 이하여야 합니다.")
      String occupation,

      @Schema(
          description = "신청자의 주거 형태",
          example = "APARTMENT",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "주거 형태는 필수 입력 항목입니다.")
      HousingType housingType,

      @Schema(
          description = "주거 소유 형태. 전세 또는 월세이면 임대인 동의 여부를 반드시 입력해야 합니다.",
          example = "JEONSE",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "주거 소유 형태는 필수 입력 항목입니다.")
      HousingOwnership housingOwnership,

      @Schema(
          description = "임대인의 반려동물 양육 동의 여부. "
              + "JEONSE 또는 MONTHLY_RENT이면 true 또는 false 입력이 필수입니다. "
              + "OWNED 또는 OTHER이면 생략하거나 null을 전달할 수 있습니다.",
          example = "true",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      Boolean isLandlordAgreed,

      @Schema(
          description = "마당 또는 발코니 보유 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "마당 또는 발코니 보유 여부는 필수 입력 항목입니다.")
      Boolean hasYardOrBalcony,

      @Schema(
          description = "하루 평균 집을 비우는 시간. 0~24시간의 정수입니다.",
          example = "8",
          minimum = "0",
          maximum = "24",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "하루 평균 부재 시간은 필수 입력 항목입니다.")
      @Min(value = 0, message = "하루 평균 부재 시간은 0시간 이상이어야 합니다.")
      @Max(value = 24, message = "하루 평균 부재 시간은 24시간 이하여야 합니다.")
      Integer timeAwayPerDay,

      @Schema(
          description = "가족 수. 0 이상의 정수입니다.",
          example = "2",
          minimum = "0",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "가족 수는 필수 입력 항목입니다.")
      @Min(value = 0, message = "가족 수는 0명 이상이어야 합니다.")
      Integer familyCount,

      @Schema(
          description = "가족 연령 정보. 공백만 입력할 수 없습니다.",
          example = "30대 2명",
          maxLength = 100,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "가족 연령 정보는 필수 입력 항목입니다.")
      @Size(max = 100, message = "가족 연령 정보는 100자 이하여야 합니다.")
      String familyAges,

      @Schema(
          description = "동거인의 반려동물 양육 동의 여부. true 또는 false를 입력합니다.",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "동거인 동의 여부는 필수 입력 항목입니다.")
      Boolean hasCohabitantAgreed,

      @Schema(
          description = "알레르기 유무",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "알레르기 유무는 필수 입력 항목입니다.")
      Boolean hasAllergy,

      @Schema(
          description = "현재 반려동물 정보. 없는 경우에도 공백이 아닌 설명을 입력합니다.",
          example = "현재 키우는 반려동물은 없습니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "현재 반려동물 정보는 필수 입력 항목입니다.")
      String currentPets,

      @Schema(
          description = "과거 반려동물 양육 경험 상세. 생략하거나 null을 전달할 수 있습니다.",
          example = "가족과 함께 반려견을 5년간 돌본 경험이 있습니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      String pastExperienceDetail,

      @Schema(
          description = "반려동물 양육을 위한 경제적 준비 여부. true 또는 false를 입력합니다.",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "경제적 준비 여부는 필수 입력 항목입니다.")
      Boolean isFinanciallyReady,

      @Schema(
          description = "입양 및 임시보호 서약 동의 여부. 반드시 true여야 합니다.",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "서약 동의 여부는 필수 입력 항목입니다.")
      @AssertTrue(message = "입양 및 임시보호 서약에 동의해야 합니다.")
      Boolean pledgeAgreed
  ) {}

  @Schema(description = "내가 작성한 신청 목록 조회 요청")
  public record MyApplicationListRequest(
      @Schema(
          description = "신청 상태 필터. 생략하면 모든 상태를 조회합니다. 전체 조회는 status를 생략하며 ALL 값은 지원하지 않습니다.",
          example = "APPLIED",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "첫 페이지에서는 생략합니다. 다음 페이지는 이전 응답의 nextCursor를 그대로 전달합니다. 같은 로그인 회원과 상태 필터를 유지해야 하며, 전체 상태로 조회했다면 다음 요청에서도 status를 생략합니다. 빈 문자열, 공백 또는 유효하지 않은 커서는 허용하지 않습니다.",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      String cursor,

      @Schema(
          description = "조회할 신청 수. 생략하면 10이며 1~50 범위입니다. 다음 페이지에서 조회 개수는 변경할 수 있습니다.",
          example = "10",
          defaultValue = "10",
          minimum = "1",
          maximum = "50",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Min(value = 1, message = "조회 개수는 1 이상이어야 합니다.")
      @Max(value = 50, message = "조회 개수는 50 이하여야 합니다.")
      Integer size
  ) {
    public MyApplicationListRequest {
      if (size == null) {
        size = 10;
      }
    }
  }

  @Schema(description = "공고에 접수된 신청 목록 조회 요청")
  public record PostApplicationListRequest(
      @Schema(
          description = "신청 목록을 조회할 공고의 ID. 양수이며 필수입니다. 현재 로그인한 회원이 작성한 공고만 조회할 수 있습니다.",
          example = "1",
          minimum = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "공고 ID는 필수 입력 항목입니다.")
      @Positive(message = "공고 ID는 양수여야 합니다.")
      Long postId,

      @Schema(
          description = "신청 상태 필터. 생략하면 모든 상태를 조회합니다. 전체 조회는 status를 생략하며 ALL 값은 지원하지 않습니다.",
          example = "APPLIED",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "첫 페이지에서는 생략합니다. 다음 페이지는 이전 응답의 nextCursor를 그대로 전달합니다. 같은 로그인 회원, 공고 ID와 상태 필터를 유지해야 하며, 전체 상태로 조회했다면 다음 요청에서도 status를 생략합니다. 빈 문자열, 공백 또는 유효하지 않은 커서는 허용하지 않습니다.",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      String cursor,

      @Schema(
          description = "조회할 신청 수. 생략하면 10이며 1~50 범위입니다. 다음 페이지에서 조회 개수는 변경할 수 있습니다.",
          example = "10",
          defaultValue = "10",
          minimum = "1",
          maximum = "50",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Min(value = 1, message = "조회 개수는 1 이상이어야 합니다.")
      @Max(value = 50, message = "조회 개수는 50 이하여야 합니다.")
      Integer size
  ) {
    public PostApplicationListRequest {
      if (size == null) {
        size = 10;
      }
    }
  }
}
