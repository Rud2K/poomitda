package com.poomitda.domain.auth.controller;

import com.poomitda.domain.auth.dto.*;
import com.poomitda.domain.auth.service.AuthService;
import com.poomitda.global.response.*;
import com.poomitda.global.security.principal.MemberPrincipal;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "인증", description = "로그인, 로그아웃 및 토큰 재발급 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

  private final AuthService authService;

  @Operation(
      summary = "로그인",
      description = """
          이메일과 비밀번호로 로그인하고 Access Token과 Refresh Token을 발급합니다.
          Access Token 인증 없이 요청할 수 있습니다.

          활동 가능한 회원만 로그인할 수 있습니다.
          로그인에 성공하면 해당 회원의 기존 Refresh Token을 새 토큰으로 교체합니다.

          Authorization 헤더는 필요하지 않습니다.
          유효하지 않은 Authorization 헤더를 함께 보내면 인증 필터에서 401을 반환합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "로그인 성공",
          useReturnTypeSchema = true,
          headers = @Header(
              name = "Cache-Control",
              description = "토큰이 포함된 응답을 저장하지 않도록 지정",
              schema = @Schema(type = "string", example = "no-store")
          ),
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "loginSuccess",
                  summary = "일반 회원 로그인 성공",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "로그인에 성공했습니다.",
                        "data": {
                          "accessToken": "example-access-token",
                          "refreshToken": "example-refresh-token",
                          "memberId": 3,
                          "nickname": "user1-poomitda",
                          "role": "ROLE_USER"
                        }
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "이메일 또는 비밀번호 입력값 검증 실패, 요청 본문 누락 또는 잘못된 JSON",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = @ExampleObject(
                  name = "invalidInput",
                  summary = "잘못된 로그인 요청",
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
          description = "로그인 실패 또는 함께 전달한 Authorization 헤더의 인증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "loginFailed",
                      summary = "이메일이나 비밀번호 불일치 또는 활동 불가능한 회원",
                      value = """
                          {
                            "code": "LOGIN_FAILED",
                            "message": "이메일 또는 비밀번호가 일치하지 않습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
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
  @PostMapping("/login")
  public ResponseEntity<SuccessResponse<AuthResponseDto.LoginResponse>> login(
      @Valid @RequestBody AuthRequestDto.LoginRequest request
  ) {
    return ResponseEntity.ok()
        .header(HttpHeaders.CACHE_CONTROL, "no-store")
        .body(
            SuccessResponse.of(
                "로그인에 성공했습니다.",
                authService.login(request)
            )
        );
  }

  @Operation(
      summary = "로그아웃",
      description = """
          현재 로그인한 회원의 저장된 Refresh Token을 삭제합니다.
          유효한 Access Token 인증이 필요하며 요청 본문은 없습니다.

          저장된 Refresh Token이 없어도 정상 처리합니다.
          로그아웃 후 삭제된 Refresh Token으로는 토큰을 재발급할 수 없습니다.
          이미 발급된 Access Token을 즉시 무효화하지는 않습니다.
          """,
      security = @SecurityRequirement(name = "bearerAuth")
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "로그아웃 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "logoutSuccess",
                  summary = "로그아웃 처리 완료",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "성공적으로 로그아웃되었습니다.",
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
  @PostMapping("/logout")
  public ResponseEntity<SuccessResponse<Void>> logout(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal
  ) {
    authService.logout(memberPrincipal.memberId());
    return ResponseEntity.ok()
        .body(
            SuccessResponse.of(
                "성공적으로 로그아웃되었습니다."
            )
        );
  }

  @Operation(
      summary = "토큰 재발급",
      description = """
          유효한 Refresh Token으로 새로운 Access Token과 Refresh Token을 발급합니다.
          Access Token 인증과 요청 본문은 필요하지 않습니다.
          Refresh-Token 헤더에는 Bearer 접두사 없이 토큰 원문만 전달합니다.

          재발급에 성공하면 기존 Refresh Token을 새 토큰으로 교체합니다.
          이후 재발급에는 응답으로 받은 새로운 Refresh Token을 사용해야 합니다.

          Refresh-Token 헤더가 없거나 토큰이 유효하지 않으면 401을 반환합니다.
          유효하지 않은 Authorization 헤더를 함께 보내면 인증 필터에서 401을 반환합니다.
          """
  )
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "토큰 재발급 성공",
          useReturnTypeSchema = true,
          headers = @Header(
              name = "Cache-Control",
              description = "토큰이 포함된 응답을 저장하지 않도록 지정",
              schema = @Schema(type = "string", example = "no-store")
          ),
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = @ExampleObject(
                  name = "reissueSuccess",
                  summary = "새로운 토큰 발급 완료",
                  value = """
                      {
                        "code": "SUCCESS",
                        "message": "토큰이 성공적으로 재발급되었습니다.",
                        "data": {
                          "accessToken": "example-reissued-access-token",
                          "refreshToken": "example-reissued-refresh-token"
                        }
                      }
                      """
              )
          )
      ),
      @ApiResponse(
          responseCode = "401",
          description = "Refresh Token 검증 실패 또는 함께 전달한 Authorization 헤더의 인증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "invalidRefreshToken",
                      summary = "Refresh Token 누락, 만료, 불일치 또는 재발급 불가능한 회원",
                      value = """
                          {
                            "code": "INVALID_REFRESH_TOKEN",
                            "message": "Refresh Token이 유효하지 않습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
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
  @PostMapping("/reissue")
  public ResponseEntity<SuccessResponse<AuthResponseDto.ReissueResponse>> reissue(
      @Parameter(
          description = "Refresh Token 원문. Bearer 접두사 없이 전달하며, "
              + "누락하거나 유효하지 않으면 401 INVALID_REFRESH_TOKEN을 반환합니다.",
          example = "example-refresh-token",
          required = true,
          schema = @Schema(type = "string")
      )
      @RequestHeader(value = "Refresh-Token", required = false) String refreshToken
  ) {
    return ResponseEntity.ok()
        .header(HttpHeaders.CACHE_CONTROL, "no-store")
        .body(
            SuccessResponse.of(
                "토큰이 성공적으로 재발급되었습니다.",
                authService.reissue(refreshToken)
            )
        );
  }
}
