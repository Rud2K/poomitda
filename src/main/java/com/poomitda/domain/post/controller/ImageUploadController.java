package com.poomitda.domain.post.controller;

import com.poomitda.domain.post.dto.PostResponseDto;
import com.poomitda.domain.post.service.ImageUploadService;
import com.poomitda.global.response.*;
import com.poomitda.global.security.principal.MemberPrincipal;
import io.swagger.v3.oas.annotations.*;
import io.swagger.v3.oas.annotations.media.*;
import io.swagger.v3.oas.annotations.responses.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/images")
@Tag(name = "이미지", description = "공고 이미지 업로드 API")
public class ImageUploadController {

  private final ImageUploadService imageUploadService;

  @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  @Operation(
      summary = "이미지 업로드",
      requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(required = true),
      description = """
          활성 보호자 회원만 이미지 파일 한 개를 업로드할 수 있습니다.
          multipart/form-data의 필수 file 부분으로 전달합니다.

          JPEG(jpg/jpeg), PNG, WebP 형식을 지원하며 파일 크기는 5MB(5,242,880바이트) 이하,
          가로와 세로 픽셀 수의 곱은 2,500만 이하여야 합니다.
          파일 확장자와 실제 이미지 형식이 일치해야 하며 이미지 내용을 읽을 수 있어야 합니다.

          multipart 요청 전체 크기 제한은 6MB이며 구분자와 각 부분의 헤더도 포함됩니다.

          업로드 성공 시 공고에 연결하기 전의 PENDING 이력을 저장하고 이미지 키와 URL을 반환합니다.
          공고 등록의 images 항목에는 반환받은 imageUrl을 사용합니다.
          """
  )
  @SecurityRequirement(name = "bearerAuth")
  @ApiResponses({
      @ApiResponse(
          responseCode = "200",
          description = "이미지 업로드 성공",
          useReturnTypeSchema = true,
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              examples = {
                  @ExampleObject(
                      name = "imageUploadSuccess",
                      summary = "보호자 회원의 이미지 업로드 완료",
                      value = """
                          {
                            "code": "SUCCESS",
                            "message": "이미지 업로드 처리 성공",
                            "data": {
                              "imageKey": "posts/1/550e8400-e29b-41d4-a716-446655440000.jpg",
                              "imageUrl": "https://poomitda-example.s3.ap-northeast-2.amazonaws.com/posts/1/550e8400-e29b-41d4-a716-446655440000.jpg"
                            }
                          }
                          """
                  )
              }
          )
      ),
      @ApiResponse(
          responseCode = "400",
          description = "파일 누락, 빈 파일 또는 이미지 검증 실패",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "missingFile",
                      summary = "file 부분 누락",
                      value = """
                          {
                            "code": "INVALID_INPUT_VALUE",
                            "message": "입력값이 올바르지 않습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "emptyFile",
                      summary = "내용이 없는 파일",
                      value = """
                          {
                            "code": "INVALID_INPUT_VALUE",
                            "message": "이미지 파일은 필수 입력 항목입니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "invalidImage",
                      summary = "지원하지 않는 형식, 확장자 불일치 또는 유효하지 않은 이미지",
                      value = """
                          {
                            "code": "UPLOAD_NOT_ALLOWED",
                            "message": "JPEG, PNG, WebP 형식의 유효한 이미지만 업로드할 수 있습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "tooManyPixels",
                      summary = "2,500만 픽셀 초과",
                      value = """
                          {
                            "code": "UPLOAD_NOT_ALLOWED",
                            "message": "이미지는 2,500만 픽셀 이하여야 합니다.",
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
                      summary = "업로드 권한 없음",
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
          responseCode = "413",
          description = "파일 또는 multipart 요청 크기 초과",
          content = @Content(
              mediaType = MediaType.APPLICATION_JSON_VALUE,
              schema = @Schema(implementation = ErrorResponse.class),
              examples = {
                  @ExampleObject(
                      name = "multipartTooLarge",
                      summary = "multipart 처리 중 크기 제한 초과",
                      value = """
                          {
                            "code": "PAYLOAD_TOO_LARGE",
                            "message": "허용된 요청 크기를 초과했습니다.",
                            "data": null
                          }
                          """
                  ),
                  @ExampleObject(
                      name = "fileTooLarge",
                      summary = "파일 검증 중 5MB 초과",
                      value = """
                          {
                            "code": "PAYLOAD_TOO_LARGE",
                            "message": "이미지 파일 크기는 5MB 이하여야 합니다.",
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
                      summary = "이미지 저장 또는 업로드 이력 저장 등의 처리 실패",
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
  public SuccessResponse<PostResponseDto.ImageUploadResponse> upload(
      @Parameter(hidden = true)
      @AuthenticationPrincipal MemberPrincipal memberPrincipal,
      @Parameter(
          description = "업로드할 이미지 파일. JPEG, PNG, WebP 형식이며 5MB 및 2,500만 픽셀 이하여야 합니다.",
          required = true,
          schema = @Schema(type = "string", format = "binary")
      )
      @RequestPart("file")MultipartFile file
  ) {
    return SuccessResponse.of(
        "이미지 업로드 처리 성공",
        imageUploadService.upload(memberPrincipal.memberId(), file)
    );
  }
}
