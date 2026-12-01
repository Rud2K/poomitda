package com.poomitda.domain.member.controller;

import com.poomitda.domain.member.dto.*;
import com.poomitda.domain.member.service.MemberService;
import com.poomitda.global.exception.CommonErrorCode;
import com.poomitda.global.exception.exception.BusinessException;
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
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Tag(name = "회원", description = "회원가입, 중복 확인, 회원 정보 조회 및 수정, 탈퇴 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/members")
public class MemberController {

  private final MemberService memberService;

  @Operation(
      summary = "회원가입",
      description = """
          이메일, 비밀번호, 닉네임으로 회원가입합니다.
          Access Token 인증 없이 요청할 수 있습니다.

          이메일과 닉네임은 탈퇴 회원을 포함하여 중복될 수 없습니다.
          선호 지역과 선호 동물 종류는 선택 항목입니다.

          회원가입 성공 응답에는 회원 ID, 이메일, 닉네임을 반환합니다.
          인증 토큰은 로그인 API에서 발급받습니다.

          Authorization 헤더는 필요하지 않습니다.
          유효하지 않은 Authorization 헤더를 함께 보내면 인증 필터에서 401을 반환합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "회원가입 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "signupSuccess",
                  summary = "회원가입 완료",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "회원 가입이 완료되었습니다.",
                        "data": {
                          "memberId": 3,
                          "email": "user1-poomitda@example.com",
                          "nickname": "user1-poomitda"
                        }
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "입력값 검증 실패, 요청 본문 누락 또는 잘못된 JSON",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidInput",
                  summary = "잘못된 회원가입 요청",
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
          description = "함께 전달한 Authorization 헤더의 인증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "유효하지 않은 Authorization 헤더 전달",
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
          responseCode = "409",
          description = "탈퇴 회원을 포함한 이메일 또는 닉네임 중복",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "duplicateEmail",
                      summary = "이메일 중복",
                      value = """
                          {
                            "code": "DUPLICATE_EMAIL",
                            "message": "이미 존재하거나 사용 중인 이메일입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "duplicateNickname",
                      summary = "닉네임 중복",
                      value = """
                          {
                            "code": "DUPLICATE_NICKNAME",
                            "message": "이미 존재하거나 사용 중인 닉네임입니다.",
                            "data": null
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @PostMapping("/signup")
  public SuccessResponse<MemberResponseDto.SignupResponse> signup(
      @Valid @RequestBody MemberRequestDto.SignupRequest request
  ) {
    return SuccessResponse.of(
        "회원 가입이 완료되었습니다.",
        memberService.signup(request)
    );
  }

  @Operation(
      summary = "이메일 중복 확인",
      description = """
          회원가입에 사용할 이메일의 중복 여부를 확인합니다.
          Access Token 인증 없이 요청할 수 있으며 요청 본문은 없습니다.
          email 쿼리 파라미터로 확인할 이메일을 전달합니다.

          탈퇴 회원을 포함하여 같은 이메일이 존재하면 409를 반환합니다.
          사용 가능한 이메일이면 200을 반환합니다.

          중복 확인 성공이 해당 이메일의 사용을 예약하는 것은 아니며,
          회원가입 시 중복 여부를 다시 확인합니다.

          Authorization 헤더는 필요하지 않습니다.
          유효하지 않은 Authorization 헤더를 함께 보내면 인증 필터에서 401을 반환합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "사용 가능한 이메일",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "emailAvailable",
                  summary = "이메일 중복 없음",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "사용 가능한 이메일입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "이메일 누락, 공백, 형식 오류 또는 최대 길이 초과",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidEmail",
                  summary = "이메일 입력값 검증 실패",
                  value = """
                      {
                        "code": "INVALID_INPUT_VALUE",
                        "message": "이메일 형식이 올바르지 않습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "함께 전달한 Authorization 헤더의 인증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "유효하지 않은 Authorization 헤더 전달",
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
          responseCode = "409",
          description = "탈퇴 회원을 포함한 이메일 중복",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "duplicateEmail",
                  summary = "이미 등록된 이메일",
                  value = """
                      {
                        "code": "DUPLICATE_EMAIL",
                        "message": "이미 존재하거나 사용 중인 이메일입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @GetMapping("/check-email")
  public SuccessResponse<Void> checkEmail(
      @ParameterObject
      @Valid @ModelAttribute MemberRequestDto.CheckEmailRequest request,
      @Parameter(hidden = true)
      BindingResult bindingResult
  ) {
    if (bindingResult.hasErrors()) {
      throw new BusinessException(
          CommonErrorCode.INVALID_INPUT_VALUE,
          "이메일 형식이 올바르지 않습니다."
      );
    }

    memberService.checkEmail(request.email());
    return SuccessResponse.of("사용 가능한 이메일입니다.");
  }

  @Operation(
      summary = "닉네임 중복 확인",
      description = """
          회원가입에 사용할 닉네임의 중복 여부를 확인합니다.
          Access Token 인증 없이 요청할 수 있으며 요청 본문은 없습니다.
          nickname 쿼리 파라미터로 확인할 닉네임을 전달합니다.

          탈퇴 회원을 포함하여 같은 닉네임이 존재하면 409를 반환합니다.
          사용 가능한 닉네임이면 200을 반환합니다.

          중복 확인 성공이 해당 닉네임의 사용을 예약하는 것은 아니며,
          회원가입 시 중복 여부를 다시 확인합니다.

          Authorization 헤더는 필요하지 않습니다.
          유효하지 않은 Authorization 헤더를 함께 보내면 인증 필터에서 401을 반환합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "사용 가능한 닉네임",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "nicknameAvailable",
                  summary = "닉네임 중복 없음",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "사용 가능한 닉네임입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "닉네임 누락, 공백 또는 최대 길이 초과",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidNickname",
                  summary = "닉네임 입력값 검증 실패",
                  value = """
                      {
                        "code": "INVALID_INPUT_VALUE",
                        "message": "닉네임 형식이 올바르지 않습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "함께 전달한 Authorization 헤더의 인증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "유효하지 않은 Authorization 헤더 전달",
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
          responseCode = "409",
          description = "탈퇴 회원을 포함한 닉네임 중복",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "duplicateNickname",
                  summary = "이미 등록된 닉네임",
                  value = """
                      {
                        "code": "DUPLICATE_NICKNAME",
                        "message": "이미 존재하거나 사용 중인 닉네임입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @GetMapping("/check-nickname")
  public SuccessResponse<Void> checkNickname(
      @ParameterObject
      @Valid @ModelAttribute MemberRequestDto.CheckNicknameRequest request,
      @Parameter(hidden = true)
      BindingResult bindingResult
  ) {
    if (bindingResult.hasErrors()) {
      throw new BusinessException(
          CommonErrorCode.INVALID_INPUT_VALUE,
          "닉네임 형식이 올바르지 않습니다."
      );
    }

    memberService.checkNickname(request.nickname());
    return SuccessResponse.of("사용 가능한 닉네임입니다.");
  }

  @Operation(
      summary = "내 정보 조회",
      description = """
          현재 로그인한 회원의 기본 정보와 선호 정보, 평균 평점 및 후기 수를 조회합니다.
          유효한 Access Token 인증이 필요하며 요청 본문과 쿼리 파라미터는 없습니다.

          설정하지 않은 선호 지역과 선호 동물 종류는 null을 반환합니다.
          후기가 없으면 평균 평점은 null이고 후기 수는 0입니다.
          """,
      security = @SecurityRequirement(name = "bearerAuth")
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "내 정보 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "myInfoSuccess",
                  summary = "후기가 있는 회원의 내 정보",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "요청이 성공적으로 처리되었습니다.",
                        "data": {
                          "memberId": 3,
                          "email": "user1-poomitda@example.com",
                          "nickname": "user1-poomitda",
                          "preferredRegion": "SEOUL",
                          "preferredSpecies": "DOG",
                          "role": "ROLE_USER",
                          "status": "ACTIVE",
                          "averageRating": 4.5,
                          "reviewCount": 2
                        }
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "Access Token 인증 실패 또는 활동 불가능한 회원",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "인증 정보가 없거나 유효하지 않은 경우",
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
          responseCode = "404",
          description = "인증 처리 후 서비스 조회 시 회원을 찾을 수 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "memberNotFound",
                  summary = "조회할 회원 없음",
                  value = """
                      {
                        "code": "MEMBER_NOT_FOUND",
                        "message": "존재하지 않는 회원입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @GetMapping("/me")
  public SuccessResponse<MemberResponseDto.MyInfoResponse> getMyInfo(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal
  ) {
    return SuccessResponse.of(
        "요청이 성공적으로 처리되었습니다.",
        memberService.getMyInfo(memberPrincipal.memberId())
    );
  }

  @Operation(
      summary = "내 정보 수정",
      description = """
          현재 로그인한 회원의 닉네임과 선호 정보를 부분 수정합니다.
          유효한 Access Token 인증이 필요합니다.

          생략한 필드는 기존 값을 유지합니다.
          빈 객체 {}는 변경 없이 현재 정보를 반환합니다.

          닉네임은 null이나 공백을 허용하지 않으며 최대 50자입니다.
          기존 닉네임과 같은 값은 허용하고, 다른 회원의 닉네임과 중복되면 409를 반환합니다.
          중복 검사에는 탈퇴 회원도 포함합니다.

          선호 지역과 선호 동물 종류에 null을 전달하면 해당 설정을 해제합니다.
          """,
      security = @SecurityRequirement(name = "bearerAuth"),
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
          required = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = MemberRequestDto.UpdateMyInfoRequest.class),
              examples = {
                  @ExampleObject(
                      name = "changeValues",
                      summary = "닉네임과 선호 정보 변경",
                      value = """
                          {
                            "nickname": "user1-poomitda-updated",
                            "preferredRegion": "BUSAN",
                            "preferredSpecies": "CAT"
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "clearPreferences",
                      summary = "닉네임은 유지하고 선호 정보 해제",
                      value = """
                          {
                            "preferredRegion": null,
                            "preferredSpecies": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "keepValues",
                      summary = "변경 없이 현재 정보 유지",
                      value = """
                          {}
                          """
                  )
              }
          )
      )
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "내 정보 수정 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "updateMyInfoSuccess",
                      summary = "닉네임과 선호 정보 변경 완료",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "회원 정보가 수정되었습니다.",
                            "data": {
                              "memberId": 3,
                              "nickname": "user1-poomitda-updated",
                              "preferredRegion": "BUSAN",
                              "preferredSpecies": "CAT"
                            }
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "clearPreferencesSuccess",
                      summary = "선호 정보 해제 완료",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "회원 정보가 수정되었습니다.",
                            "data": {
                              "memberId": 3,
                              "nickname": "user1-poomitda",
                              "preferredRegion": null,
                              "preferredSpecies": null
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "입력값 검증 실패, 요청 본문 누락 또는 잘못된 JSON",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidInput",
                  summary = "잘못된 수정 요청",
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
          description = "Access Token 인증 실패 또는 활동 불가능한 회원",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "인증 정보가 없거나 유효하지 않은 경우",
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
          responseCode = "404",
          description = "인증 처리 후 서비스 조회 시 회원을 찾을 수 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "memberNotFound",
                  summary = "조회할 회원 없음",
                  value = """
                      {
                        "code": "MEMBER_NOT_FOUND",
                        "message": "존재하지 않는 회원입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "탈퇴 회원을 포함한 다른 회원의 닉네임과 중복",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "duplicateNickname",
                  summary = "닉네임 중복",
                  value = """
                      {
                        "code": "DUPLICATE_NICKNAME",
                        "message": "이미 존재하거나 사용 중인 닉네임입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @PatchMapping("/me")
  public SuccessResponse<MemberResponseDto.UpdateMyInfoResponse> updateMyInfo(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Valid @RequestBody MemberRequestDto.UpdateMyInfoRequest request
  ) {
    return SuccessResponse.of(
        "회원 정보가 수정되었습니다.",
        memberService.updateMyInfo(memberPrincipal.memberId(), request)
    );
  }

  @Operation(
      summary = "회원 공개 프로필 조회",
      description = """
          회원 ID로 닉네임, 권한, 작성 공고 수, 평균 평점과 후기 수를 조회합니다.
          Access Token 인증 없이 요청할 수 있으며 요청 본문은 없습니다.

          존재하지 않거나 탈퇴한 회원은 조회할 수 없습니다.

          작성 공고 수는 모집 상태와 관계없이 삭제되지 않은 공고를 집계합니다.
          후기가 없으면 평균 평점은 null이고 후기 수는 0입니다.

          Authorization 헤더는 필요하지 않습니다.
          유효하지 않은 Authorization 헤더를 함께 보내면 인증 필터에서 401을 반환합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "회원 공개 프로필 조회 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "publicProfileSuccess",
                  summary = "후기가 있는 회원의 공개 프로필",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "회원 프로필 조회 성공",
                        "data": {
                          "memberId": 3,
                          "nickname": "user1-poomitda",
                          "role": "ROLE_USER",
                          "postCount": 0,
                          "averageRating": 4.5,
                          "reviewCount": 2
                        }
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "회원 ID를 Long 타입으로 변환할 수 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidMemberId",
                  summary = "회원 ID에 숫자가 아닌 값 등을 전달한 경우",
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
          description = "함께 전달한 Authorization 헤더의 인증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "유효하지 않은 Authorization 헤더 전달",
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
          responseCode = "404",
          description = "존재하지 않거나 탈퇴한 회원",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "memberNotFound",
                  summary = "조회할 회원 없음",
                  value = """
                      {
                        "code": "MEMBER_NOT_FOUND",
                        "message": "존재하지 않는 회원입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @GetMapping("/{memberId}")
  public SuccessResponse<MemberResponseDto.PublicProfileResponse> getPublicProfile(
      @Parameter(
          description = "조회할 회원의 ID",
          example = "3",
          required = true,
          schema = @Schema(type = "integer", format = "int64")
      )
      @PathVariable("memberId") Long memberId
  ) {
    return SuccessResponse.of(
        "회원 프로필 조회 성공",
        memberService.getPublicProfile(memberId)
    );
  }

  @Operation(
      summary = "회원 탈퇴",
      description = """
          현재 로그인한 회원을 탈퇴 처리합니다.
          유효한 Access Token 인증이 필요하며 요청 본문과 쿼리 파라미터는 없습니다.

          다음 중 하나라도 해당하면 409를 반환합니다.

          - 본인이 작성한 공고가 RECRUITING 또는 RECEPTION_CLOSED 상태인 경우
          - 본인이 신청한 내역이 APPLIED, UNDER_REVIEW 또는 APPROVED 상태인 경우
          - 본인이 작성한 공고에 APPLIED, UNDER_REVIEW 또는 APPROVED 신청이 있는 경우

          공고의 삭제 여부와 관계없이 위 조건을 검사합니다.
          종료된 공고라도 진행 중인 신청이 있으면 신청자와 공고 작성자 모두 탈퇴할 수 없습니다.

          성공하면 회원 상태를 DELETED로 변경하고 탈퇴 시각을 기록하며 저장된 Refresh Token을 삭제합니다.
          탈퇴 후에는 로그인, 토큰 재발급 및 기존 Access Token을 이용한 인증이 불가능합니다.
          """,
      security = @SecurityRequirement(name = "bearerAuth")
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "회원 탈퇴 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "withdrawSuccess",
                  summary = "진행 업무가 없는 회원의 탈퇴 완료",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "회원 탈퇴가 완료되었습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "Access Token 인증 실패 또는 활동 불가능한 회원",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "unauthorized",
                  summary = "인증 정보가 없거나 유효하지 않은 경우",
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
          responseCode = "404",
          description = "인증 처리 후 서비스 조회 시 회원을 찾을 수 없는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "memberNotFound",
                  summary = "탈퇴 처리할 회원 없음",
                  value = """
                      {
                        "code": "MEMBER_NOT_FOUND",
                        "message": "존재하지 않는 회원입니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "409",
          description = "작성 공고 또는 신청자/공고 작성자로서 진행 중인 업무가 존재하는 경우",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "cannotWithdrawActiveProcess",
                  summary = "진행 업무로 인한 탈퇴 제한",
                  value = """
                      {
                        "code": "CANNOT_WITHDRAW_ACTIVE_PROCESS",
                        "message": "진행 중인 입양/임보 신청 내역이나 모집 중인 공고가 있어 탈퇴할 수 없습니다.",
                        "data": null
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "500",
          description = "서버 내부 오류",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "internalServerError",
                  summary = "예상하지 못한 서버 오류",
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
  @DeleteMapping("/me")
  public SuccessResponse<Void> withdraw(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal
  ) {
    memberService.withdraw(memberPrincipal.memberId());
    return SuccessResponse.of("회원 탈퇴가 완료되었습니다.");
  }
}
