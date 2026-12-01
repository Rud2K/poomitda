package com.poomitda.domain.post.controller;

import com.poomitda.domain.post.dto.*;
import com.poomitda.domain.post.service.*;
import com.poomitda.global.response.*;
import com.poomitda.global.security.principal.MemberPrincipal;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts")
@Tag(name = "공고", description = "공고 등록 및 조회 API")
public class PostController {

  private final PostService postService;
  private final PostListService postListService;

  @PostMapping
  @Operation(
      summary = "공고 등록",
      description = """
          활성 보호자 회원만 공고를 등록할 수 있습니다.

          FOSTER는 공백이 아닌 fosterPeriod가 필수이며, ADOPTION은 해당 값을 생략하거나 null로 전달해야 합니다.

          district는 생략하거나 null로 전달할 수 있고, 입력하면 앞뒤 공백 제거 후 선택한 지역에 속한 값이어야 합니다.

          recruitmentDeadline은 생략하거나 null로 전달할 수 있으며, 입력하면 오프셋을 포함한 미래 시각이어야 합니다.

          이미지는 최소 한 개가 필요합니다.
          현재 회원이 업로드한 연결 대기(PENDING) 이미지의 imageUrl을 사용합니다.
          대표 이미지는 정확히 한 개여야 하고, 이미지 URL과 0 이상의 표시 순서는 각각 중복될 수 없습니다.

          공고 등록에 성공하면 사용한 이미지가 공고에 연결되므로 다른 공고에 다시 사용할 수 없습니다.
          """,
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
          required = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = PostRequestDto.CreatePostRequest.class),
              examples = {
                  @ExampleObject(
                      name = "fosterPost",
                      summary = "임시보호 공고 등록",
                      value = """
                          {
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
                            "recruitmentDeadline": "2027-01-31T18:00:00+09:00",
                            "images": [
                              {
                                "imageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
                                "isRepresentative": true,
                                "displayOrder": 0
                              }
                            ]
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "adoptionPost",
                      summary = "입양 공고 등록",
                      value = """
                          {
                            "title": "입양 가족을 기다리는 두부",
                            "content": "사람을 좋아하는 두부의 평생 가족을 기다립니다.",
                            "noticeType": "ADOPTION",
                            "species": "DOG",
                            "breed": "믹스견",
                            "estimatedBirthDate": "2025-06-01",
                            "gender": "MALE",
                            "isNeutered": true,
                            "fosterPeriod": null,
                            "foundLocation": "서울특별시 강남구 인근 공원",
                            "region": "SEOUL",
                            "district": "강남구",
                            "recruitmentDeadline": "2027-01-31T18:00:00+09:00",
                            "images": [
                              {
                                "imageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
                                "isRepresentative": true,
                                "displayOrder": 0
                              }
                            ]
                          }
                          """
                  )
              }
          )
      )
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "공고 등록 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "createPostSuccess",
                      summary = "공고 등록 완료",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "공고가 성공적으로 등록되었습니다.",
                            "data": {
                              "postId": 1
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "필수값, 형식, 지역 조합, 모집 유형별 기간 또는 이미지 연결 조건 위반",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 공고 등록 요청",
                      value = """
                          {
                            "code": "INVALID_INPUT_VALUE",
                            "message": "입력값이 올바르지 않습니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "인증 정보가 없거나 유효하지 않은 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "unauthorized",
                      summary = "인증 실패",
                      value = """
                          {
                            "code": "UNAUTHORIZED",
                            "message": "인증 정보가 유효하지 않습니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "403",
          description = "보호자 권한이 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "등록 권한 없음",
                      value = """
                          {
                            "code": "FORBIDDEN",
                            "message": "해당 요청을 수행할 권한이 없습니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "예상하지 못한 서버 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "internalServerError",
                      summary = "서버 내부 오류",
                      value = """
                          {
                            "code": "INTERNAL_SERVER_ERROR",
                            "message": "서버 내부 오류가 발생했습니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      )
  })
  public SuccessResponse<PostResponseDto.CreatePostResponse> createPost(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Valid @RequestBody PostRequestDto.CreatePostRequest request
  ) {
    return SuccessResponse.of(
        "공고가 성공적으로 등록되었습니다.",
        postService.createPost(memberPrincipal.memberId(), request)
    );
  }

  @GetMapping("/{postId}")
  @Operation(
      summary = "공고 상세 조회",
      description = """
          로그인한 활성 일반 회원(ROLE_USER) 또는 보호자(ROLE_PROTECTOR)가 삭제되지 않은 공고를 조회합니다.
          접수 중, 접수 종료, 모집 종료 상태의 공고를 모두 조회할 수 있습니다.

          작성자 정보와 표시 순서 오름차순의 이미지 목록, 현재 회원의 작성자 여부와 북마크 여부를 반환합니다.

          canApply는 본인 공고가 아니고 기존 신청 이력이 없으며, 접수 중이고 마감 시각이 없거나 마감 전일 때 true입니다.
          취소 또는 거절을 포함하여 기존 신청 이력이 있으면 canApply는 false입니다.

          응답 시각은 +09:00 오프셋으로 표시하며, 모집 종료 전에는 closedReason과 closedAt이 null입니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "공고 상세 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "postDetailSuccess",
                  summary = "신청 이력이 없는 다른 회원이 접수 중 공고를 조회",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "공고 상세 조회 성공",
                        "data": {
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
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "공고 ID를 Long 타입으로 변환할 수 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidPostId",
                  summary = "숫자가 아닌 값 또는 Long 범위를 벗어난 공고 ID",
                  value = """
                      {
                        "code": "INVALID_INPUT_VALUE",
                        "message": "입력값이 올바르지 않습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "인증 정보가 없거나 유효하지 않은 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "인증 실패",
                  value = """
                      {
                        "code": "UNAUTHORIZED",
                        "message": "인증 정보가 유효하지 않습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "403",
          description = "일반 회원 또는 보호자 권한이 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "forbidden",
                  summary = "조회 권한 없음",
                  value = """
                      {
                        "code": "FORBIDDEN",
                        "message": "해당 요청을 수행할 권한이 없습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "404",
          description = "존재하지 않거나 삭제된 공고",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "postNotFound",
                  summary = "조회할 공고 없음",
                  value = """
                      {
                        "code": "POST_NOT_FOUND",
                        "message": "존재하지 않는 공고입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "예상하지 못한 서버 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "서버 내부 오류",
                  value = """
                      {
                        "code": "INTERNAL_SERVER_ERROR",
                        "message": "서버 내부 오류가 발생했습니다.",
                        "data": null
                      }
                      """
              )
          )
      )
  })
  public SuccessResponse<PostResponseDto.PostDetailResponse> getPostDetail(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "조회할 공고의 ID",
          required = true,
          example = "1"
      )
      @PathVariable("postId") Long postId
  ) {
    return SuccessResponse.of(
        "공고 상세 조회 성공",
        postService.getPostDetail(memberPrincipal.memberId(), postId)
    );
  }

  @GetMapping
  @Operation(
      summary = "공고 목록 조회",
      description = """
          로그인 없이 삭제되지 않은 공고를 검색합니다.
          검색 조건은 쿼리 파라미터로 전달합니다.
          Authorization 헤더를 생략할 수 있지만 유효하지 않은 인증 정보를 전달하면 401을 반환합니다.

          기본값은 status=RECRUITING, sort=LATEST, size=10입니다.
          조회 전에 검색 범위의 마감된 공고 상태를 갱신하며, CLOSING 정렬에서는 마감 시각이 없는 공고를 제외합니다.

          첫 페이지에서는 cursor를 생략합니다.
          다음 페이지는 이전 응답의 nextCursor와 동일한 검색 조건 및 정렬을 전달합니다.
          size는 1~50 범위에서 변경할 수 있습니다.
          마지막 페이지는 nextCursor=null, hasNext=false입니다.

          나이 필터는 첫 페이지 조회 시 UTC 날짜를 기준으로 계산하며 다음 페이지에도 같은 기준일을 사용합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "공고 목록 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "postListSuccess",
                      summary = "공고가 있는 마지막 페이지",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "공고 목록 조회 성공",
                            "data": {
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
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "검색 입력값 또는 커서 검증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 검색 조건 또는 입력 형식",
                      value = """
                          {
                            "code": "INVALID_INPUT_VALUE",
                            "message": "입력값이 올바르지 않습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "invalidCursor",
                      summary = "유효하지 않은 커서 또는 검색 조건/정렬 불일치",
                      value = """
                          {
                            "code": "INVALID_CURSOR",
                            "message": "유효하지 않은 커서입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "Authorization 헤더로 유효하지 않은 인증 정보를 전달한 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "unauthorized",
                      summary = "유효하지 않은 Authorization 헤더",
                      value = """
                          {
                            "code": "UNAUTHORIZED",
                            "message": "인증 정보가 유효하지 않습니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "예상하지 못한 서버 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "internalServerError",
                      summary = "서버 내부 오류",
                      value = """
                          {
                            "code": "INTERNAL_SERVER_ERROR",
                            "message": "서버 내부 오류가 발생했습니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      )
  })
  public SuccessResponse<PostResponseDto.PostListResponse> getPostList(
      @ParameterObject
      @Valid @ModelAttribute PostRequestDto.PostListRequest request
  ) {
    return SuccessResponse.of(
        "공고 목록 조회 성공",
        postListService.getPostList(request)
    );
  }
}
