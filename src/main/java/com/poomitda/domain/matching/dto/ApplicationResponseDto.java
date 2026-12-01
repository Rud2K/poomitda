package com.poomitda.domain.matching.dto;

import com.poomitda.domain.matching.entity.constant.*;
import com.poomitda.domain.post.entity.constant.*;
import com.poomitda.global.constant.Species;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.OffsetDateTime;
import java.util.List;

public final class ApplicationResponseDto {

  private ApplicationResponseDto() {}

  @Schema(description = "신청 생성 성공 응답 데이터")
  public record CreateApplicationResponse(
      @Schema(
          description = "생성된 신청의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "신청한 공고의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postId,

      @Schema(
          description = "신청 상태. 생성 직후에는 APPLIED입니다.",
          example = "APPLIED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청 생성 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime createdAt
  ) {}

  @Schema(description = "신청 취소 성공 응답 데이터")
  public record ApplicationCancelResponse(
      @Schema(
          description = "취소한 신청의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "취소 후 신청 상태. CANCELLED입니다.",
          example = "CANCELLED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청 취소가 반영된 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:00:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt
  ) {}

  @Schema(description = "신청 심사 시작 성공 응답 데이터")
  public record ApplicationReviewResponse(
      @Schema(
          description = "심사를 시작한 신청의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "심사 시작 후 신청 상태. UNDER_REVIEW입니다.",
          example = "UNDER_REVIEW",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청 심사 시작이 반영된 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:00:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt
  ) {}

  @Schema(description = "신청 거절 성공 응답 데이터")
  public record ApplicationRejectResponse(
      @Schema(
          description = "거절한 신청의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "거절 후 신청 상태. REJECTED입니다.",
          example = "REJECTED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청 거절이 반영된 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt,

      @Schema(
          description = "신청 거절 사유. 공고 작성자의 심사 거절을 나타내는 SCREENING_REJECTED입니다.",
          example = "SCREENING_REJECTED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationRejectionReason rejectionReason,

      @Schema(
          description = "신청 거절 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime rejectedAt
  ) {}

  @Schema(
      description = "신청 승인 성공 응답 데이터",
      example = """
          {
            "applicationId": 1,
            "status": "APPROVED",
            "postId": 1,
            "postStatus": "CLOSED",
            "closedReason": "MATCHED",
            "updatedAt": "2026-12-01T15:30:00+09:00",
            "approvedAt": "2026-12-01T15:30:00+09:00",
            "closedAt": "2026-12-01T15:30:00+09:00",
            "completedAt": null,
            "completionMethod": null
          }
          """
  )
  public record ApplicationApproveResponse(
      @Schema(
          description = "승인한 신청의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "승인 후 신청 상태. APPROVED입니다.",
          example = "APPROVED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청이 승인된 공고의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postId,

      @Schema(
          description = "승인 후 공고 상태. CLOSED입니다.",
          example = "CLOSED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostStatus postStatus,

      @Schema(
          description = "공고 종료 사유. 대상자 선정을 나타내는 MATCHED입니다.",
          example = "MATCHED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostClosedReason closedReason,

      @Schema(
          description = "신청 승인이 반영된 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt,

      @Schema(
          description = "신청 승인 시각. 공고 종료 시각과 같으며 +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime approvedAt,

      @Schema(
          description = "공고 종료 시각. 신청 승인 시각과 같으며 +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T15:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime closedAt,

      @Schema(
          description = "인계 완료 시각. 승인 직후에는 인계가 완료되지 않아 null입니다.",
          nullable = true,
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime completedAt,

      @Schema(
          description = "인계 완료 방식. 승인 직후에는 인계가 완료되지 않아 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationCompletionMethod completionMethod
  ) {}

  @Schema(
      description = "신청자 요약 정보",
      example = """
          {
            "memberId": 3,
            "nickname": "user1-poomitda"
          }
          """
  )
  public record ApplicationApplicantResponse(
      @Schema(
          description = "신청자 회원 ID",
          example = "3",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "신청자 닉네임",
          example = "user1-poomitda",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname
  ) {}

  @Schema(
      description = "신청 대상 공고 요약 정보",
      example = """
          {
            "postId": 1,
            "title": "임시보호 가족을 기다리는 두부",
            "noticeType": "FOSTER",
            "species": "DOG",
            "status": "RECRUITING"
          }
          """
  )
  public record ApplicationPostResponse(
      @Schema(
          description = "신청 대상 공고 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postId,

      @Schema(
          description = "공고 제목",
          example = "임시보호 가족을 기다리는 두부",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String title,

      @Schema(
          description = "공고 모집 유형",
          example = "FOSTER",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      NoticeType noticeType,

      @Schema(
          description = "동물 종류",
          example = "DOG",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Species species,

      @Schema(
          description = "조회 시점의 공고 상태",
          example = "RECRUITING",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostStatus status
  ) {}

  @Schema(
      description = "신청 상세 조회 응답 데이터",
      example = """
          {
            "applicationId": 1,
            "status": "APPLIED",
            "applicant": {
              "memberId": 3,
              "nickname": "user1-poomitda"
            },
            "post": {
              "postId": 1,
              "title": "임시보호 가족을 기다리는 두부",
              "noticeType": "FOSTER",
              "species": "DOG",
              "status": "RECRUITING"
            },
            "occupation": "회사원",
            "housingType": "APARTMENT",
            "housingOwnership": "JEONSE",
            "isLandlordAgreed": true,
            "hasYardOrBalcony": true,
            "timeAwayPerDay": 8,
            "familyCount": 2,
            "familyAges": "30대 2명",
            "hasCohabitantAgreed": true,
            "hasAllergy": false,
            "currentPets": "현재 키우는 반려동물은 없습니다.",
            "pastExperienceDetail": "가족과 함께 반려견을 5년간 돌본 경험이 있습니다.",
            "isFinanciallyReady": true,
            "pledgeAgreed": true,
            "createdAt": "2026-12-01T14:30:00+09:00",
            "updatedAt": "2026-12-01T14:30:00+09:00",
            "approvedAt": null,
            "completedAt": null,
            "completionMethod": null,
            "rejectionReason": null,
            "rejectedAt": null
          }
          """
  )
  public record ApplicationDetailResponse(
      @Schema(
          description = "신청 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "조회 시점의 신청 상태",
          example = "APPLIED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청자 정보",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationApplicantResponse applicant,

      @Schema(
          description = "신청 대상 공고 정보. 삭제된 공고의 신청 이력도 조회할 수 있습니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationPostResponse post,

      @Schema(
          description = "신청자의 직업",
          example = "회사원",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String occupation,

      @Schema(
          description = "주거 형태",
          example = "APARTMENT",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      HousingType housingType,

      @Schema(
          description = "주거 소유 형태",
          example = "JEONSE",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      HousingOwnership housingOwnership,

      @Schema(
          description = "임대인의 반려동물 양육 동의 여부. 자가 또는 기타 주거에서 입력하지 않은 경우 null입니다.",
          example = "true",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Boolean isLandlordAgreed,

      @Schema(
          description = "마당 또는 발코니 보유 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean hasYardOrBalcony,

      @Schema(
          description = "하루 평균 부재 시간(시간)",
          example = "8",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int timeAwayPerDay,

      @Schema(
          description = "가족 수",
          example = "2",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int familyCount,

      @Schema(
          description = "가족 연령 정보",
          example = "30대 2명",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String familyAges,

      @Schema(
          description = "동거인의 반려동물 양육 동의 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean hasCohabitantAgreed,

      @Schema(
          description = "알레르기 유무",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean hasAllergy,

      @Schema(
          description = "현재 반려동물 정보",
          example = "현재 키우는 반려동물은 없습니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String currentPets,

      @Schema(
          description = "과거 반려동물 양육 경험 상세. 입력하지 않은 경우 null입니다.",
          example = "가족과 함께 반려견을 5년간 돌본 경험이 있습니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String pastExperienceDetail,

      @Schema(
          description = "반려동물 양육을 위한 경제적 준비 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean isFinanciallyReady,

      @Schema(
          description = "입양 및 임시보호 서약 동의 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean pledgeAgreed,

      @Schema(
          description = "신청 생성 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime createdAt,

      @Schema(
          description = "신청 최종 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt,

      @Schema(
          description = "신청 승인 시각. +09:00 오프셋으로 반환하며 승인 이력이 없으면 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime approvedAt,

      @Schema(
          description = "인계 완료 시각. +09:00 오프셋으로 반환하며 인계 완료 전에는 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime completedAt,

      @Schema(
          description = "인계 완료 방식. 인계 완료 전에는 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationCompletionMethod completionMethod,

      @Schema(
          description = "신청 거절 사유. 거절되지 않은 경우 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationRejectionReason rejectionReason,

      @Schema(
          description = "신청 거절 시각. +09:00 오프셋으로 반환하며 거절되지 않은 경우 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime rejectedAt
  ) {}

  @Schema(
      description = "내 신청 목록의 공고 요약 정보",
      example = """
          {
            "postId": 1,
            "title": "임시보호 가족을 기다리는 두부",
            "noticeType": "FOSTER",
            "species": "DOG",
            "status": "RECRUITING",
            "representativeImageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg"
          }
          """
  )
  public record ApplicationListPostResponse(
      @Schema(
          description = "신청 대상 공고 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postId,

      @Schema(
          description = "공고 제목",
          example = "임시보호 가족을 기다리는 두부",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String title,

      @Schema(
          description = "공고 모집 유형",
          example = "FOSTER",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      NoticeType noticeType,

      @Schema(
          description = "동물 종류",
          example = "DOG",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Species species,

      @Schema(
          description = "조회 시점의 공고 상태",
          example = "RECRUITING",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostStatus status,

      @Schema(
          description = "대표 이미지 URL. 대표 이미지가 없는 경우 null입니다.",
          example = "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
          format = "uri",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String representativeImageUrl
  ) {}

  @Schema(
      description = "내 신청 목록 항목",
      example = """
          {
            "applicationId": 1,
            "status": "APPLIED",
            "post": {
              "postId": 1,
              "title": "임시보호 가족을 기다리는 두부",
              "noticeType": "FOSTER",
              "species": "DOG",
              "status": "RECRUITING",
              "representativeImageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg"
            },
            "createdAt": "2026-12-01T14:30:00+09:00",
            "updatedAt": "2026-12-01T14:30:00+09:00",
            "approvedAt": null,
            "completedAt": null,
            "completionMethod": null,
            "rejectionReason": null,
            "rejectedAt": null
          }
          """
  )
  public record MyApplicationListItemResponse(
      @Schema(
          description = "신청 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "조회 시점의 신청 상태",
          example = "APPLIED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청 대상 공고 요약 정보",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationListPostResponse post,

      @Schema(
          description = "신청 생성 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime createdAt,

      @Schema(
          description = "신청 최종 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt,

      @Schema(
          description = "신청 승인 시각. +09:00 오프셋으로 반환하며 승인 이력이 없으면 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime approvedAt,

      @Schema(
          description = "인계 완료 시각. +09:00 오프셋으로 반환하며 인계 완료 전에는 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime completedAt,

      @Schema(
          description = "인계 완료 방식. 인계 완료 전에는 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationCompletionMethod completionMethod,

      @Schema(
          description = "신청 거절 사유. 거절되지 않은 경우 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationRejectionReason rejectionReason,

      @Schema(
          description = "신청 거절 시각. +09:00 오프셋으로 반환하며 거절되지 않은 경우 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime rejectedAt
  ) {}

  @Schema(
      description = "내가 작성한 신청 목록 조회 응답 데이터",
      example = """
          {
            "applications": [
              {
                "applicationId": 1,
                "status": "APPLIED",
                "post": {
                  "postId": 1,
                  "title": "임시보호 가족을 기다리는 두부",
                  "noticeType": "FOSTER",
                  "species": "DOG",
                  "status": "RECRUITING",
                  "representativeImageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg"
                },
                "createdAt": "2026-12-01T14:30:00+09:00",
                "updatedAt": "2026-12-01T14:30:00+09:00",
                "approvedAt": null,
                "completedAt": null,
                "completionMethod": null,
                "rejectionReason": null,
                "rejectedAt": null
              }
            ],
            "nextCursor": null,
            "hasNext": false
          }
          """
  )
  public record MyApplicationListResponse(
      @Schema(
          description = "현재 페이지의 신청 목록. 최대 size개를 반환하며 결과가 없으면 빈 배열입니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      List<MyApplicationListItemResponse> applications,

      @Schema(
          description = "다음 페이지 조회에 사용할 커서. hasNext가 true이면 반환하며 마지막 페이지에서는 null입니다. 같은 회원과 상태 필터로 조회할 때 그대로 전달합니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nextCursor,

      @Schema(
          description = "다음 페이지 존재 여부. 마지막 페이지에서는 false입니다.",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean hasNext
  ) {}

  @Schema(
      description = "공고에 접수된 신청 목록 항목",
      example = """
          {
            "applicationId": 1,
            "status": "APPLIED",
            "applicant": {
              "memberId": 3,
              "nickname": "user1-poomitda"
            },
            "createdAt": "2026-12-01T14:30:00+09:00",
            "updatedAt": "2026-12-01T14:30:00+09:00",
            "approvedAt": null,
            "completedAt": null,
            "completionMethod": null,
            "rejectionReason": null,
            "rejectedAt": null
          }
          """
  )
  public record PostApplicationListItemResponse(
      @Schema(
          description = "신청 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long applicationId,

      @Schema(
          description = "조회 시점의 신청 상태",
          example = "APPLIED",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationStatus status,

      @Schema(
          description = "신청자 요약 정보",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationApplicantResponse applicant,

      @Schema(
          description = "신청 생성 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime createdAt,

      @Schema(
          description = "신청 최종 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:30:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt,

      @Schema(
          description = "신청 승인 시각. +09:00 오프셋으로 반환하며 승인 이력이 없으면 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime approvedAt,

      @Schema(
          description = "인계 완료 시각. +09:00 오프셋으로 반환하며 인계 완료 전에는 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime completedAt,

      @Schema(
          description = "인계 완료 방식. 인계 완료 전에는 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationCompletionMethod completionMethod,

      @Schema(
          description = "신청 거절 사유. 거절되지 않은 경우 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      ApplicationRejectionReason rejectionReason,

      @Schema(
          description = "신청 거절 시각. +09:00 오프셋으로 반환하며 거절되지 않은 경우 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime rejectedAt
  ) {}

  @Schema(
      description = "공고에 접수된 신청 목록 조회 응답 데이터",
      example = """
          {
            "applications": [
              {
                "applicationId": 1,
                "status": "APPLIED",
                "applicant": {
                  "memberId": 3,
                  "nickname": "user1-poomitda"
                },
                "createdAt": "2026-12-01T14:30:00+09:00",
                "updatedAt": "2026-12-01T14:30:00+09:00",
                "approvedAt": null,
                "completedAt": null,
                "completionMethod": null,
                "rejectionReason": null,
                "rejectedAt": null
              }
            ],
            "nextCursor": null,
            "hasNext": false
          }
          """
  )
  public record PostApplicationListResponse(
      @Schema(
          description = "조회한 공고의 현재 페이지 신청 목록. 최대 size개를 반환하며 결과가 없으면 빈 배열입니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      List<PostApplicationListItemResponse> applications,

      @Schema(
          description = "다음 페이지 조회에 사용할 커서. hasNext가 true이면 반환하며 마지막 페이지에서는 null입니다. 같은 로그인 회원, 공고 ID와 상태 필터로 조회할 때 그대로 전달합니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nextCursor,

      @Schema(
          description = "다음 페이지 존재 여부. 마지막 페이지에서는 false입니다.",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean hasNext
  ) {}
}
