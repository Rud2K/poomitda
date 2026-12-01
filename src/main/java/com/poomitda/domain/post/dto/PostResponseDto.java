package com.poomitda.domain.post.dto;

import com.poomitda.domain.post.entity.constant.*;
import com.poomitda.global.constant.*;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.*;
import java.util.List;

public final class PostResponseDto {

  private PostResponseDto() {}

  @Schema(description = "공고 등록 성공 응답 데이터")
  public record CreatePostResponse(
      @Schema(
          description = "등록된 공고의 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postId
  ) {}

  @Schema(description = "이미지 업로드 성공 응답 데이터")
  public record ImageUploadResponse(
      @Schema(
          description = "업로드한 이미지의 저장 키",
          example = "posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String imageKey,

      @Schema(
          description = "업로드한 이미지의 URL",
          example = "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
          format = "uri",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String imageUrl
  ) {}

  @Schema(
      description = "공고 작성자 정보",
      example = """
          {
            "memberId": 1,
            "nickname": "protector1-poomitda",
            "averageRating": 4.5,
            "reviewCount": 2
          }
          """
  )
  public record PostWriterResponse(
      @Schema(
          description = "작성자 회원 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long memberId,

      @Schema(
          description = "작성자 닉네임",
          example = "protector1-poomitda",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nickname,

      @Schema(
          description = "평균 평점. 소수점 둘째 자리에서 반올림하며 후기가 없으면 null입니다.",
          example = "4.5",
          types = {"number", "null"},
          format = "double",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Double averageRating,

      @Schema(
          description = "작성자의 후기 수",
          example = "2",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int reviewCount
  ) {}

  @Schema(
      description = "공고 이미지 정보",
      example = """
          {
            "postImageId": 1,
            "imageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
            "isRepresentative": true,
            "displayOrder": 0
          }
          """
  )
  public record PostImageResponse(
      @Schema(
          description = "공고 이미지 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postImageId,

      @Schema(
          description = "공고 이미지 URL",
          example = "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
          format = "uri",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String imageUrl,

      @Schema(
          description = "대표 이미지 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean isRepresentative,

      @Schema(
          description = "이미지 표시 순서. 오름차순으로 표시합니다.",
          example = "0",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int displayOrder
  ) {}

  @Schema(
      description = "공고 상세 조회 응답 데이터",
      example = """
          {
            "postId": 1,
            "isWriter": false,
            "isBookmarked": false,
            "writer": {
              "memberId": 1,
              "nickname": "protector1-poomitda",
              "averageRating": 4.5,
              "reviewCount": 2
            },
            "title": "임시보호 가족을 기다리는 두부",
            "content": "사람을 좋아하는 두부가 따뜻한 임시보호 가정을 기다립니다.",
            "noticeType": "FOSTER",
            "species": "DOG",
            "breed": "믹스견",
            "estimatedBirthDate": "2025-06-01",
            "gender": "MALE",
            "isNeutered": true,
            "fosterPeriod": "약 3개월",
            "foundLocation": "서울특별시 강남구 인근 공원",
            "region": "SEOUL",
            "district": "강남구",
            "status": "RECRUITING",
            "closedReason": null,
            "recruitmentDeadline": "2027-01-31T18:00:00+09:00",
            "bookmarkCount": 0,
            "images": [
              {
                "postImageId": 1,
                "imageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
                "isRepresentative": true,
                "displayOrder": 0
              }
            ],
            "createdAt": "2026-12-01T14:00:00+09:00",
            "updatedAt": "2026-12-01T14:00:00+09:00",
            "closedAt": null,
            "canApply": true
          }
          """
  )
  public record PostDetailResponse(
      @Schema(
          description = "공고 ID",
          example = "1",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Long postId,

      @Schema(
          description = "현재 로그인한 회원이 공고 작성자인지 여부",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean isWriter,

      @Schema(
          description = "현재 로그인한 회원의 북마크 여부",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean isBookmarked,

      @Schema(
          description = "공고 작성자 정보",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostWriterResponse writer,

      @Schema(
          description = "공고 제목",
          example = "임시보호 가족을 기다리는 두부",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String title,

      @Schema(
          description = "공고 본문",
          example = "사람을 좋아하는 두부가 따뜻한 임시보호 가정을 기다립니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String content,

      @Schema(
          description = "모집 유형",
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
          description = "품종",
          example = "믹스견",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String breed,

      @Schema(
          description = "추정 출생일. 등록하지 않은 경우 null입니다.",
          example = "2025-06-01",
          format = "date",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      LocalDate estimatedBirthDate,

      @Schema(
          description = "동물의 성별",
          example = "MALE",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Gender gender,

      @Schema(
          description = "중성화 여부",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean isNeutered,

      @Schema(
          description = "임시보호 희망 기간. 입양 공고는 null입니다.",
          example = "약 3개월",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String fosterPeriod,

      @Schema(
          description = "발견 장소. 등록하지 않은 경우 null입니다.",
          example = "서울특별시 강남구 인근 공원",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String foundLocation,

      @Schema(
          description = "공고 지역",
          example = "SEOUL",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Region region,

      @Schema(
          description = "시/군/구. 등록하지 않은 경우 null입니다.",
          example = "강남구",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String district,

      @Schema(
          description = "공고 상태. RECRUITING은 접수 중, RECEPTION_CLOSED는 접수 종료, CLOSED는 모집 종료입니다.",
          example = "RECRUITING",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostStatus status,

      @Schema(
          description = "모집 종료 사유. 모집 종료 전에는 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostClosedReason closedReason,

      @Schema(
          description = "접수 마감 시각. +09:00 오프셋으로 반환하며 설정하지 않은 경우 null입니다.",
          example = "2027-01-31T18:00:00+09:00",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime recruitmentDeadline,

      @Schema(
          description = "공고의 북마크 수",
          example = "0",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int bookmarkCount,

      @Schema(
          description = "표시 순서 오름차순의 공고 이미지 목록",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      List<PostImageResponse> images,

      @Schema(
          description = "공고 등록 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:00:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime createdAt,

      @Schema(
          description = "공고 최종 수정 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:00:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime updatedAt,

      @Schema(
          description = "모집 종료 시각. +09:00 오프셋으로 반환하며 모집 종료 전에는 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime closedAt,

      @Schema(
          description = "작성자가 아니고 상태와 관계없이 기존 신청 이력이 없으며, 접수 중이고 마감 시각이 없거나 마감 전이면 true입니다.",
          example = "true",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean canApply
  ) {}

  @Schema(
      description = "공고 목록 항목",
      example = """
          {
            "postId": 1,
            "title": "임시보호 가족을 기다리는 두부",
            "noticeType": "FOSTER",
            "species": "DOG",
            "breed": "믹스견",
            "estimatedBirthDate": "2025-06-01",
            "gender": "MALE",
            "region": "SEOUL",
            "district": "강남구",
            "representativeImageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
            "status": "RECRUITING",
            "recruitmentDeadline": "2027-01-31T18:00:00+09:00",
            "bookmarkCount": 0,
            "createdAt": "2026-12-01T14:00:00+09:00",
            "closedReason": null,
            "closedAt": null
          }
          """
  )
  public record PostListItemResponse(
      @Schema(
          description = "공고 ID",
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
          description = "모집 유형",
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
          description = "품종",
          example = "믹스견",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String breed,

      @Schema(
          description = "추정 출생일. 등록하지 않은 경우 null입니다.",
          example = "2025-06-01",
          format = "date",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      LocalDate estimatedBirthDate,

      @Schema(
          description = "동물의 성별",
          example = "MALE",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Gender gender,

      @Schema(
          description = "공고 지역",
          example = "SEOUL",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      Region region,

      @Schema(
          description = "시/군/구. 등록하지 않은 경우 null입니다.",
          example = "강남구",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String district,

      @Schema(
          description = "대표 이미지 URL. 대표 이미지가 없는 경우 null입니다.",
          example = "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
          format = "uri",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String representativeImageUrl,

      @Schema(
          description = "공고 상태. RECRUITING은 접수 중, RECEPTION_CLOSED는 접수 종료, CLOSED는 모집 종료입니다.",
          example = "RECRUITING",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostStatus status,

      @Schema(
          description = "접수 마감 시각. +09:00 오프셋으로 반환하며 설정하지 않은 경우 null입니다.",
          example = "2027-01-31T18:00:00+09:00",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime recruitmentDeadline,

      @Schema(
          description = "공고의 북마크 수",
          example = "0",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      int bookmarkCount,

      @Schema(
          description = "공고 등록 시각. +09:00 오프셋으로 반환합니다.",
          example = "2026-12-01T14:00:00+09:00",
          format = "date-time",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime createdAt,

      @Schema(
          description = "모집 종료 사유. 모집 종료 전에는 null입니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      PostClosedReason closedReason,

      @Schema(
          description = "모집 종료 시각. +09:00 오프셋으로 반환하며 모집 종료 전에는 null입니다.",
          format = "date-time",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      OffsetDateTime closedAt
  ) {}

  @Schema(
      description = "공고 목록 조회 응답 데이터",
      example = """
          {
            "posts": [
              {
                "postId": 1,
                "title": "임시보호 가족을 기다리는 두부",
                "noticeType": "FOSTER",
                "species": "DOG",
                "breed": "믹스견",
                "estimatedBirthDate": "2025-06-01",
                "gender": "MALE",
                "region": "SEOUL",
                "district": "강남구",
                "representativeImageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
                "status": "RECRUITING",
                "recruitmentDeadline": "2027-01-31T18:00:00+09:00",
                "bookmarkCount": 0,
                "createdAt": "2026-12-01T14:00:00+09:00",
                "closedReason": null,
                "closedAt": null
              }
            ],
            "nextCursor": null,
            "hasNext": false
          }
          """
  )
  public record PostListResponse(
      @Schema(
          description = "검색 조건과 정렬에 따른 현재 페이지의 공고 목록. 최대 size개를 반환하며 결과가 없으면 빈 배열입니다.",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      List<PostListItemResponse> posts,

      @Schema(
          description = "다음 페이지 조회에 사용할 커서. hasNext가 true이면 반환하며 마지막 페이지에서는 null입니다. 다음 요청에 그대로 전달합니다.",
          nullable = true,
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      String nextCursor,

      @Schema(
          description = "다음 페이지 존재 여부. true이면 nextCursor로 이어서 조회할 수 있고 마지막 페이지에서는 false입니다.",
          example = "false",
          requiredMode = Schema.RequiredMode.REQUIRED
      )
      boolean hasNext
  ) {}
}
