package com.poomitda.domain.matching.controller;

import com.poomitda.domain.matching.dto.*;
import com.poomitda.domain.matching.service.*;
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
@RequestMapping("/api/applications")
@Tag(name = "신청", description = "입양 및 임시보호 신청 API")
public class ApplicationController {

  private final ApplicationService applicationService;
  private final MyApplicationListService myApplicationListService;
  private final PostApplicationListService postApplicationListService;

  @PostMapping
  @Operation(
      summary = "입양 또는 임시보호 신청",
      description = """
          로그인한 활성 일반 회원(ROLE_USER) 또는 보호자(ROLE_PROTECTOR)가 다른 회원의 공고에 신청합니다.

          삭제되지 않은 RECRUITING 공고에만 신청할 수 있으며, 마감 시각이 있으면 해당 시각 이전이어야 합니다.
          동일 공고에 신청한 이력이 있으면 취소 또는 거절 상태여도 다시 신청할 수 없습니다.

          JEONSE 또는 MONTHLY_RENT이면 isLandlordAgreed에 true 또는 false를 입력해야 합니다.
          OWNED 또는 OTHER이면 isLandlordAgreed를 생략하거나 null로 전달할 수 있습니다.

          pledgeAgreed는 반드시 true여야 합니다.

          성공 시 신청 상태는 APPLIED이며 생성 시각은 +09:00 오프셋으로 반환합니다.
          """,
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
          required = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ApplicationRequestDto.CreateApplicationRequest.class),
              examples = {
                  @ExampleObject(
                      name = "jeonseApplication",
                      summary = "전세 거주자의 신청",
                      value = """
                          {
                            "postId": 1,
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
                            "pledgeAgreed": true
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "ownedApplication",
                      summary = "자가 거주자의 신청",
                      value = """
                          {
                            "postId": 1,
                            "occupation": "회사원",
                            "housingType": "APARTMENT",
                            "housingOwnership": "OWNED",
                            "isLandlordAgreed": null,
                            "hasYardOrBalcony": true,
                            "timeAwayPerDay": 8,
                            "familyCount": 2,
                            "familyAges": "30대 2명",
                            "hasCohabitantAgreed": true,
                            "hasAllergy": false,
                            "currentPets": "현재 키우는 반려동물은 없습니다.",
                            "pastExperienceDetail": "가족과 함께 반려견을 5년간 돌본 경험이 있습니다.",
                            "isFinanciallyReady": true,
                            "pledgeAgreed": true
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
          description = "신청 생성 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "createApplicationSuccess",
                      summary = "공고 1에 신청 접수 완료",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "신청서가 제출되었습니다.",
                            "data": {
                              "applicationId": 1,
                              "postId": 1,
                              "status": "APPLIED",
                              "createdAt": "2026-12-01T14:30:00+09:00"
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "필수값, 입력 형식 또는 조건부 입력 검증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 신청서 입력",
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
          description = "일반 회원 또는 보호자 권한이 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "신청 권한 없음",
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
          responseCode = "404",
          description = "신청할 공고가 존재하지 않거나 삭제된 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "postNotFound",
                      summary = "신청할 공고 없음",
                      value = """
                          {
                            "code": "POST_NOT_FOUND",
                            "message": "존재하지 않는 공고입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "공고 상태, 본인 공고, 중복 신청 또는 접수 마감으로 신청 불가",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "postNotRecruiting",
                      summary = "공고가 접수 중 상태가 아님",
                      value = """
                          {
                            "code": "POST_NOT_RECRUITING",
                            "message": "현재 모집 중인 공고가 아닙니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "cannotApplyOwnPost",
                      summary = "본인이 작성한 공고",
                      value = """
                          {
                            "code": "CANNOT_APPLY_OWN_POST",
                            "message": "본인이 작성한 공고에는 신청할 수 없습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "applicationAlreadyExists",
                      summary = "취소와 거절을 포함한 기존 신청 이력 존재",
                      value = """
                          {
                            "code": "APPLICATION_ALREADY_EXISTS",
                            "message": "이미 신청한 공고입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "applicationDeadlinePassed",
                      summary = "접수 마감 시각에 도달하거나 지난 경우",
                      value = """
                          {
                            "code": "APPLICATION_DEADLINE_PASSED",
                            "message": "신청 접수 기한이 지났습니다.",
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
  public SuccessResponse<ApplicationResponseDto.CreateApplicationResponse> createApplication(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Valid @RequestBody ApplicationRequestDto.CreateApplicationRequest request
  ) {
    return SuccessResponse.of(
        "신청서가 제출되었습니다.",
        applicationService.createApplication(memberPrincipal.memberId(), request)
    );
  }

  @GetMapping("/{applicationId}")
  @Operation(
      summary = "신청 상세 조회",
      description = """
          로그인한 활성 일반 회원(ROLE_USER) 또는 보호자(ROLE_PROTECTOR) 중 신청자 본인이나 해당 공고 작성자만 조회할 수 있습니다.
          신청 상태와 관계없이 조회할 수 있으며, 공고가 삭제되어도 당사자의 신청 이력 조회는 가능합니다.

          신청서 내용, 신청자와 공고 요약, 처리 상태 및 시각을 반환합니다.

          응답 시각은 +09:00 오프셋으로 표시합니다.
          접수 상태(APPLIED)에서는 승인, 거절 및 인계 완료 관련 시각과 사유/방식이 null입니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "신청 상세 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "applicationDetailSuccess",
                  summary = "접수 상태의 신청 상세",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "신청 상세 조회 성공",
                        "data": {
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
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "신청 ID가 양수가 아니거나 Long 타입으로 변환할 수 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidApplicationId",
                  summary = "잘못된 신청 ID",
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
          description = "일반 회원/보호자 권한이 없거나 신청자 본인과 공고 작성자 모두 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "forbidden",
                  summary = "신청 상세 조회 권한 없음",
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
          description = "존재하지 않는 신청",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "applicationNotFound",
                  summary = "조회할 신청 없음",
                  value = """
                      {
                        "code": "APPLICATION_NOT_FOUND",
                        "message": "존재하지 않는 신청입니다.",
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
  public SuccessResponse<ApplicationResponseDto.ApplicationDetailResponse> getApplicationDetail(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "조회할 신청의 ID. 양수여야 합니다.",
          required = true,
          example = "1",
          schema = @Schema(type = "integer", format = "int64", minimum = "1")
      )
      @PathVariable("applicationId") Long applicationId
  ) {
    return SuccessResponse.of(
        "신청 상세 조회 성공",
        applicationService.getApplicationDetail(
            memberPrincipal.memberId(),
            applicationId
        )
    );
  }

  @GetMapping("/me")
  @Operation(
      summary = "내가 작성한 신청 목록 조회",
      description = """
          로그인한 활성 일반 회원(ROLE_USER) 또는 보호자(ROLE_PROTECTOR)가 본인이 작성한 신청 목록을 조회합니다.
          요청 본문 없이 status, cursor, size를 쿼리 파라미터로 전달합니다.

          status를 생략하면 모든 신청 상태를 조회하며 ALL 값은 지원하지 않습니다.
          삭제된 공고에 대한 신청 이력도 포함합니다.
          신청 생성 시각 내림차순으로 정렬하고, 생성 시각이 같으면 신청 ID 내림차순으로 정렬합니다.

          첫 페이지에서는 cursor를 생략합니다.
          다음 페이지는 이전 응답의 nextCursor를 그대로 전달하며 같은 로그인 회원과 상태 필터를 유지해야 합니다.
          빈 문자열, 공백 또는 유효하지 않은 커서는 허용하지 않습니다.
          size는 기본 10이며 1~50 범위에서 다음 페이지 조회 시 변경할 수 있습니다.

          응답 시각은 +09:00 오프셋으로 표시합니다.
          마지막 페이지는 nextCursor=null, hasNext=false이며 조회 결과가 없으면 applications는 빈 배열입니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "내 신청 목록 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "myApplicationsSuccess",
                      summary = "접수 상태의 신청이 있는 마지막 페이지",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "내가 작성한 신청 목록 조회 성공",
                            "data": {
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
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "입력값 또는 커서 검증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "유효하지 않은 상태 또는 조회 개수 등",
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
                      summary = "유효하지 않은 커서 또는 회원/상태 필터 불일치",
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
          description = "일반 회원 또는 보호자 권한이 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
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
  public SuccessResponse<ApplicationResponseDto.MyApplicationListResponse> getMyApplications(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @ParameterObject
      @Valid @ModelAttribute ApplicationRequestDto.MyApplicationListRequest request
  ) {
    return SuccessResponse.of(
        "내가 작성한 신청 목록 조회 성공",
        myApplicationListService.getMyApplications(
            memberPrincipal.memberId(),
            request
        )
    );
  }

  @GetMapping
  @Operation(
      summary = "공고에 접수된 신청 목록 조회",
      description = """
          로그인한 활성 일반 회원(ROLE_USER) 또는 보호자(ROLE_PROTECTOR) 중 해당 공고 작성자만 조회할 수 있습니다.
          삭제된 공고에 접수된 신청 이력도 조회할 수 있습니다.

          요청 본문 없이 postId, status, cursor, size를 쿼리 파라미터로 전달합니다.
          postId는 필수 양수이며, status를 생략하면 모든 신청 상태를 조회합니다.
          ALL 값은 지원하지 않습니다.
          신청 생성 시각 내림차순으로 정렬하고, 생성 시각이 같으면 신청 ID 내림차순으로 정렬합니다.

          첫 페이지에서는 cursor를 생략합니다.
          다음 페이지는 이전 응답의 nextCursor를 그대로 전달하며 같은 로그인 회원, 공고 ID와 상태 필터를 유지해야 합니다.
          빈 문자열, 공백 또는 유효하지 않은 커서는 허용하지 않습니다.
          size는 기본 10이며 1~50 범위에서 다음 페이지 조회 시 변경할 수 있습니다.

          신청자 요약과 신청 처리 정보를 반환하며 응답 시각은 +09:00 오프셋으로 표시합니다.
          마지막 페이지는 nextCursor=null, hasNext=false이며 조회 결과가 없으면 applications는 빈 배열입니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "공고에 접수된 신청 목록 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "postApplicationsSuccess",
                      summary = "공고 1에 접수된 신청이 있는 마지막 페이지",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "공고에 접수된 신청 목록 조회 성공",
                            "data": {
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
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "입력값 또는 커서 검증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "공고 ID 누락 또는 유효하지 않은 조회 조건",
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
                      summary = "유효하지 않은 커서 또는 회원/공고/상태 필터 불일치",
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
          description = "일반 회원/보호자 권한이 없거나 해당 공고 작성자가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "공고별 신청 목록 조회 권한 없음",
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
          responseCode = "404",
          description = "존재하지 않는 공고",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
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
  public SuccessResponse<ApplicationResponseDto.PostApplicationListResponse> getPostApplications(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @ParameterObject
      @Valid @ModelAttribute ApplicationRequestDto.PostApplicationListRequest request
  ) {
    return SuccessResponse.of(
        "공고에 접수된 신청 목록 조회 성공",
        postApplicationListService.getPostApplications(
            memberPrincipal.memberId(),
            request
        )
    );
  }

  @PatchMapping("/{applicationId}/cancel")
  @Operation(
      summary = "신청 취소",
      description = """
          로그인한 활성 일반 회원(ROLE_USER) 또는 보호자(ROLE_PROTECTOR) 중 신청자 본인만 취소할 수 있습니다.
          공고가 삭제되었거나 접수가 마감된 경우에도 접수 상태(APPLIED)의 신청은 취소할 수 있습니다.

          신청 ID는 양수여야 합니다.
          심사 중이거나 이미 처리된 신청은 취소할 수 없습니다.

          신청 상태를 CANCELLED로 변경하고 신청 ID, 상태 및 수정 시각을 반환합니다.
          응답 시각은 +09:00 오프셋으로 표시합니다.
          취소 이력이 남으므로 같은 공고에 다시 신청할 수 없습니다.

          이미 종료된 공고의 상태는 유지합니다.
          종료되지 않은 공고의 접수 마감 시각이 지난 경우, 접수 또는 심사 중인 신청이 남아 있으면 접수를 마감합니다.
          남은 후보가 없으면 공고를 미선정(NO_SELECTION) 사유로 종료합니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "신청 취소 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "cancelSuccess",
                      summary = "신청 취소 성공",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "신청이 취소되었습니다.",
                            "data": {
                              "applicationId": 1,
                              "status": "CANCELLED",
                              "updatedAt": "2026-12-01T15:00:00+09:00"
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "신청 ID 형식이 잘못되었거나 양수가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 신청 ID",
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
          description = "인증 정보가 없거나 유효하지 않은 경우 또는 활성 회원이 아닌 경우",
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
          description = "허용된 역할이 아니거나 신청자 본인이 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "접근 권한 없음",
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
          responseCode = "404",
          description = "신청 또는 연결된 공고가 존재하지 않는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "applicationNotFound",
                      summary = "신청 없음",
                      value = """
                          {
                            "code": "APPLICATION_NOT_FOUND",
                            "message": "존재하지 않는 신청입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "postNotFound",
                      summary = "공고 없음",
                      value = """
                          {
                            "code": "POST_NOT_FOUND",
                            "message": "존재하지 않는 공고입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "신청이 접수 상태(APPLIED)가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "cannotCancel",
                      summary = "취소할 수 없는 신청 상태",
                      value = """
                          {
                            "code": "APPLICATION_CANNOT_BE_CANCELLED",
                            "message": "현재 상태에서는 신청을 취소할 수 없습니다.",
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
  public SuccessResponse<ApplicationResponseDto.ApplicationCancelResponse> cancelApplication(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "취소할 신청의 ID. 양수여야 합니다.",
          required = true,
          example = "1",
          schema = @Schema(type = "integer", format = "int64", minimum = "1")
      )
      @PathVariable("applicationId") Long applicationId
  ) {
    return SuccessResponse.of(
        "신청이 취소되었습니다.",
        applicationService.cancelApplication(
            memberPrincipal.memberId(),
            applicationId
        )
    );
  }

  @PatchMapping("/{applicationId}/review")
  @Operation(
      summary = "신청 심사 시작",
      description = """
          로그인한 활성 보호자(ROLE_PROTECTOR) 중 해당 공고 작성자만 신청 심사를 시작할 수 있습니다.
          삭제된 공고의 신청은 심사할 수 없습니다.

          신청 ID는 양수여야 하며, 신청은 접수 상태(APPLIED)여야 합니다.
          공고는 모집 중(RECRUITING) 또는 접수 마감(RECEPTION_CLOSED) 상태여야 합니다.
          접수 마감 이후에도 해당 상태 조건을 만족하면 심사를 시작할 수 있습니다.

          신청 상태를 UNDER_REVIEW로 변경하고 신청 ID, 상태 및 수정 시각을 반환합니다.
          응답 시각은 +09:00 오프셋으로 표시합니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "신청 심사 시작 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "reviewSuccess",
                      summary = "심사 시작 성공",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "신청 심사가 시작되었습니다.",
                            "data": {
                              "applicationId": 1,
                              "status": "UNDER_REVIEW",
                              "updatedAt": "2026-12-01T15:00:00+09:00"
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "신청 ID 형식이 잘못되었거나 양수가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 신청 ID",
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
          description = "인증 정보가 없거나 유효하지 않은 경우 또는 활성 회원이 아닌 경우",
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
          description = "보호자가 아니거나 해당 공고 작성자가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "접근 권한 없음",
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
          responseCode = "404",
          description = "신청 또는 공고가 존재하지 않거나 공고가 삭제된 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "applicationNotFound",
                      summary = "신청 없음",
                      value = """
                          {
                            "code": "APPLICATION_NOT_FOUND",
                            "message": "존재하지 않는 신청입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "postNotFound",
                      summary = "공고가 없거나 삭제됨",
                      value = """
                          {
                            "code": "POST_NOT_FOUND",
                            "message": "존재하지 않는 공고입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "공고가 심사 가능한 상태가 아니거나 신청이 접수 상태(APPLIED)가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "postAlreadyClosed",
                      summary = "심사할 수 없는 공고 상태",
                      value = """
                          {
                            "code": "POST_ALREADY_CLOSED",
                            "message": "모집 절차가 종료된 공고의 신청은 심사할 수 없습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "cannotReview",
                      summary = "심사를 시작할 수 없는 신청 상태",
                      value = """
                          {
                            "code": "APPLICATION_CANNOT_BE_REVIEWED",
                            "message": "현재 상태에서는 신청 심사를 시작할 수 없습니다.",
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
  public SuccessResponse<ApplicationResponseDto.ApplicationReviewResponse> reviewApplication(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "심사를 시작할 신청의 ID. 양수여야 합니다.",
          required = true,
          example = "1",
          schema = @Schema(type = "integer", format = "int64", minimum = "1")
      )
      @PathVariable("applicationId") Long applicationId
  ) {
    return SuccessResponse.of(
        "신청 심사가 시작되었습니다.",
        applicationService.reviewApplication(
            memberPrincipal.memberId(),
            applicationId
        )
    );
  }

  @PatchMapping("/{applicationId}/reject")
  @Operation(
      summary = "신청 거절",
      description = """
          로그인한 활성 보호자(ROLE_PROTECTOR) 중 해당 공고 작성자만 신청을 거절할 수 있습니다.
          삭제된 공고의 신청은 거절할 수 없습니다.

          신청 ID는 양수여야 하며, 신청은 심사 중(UNDER_REVIEW)이어야 합니다.
          공고는 모집 중(RECRUITING) 또는 접수 마감(RECEPTION_CLOSED) 상태여야 합니다.
          접수 마감 이후에도 해당 상태 조건을 만족하면 신청을 거절할 수 있습니다.

          신청 상태를 REJECTED로 변경하고 거절 사유를 SCREENING_REJECTED로 기록합니다.
          신청 ID, 상태, 수정 시각, 거절 사유 및 거절 시각을 반환합니다.
          응답 시각은 +09:00 오프셋으로 표시합니다.
          거절 이력이 남으므로 신청자는 같은 공고에 다시 신청할 수 없습니다.

          접수 마감 시각에 도달하지 않았다면 공고 상태를 유지합니다.
          접수 마감 시각에 도달한 경우, 접수 또는 심사 중인 신청이 남아 있으면 접수를 마감합니다.
          남은 후보가 없으면 공고를 미선정(NO_SELECTION) 사유로 종료합니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "신청 거절 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "rejectSuccess",
                      summary = "심사 중인 신청 거절 성공",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "신청이 거절되었습니다.",
                            "data": {
                              "applicationId": 1,
                              "status": "REJECTED",
                              "updatedAt": "2026-12-01T15:30:00+09:00",
                              "rejectionReason": "SCREENING_REJECTED",
                              "rejectedAt": "2026-12-01T15:30:00+09:00"
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "신청 ID 형식이 잘못되었거나 양수가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 신청 ID",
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
          description = "인증 정보가 없거나 유효하지 않은 경우 또는 활성 회원이 아닌 경우",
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
          description = "보호자가 아니거나 해당 공고 작성자가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "접근 권한 없음",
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
          responseCode = "404",
          description = "신청 또는 공고가 존재하지 않거나 공고가 삭제된 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "applicationNotFound",
                      summary = "신청 없음",
                      value = """
                          {
                            "code": "APPLICATION_NOT_FOUND",
                            "message": "존재하지 않는 신청입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "postNotFound",
                      summary = "공고가 없거나 삭제됨",
                      value = """
                          {
                            "code": "POST_NOT_FOUND",
                            "message": "존재하지 않는 공고입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "공고가 심사 가능한 상태가 아니거나 신청이 심사 중(UNDER_REVIEW)이 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "postAlreadyClosed",
                      summary = "심사할 수 없는 공고 상태",
                      value = """
                          {
                            "code": "POST_ALREADY_CLOSED",
                            "message": "모집 절차가 종료된 공고의 신청은 심사할 수 없습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "cannotReject",
                      summary = "거절할 수 없는 신청 상태",
                      value = """
                          {
                            "code": "APPLICATION_CANNOT_BE_REJECTED",
                            "message": "현재 상태에서는 신청을 거절할 수 없습니다.",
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
  public SuccessResponse<ApplicationResponseDto.ApplicationRejectResponse> rejectApplication(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "거절할 신청의 ID. 양수여야 합니다.",
          required = true,
          example = "1",
          schema = @Schema(type = "integer", format = "int64", minimum = "1")
      )
      @PathVariable("applicationId") Long applicationId
  ) {
    return SuccessResponse.of(
        "신청이 거절되었습니다.",
        applicationService.rejectApplication(
            memberPrincipal.memberId(),
            applicationId
        )
    );
  }

  @PatchMapping("/{applicationId}/approve")
  @Operation(
      summary = "신청 승인",
      description = """
          로그인한 활성 보호자(ROLE_PROTECTOR) 중 해당 공고 작성자만 신청을 승인할 수 있습니다.
          삭제된 공고의 신청은 승인할 수 없습니다.

          신청 ID는 양수여야 하며, 신청은 심사 중(UNDER_REVIEW)이어야 합니다.
          공고는 모집 중(RECRUITING) 또는 접수 마감(RECEPTION_CLOSED) 상태여야 합니다.
          같은 공고에 이미 승인(APPROVED) 또는 완료(COMPLETED)된 신청이 없어야 합니다.
          접수 마감 이후에도 해당 상태 조건을 만족하면 신청을 승인할 수 있습니다.

          대상 신청을 APPROVED로 변경하고 공고를 선정(MATCHED) 사유로 종료(CLOSED)합니다.
          같은 공고의 다른 접수(APPLIED) 또는 심사 중(UNDER_REVIEW) 신청은 자동 거절됩니다.
          자동 거절된 신청의 사유와 시각도 함께 기록합니다.

          승인된 신청과 종료된 공고의 정보를 반환하며, 응답 시각은 +09:00 오프셋으로 표시합니다.
          신청 승인 시각과 공고 종료 시각은 같습니다.
          승인은 대상자 선정 단계이므로 completedAt과 completionMethod는 null입니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "신청 승인 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "approveSuccess",
                      summary = "신청 승인과 공고 선정 종료",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "신청이 승인되었습니다.",
                            "data": {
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
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "신청 ID 형식이 잘못되었거나 양수가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidInput",
                      summary = "잘못된 신청 ID",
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
          description = "인증 정보가 없거나 유효하지 않은 경우 또는 활성 회원이 아닌 경우",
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
          description = "보호자가 아니거나 해당 공고 작성자가 아닌 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "forbidden",
                      summary = "접근 권한 없음",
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
          responseCode = "404",
          description = "신청 또는 공고가 존재하지 않거나 공고가 삭제된 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "applicationNotFound",
                      summary = "신청 없음",
                      value = """
                          {
                            "code": "APPLICATION_NOT_FOUND",
                            "message": "존재하지 않는 신청입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "postNotFound",
                      summary = "공고가 없거나 삭제됨",
                      value = """
                          {
                            "code": "POST_NOT_FOUND",
                            "message": "존재하지 않는 공고입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "공고가 심사 가능한 상태가 아니거나 신청 승인 조건을 만족하지 않는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "postAlreadyClosed",
                      summary = "심사할 수 없는 공고 상태",
                      value = """
                          {
                            "code": "POST_ALREADY_CLOSED",
                            "message": "모집 절차가 종료된 공고의 신청은 심사할 수 없습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "cannotApprove",
                      summary = "신청이 심사 중이 아니거나 같은 공고에 승인 또는 완료된 신청이 존재함",
                      value = """
                          {
                            "code": "APPLICATION_CANNOT_BE_APPROVED",
                            "message": "현재 상태에서는 신청을 승인할 수 없습니다.",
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
  public SuccessResponse<ApplicationResponseDto.ApplicationApproveResponse> approveApplication(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "승인할 신청의 ID. 양수여야 합니다.",
          required = true,
          example = "1",
          schema = @Schema(type = "integer", format = "int64", minimum = "1")
      )
      @PathVariable("applicationId") Long applicationId
  ) {
    return SuccessResponse.of(
        "신청이 승인되었습니다.",
        applicationService.approveApplication(
            memberPrincipal.memberId(),
            applicationId
        )
    );
  }
}
