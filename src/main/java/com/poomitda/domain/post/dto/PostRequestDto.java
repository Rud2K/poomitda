package com.poomitda.domain.post.dto;

import com.poomitda.domain.post.dto.constant.*;
import com.poomitda.domain.post.entity.constant.*;
import com.poomitda.global.constant.*;
import io.swagger.v3.oas.annotations.media.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.List;

public final class PostRequestDto {

  private PostRequestDto() {}

  @Schema(description = "공고 등록 요청")
  public record CreatePostRequest(
      @Schema(
          description = "공고 제목. 공백만 입력할 수 없습니다.",
          example = "임시보호 가족을 기다리는 두부",
          maxLength = 100,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "제목은 필수 입력 항목입니다.")
      @Size(max = 100, message = "제목은 100자 이하여야 합니다.")
      String title,

      @Schema(
          description = "공고 본문. 공백만 입력할 수 없습니다.",
          example = "사람을 좋아하는 두부가 따뜻한 임시보호 가정을 기다립니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "본문은 필수 입력 항목입니다.")
      String content,

      @Schema(
          description = "모집 유형. ADOPTION은 입양, FOSTER는 임시보호입니다.",
          example = "FOSTER",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "모집 유형은 필수 입력 항목입니다.")
      NoticeType noticeType,

      @Schema(
          description = "모집 대상 동물 종류",
          example = "DOG",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "동물 종류는 필수 입력 항목입니다.")
      Species species,

      @Schema(
          description = "동물의 품종. 공백만 입력할 수 없습니다.",
          example = "믹스견",
          maxLength = 50,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "품종은 필수 입력 항목입니다.")
      @Size(max = 50, message = "품종은 50자 이하여야 합니다.")
      String breed,

      @Schema(
          description = "추정 출생일. 현재 또는 과거 날짜이며 생략하거나 null을 전달할 수 있습니다.",
          example = "2025-06-01",
          format = "date",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @PastOrPresent(message = "추정 출생일은 현재 또는 과거 날짜여야 합니다.")
      LocalDate estimatedBirthDate,

      @Schema(
          description = "동물의 성별. 알 수 없는 경우 UNKNOWN을 사용합니다.",
          example = "MALE",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "성별은 필수 입력 항목입니다.")
      Gender gender,

      @Schema(
          description = "중성화 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "중성화 여부는 필수 입력 항목입니다.")
      Boolean isNeutered,

      @Schema(
          description = "임시보호 희망 기간. FOSTER이면 공백이 아닌 값이 필수이고, ADOPTION이면 생략하거나 null이어야 합니다.",
          example = "약 3개월",
          maxLength = 100,
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Size(max = 100, message = "임시보호 희망 기간은 100자 이하여야 합니다.")
      String fosterPeriod,

      @Schema(
          description = "발견 장소. 생략하거나 null을 전달할 수 있습니다.",
          example = "서울특별시 강남구 인근 공원",
          maxLength = 255,
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Size(max = 255, message = "발견 장소는 255자 이하여야 합니다.")
      String foundLocation,

      @Schema(
          description = "공고 지역",
          example = "SEOUL",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "지역은 필수 입력 항목입니다.")
      Region region,

      @Schema(
          description = "시/군/구. 생략하거나 null을 전달할 수 있습니다. 입력하면 앞뒤 공백 제거 후 공백이 아니어야 하며 선택한 지역의 등록된 시/군/구여야 합니다.",
          example = "강남구",
          maxLength = 50,
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Size(max = 50, message = "시/군/구는 50자 이하여야 합니다.")
      String district,

      @Schema(
          description = "접수 마감 시각. 오프셋을 포함한 미래 시각이며 생략하거나 null이면 마감 시각을 설정하지 않습니다.",
          example = "2027-01-31T18:00:00+09:00",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Future(message = "접수 마감 시각은 현재보다 미래여야 합니다.")
      OffsetDateTime recruitmentDeadline,

      @ArraySchema(
          arraySchema = @Schema(
              description = "공고 이미지 목록. 최소 한 개가 필요하고 null 항목은 허용하지 않습니다. 대표 이미지는 정확히 한 개이며 이미지 URL과 표시 순서는 각각 중복될 수 없습니다.",
              requiredMode = Schema.RequiredMode.REQUIRED
          ),
          schema = @Schema(implementation = PostImageRequest.class),
          minItems = 1
      )
      @NotEmpty(message = "공고 이미지는 최소 1개 이상 필요합니다.")
      List<
          @NotNull(message = "공고 이미지 항목은 null일 수 없습니다.")
          @Valid
          PostImageRequest
      > images
  ) {
      public CreatePostRequest {
          if (district != null) district = district.strip();
      }
  }

  @Schema(description = "공고에 연결할 이미지")
  public record PostImageRequest(
      @Schema(
          description = "현재 회원이 업로드한 연결 대기(PENDING) 이미지의 URL. 업로드 응답의 imageUrl을 사용하며 공고 내 중복은 허용하지 않습니다.",
          example = "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
          format = "uri",
          maxLength = 255,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotBlank(message = "이미지 URL은 필수 입력 항목입니다.")
      @Size(max = 255, message = "이미지 URL은 255자 이하여야 합니다.")
      String imageUrl,

      @Schema(
          description = "대표 이미지 여부. 이미지 목록에서 정확히 한 개만 true여야 합니다.",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "대표 이미지 여부는 필수 입력 항목입니다.")
      Boolean isRepresentative,

      @Schema(
          description = "이미지 표시 순서. 0 이상의 정수이며 공고 내 중복은 허용하지 않습니다.",
          example = "0",
          minimum = "0",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      @NotNull(message = "이미지 표시 순서는 필수 입력 항목입니다.")
      @PositiveOrZero(message = "이미지 표시 순서는 0 이상이어야 합니다.")
      Integer displayOrder
  ) {}
  @Schema(description = "공고 목록 검색 요청")
  public record PostListRequest(
      @Schema(
          description = "모집 유형 필터. 생략하면 전체 유형을 조회합니다.",
          example = "FOSTER",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      NoticeType noticeType,

      @Schema(
          description = "동물 종류 필터. 생략하면 전체 종류를 조회합니다.",
          example = "DOG",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      Species species,

      @Schema(
          description = "성별 필터. 생략하면 전체 성별을 조회합니다.",
          example = "MALE",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      Gender gender,

      @Schema(
          description = "지역 필터. 생략하면 전체 지역을 조회하며 district를 지정하면 필수입니다.",
          example = "SEOUL",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      Region region,

      @Schema(
          description = "시/군/구 필터. 앞뒤 공백 제거 후 1~50자이며 region에 속한 등록된 값이어야 합니다. 생략하면 해당 필터를 적용하지 않습니다.",
          example = "강남구",
          minLength = 1,
          maxLength = 50,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Size(max = 50, message = "시/군/구는 50자 이하여야 합니다.")
      String district,

      @Schema(
          description = "상태 필터. 생략하면 RECRUITING이며 접수 마감 시각도 확인합니다. RECEPTION_CLOSED는 접수 종료, CLOSED는 모집 종료, ALL은 전체 상태입니다. 삭제된 공고는 항상 제외합니다.",
          example = "RECRUITING",
          defaultValue = "RECRUITING",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      PostStatusFilter status,

      @Schema(
          description = "정렬 기준. LATEST는 등록 시각 내림차순, BOOKMARK는 북마크 수 내림차순이며 동률이면 공고 ID 내림차순입니다. CLOSING은 마감 시각 오름차순, 동률이면 공고 ID 오름차순이며 마감 시각이 없는 공고는 제외합니다.",
          example = "LATEST",
          defaultValue = "LATEST",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      PostSort sort,

      @Schema(
          description = "첫 페이지에서는 생략합니다. 다음 페이지는 이전 응답의 nextCursor를 그대로 전달하고 검색 조건과 정렬을 유지합니다. size는 변경할 수 있습니다. 빈 문자열, 공백 또는 유효하지 않은 커서는 허용하지 않습니다.",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      String cursor,

      @Schema(
          description = "조회할 공고 수. 생략하면 10이며 1~50 범위입니다.",
          example = "10",
          defaultValue = "10",
          minimum = "1",
          maximum = "50",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @Min(value = 1, message = "조회 개수는 1 이상이어야 합니다.")
      @Max(value = 50, message = "조회 개수는 50 이하여야 합니다.")
      Integer size,

      @Schema(
          description = "최소 나이(만 개월, 포함). 0 이상이며 최대 나이 이하이어야 합니다. 나이 필터를 지정하면 출생일 미상과 기준일 이후 출생일은 제외합니다. 기준일은 첫 페이지 조회 시 UTC 날짜이며 다음 페이지에도 유지됩니다.",
          example = "12",
          minimum = "0",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @PositiveOrZero(message = "최소 나이는 0개월 이상이어야 합니다.")
      Integer minAgeMonths,

      @Schema(
          description = "최대 나이(만 개월, 포함). 0 이상이며 최소 나이 이상이어야 합니다. 나이 필터를 지정하면 출생일 미상과 기준일 이후 출생일은 제외합니다. 기준일은 첫 페이지 조회 시 UTC 날짜이며 다음 페이지에도 유지됩니다.",
          example = "24",
          minimum = "0",
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      @PositiveOrZero(message = "최대 나이는 0개월 이상이어야 합니다.")
      Integer maxAgeMonths,

      @Schema(
          description = "제목 또는 본문에 포함된 검색어. 앞뒤 공백 제거 후 1~100자이며 생략하면 검색어 필터를 적용하지 않습니다. %와 _는 와일드카드가 아닌 문자로 검색합니다.",
          example = "두부",
          minLength = 1,
          maxLength = 100,
          requiredMode = Schema.RequiredMode.NOT_REQUIRED
      )
      String keyword
  ) {
      public PostListRequest {
          if (status == null) status = PostStatusFilter.RECRUITING;
          if (sort == null) sort = PostSort.LATEST;
          if (size == null) size = 10;
          if (keyword != null) keyword = keyword.strip();
          if (district != null) district = district.strip();
      }
  }
}
