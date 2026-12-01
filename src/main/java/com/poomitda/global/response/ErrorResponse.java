package com.poomitda.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.poomitda.global.exception.ErrorCode;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "공통 오류 응답")
public final class ErrorResponse {

  @Schema(
      description = "오류 원인을 구분하는 코드",
      example = "INVALID_INPUT_VALUE",
      requiredMode = Schema.RequiredMode.REQUIRED
  )
  private final String code;

  @Schema(
      description = "오류에 대한 안내 메시지",
      example = "입력값이 올바르지 않습니다.",
      requiredMode = Schema.RequiredMode.REQUIRED
  )
  private final String message;

  @Schema(
      description = "오류 응답에서는 항상 null입니다.",
      types = {"null"},
      requiredMode = Schema.RequiredMode.REQUIRED
  )
  private final Void data;

  private ErrorResponse(ErrorCode errorCode, String message) {
    this.code = errorCode.getCode();
    this.message = message;
    this.data = null;
  }

  // 전달받은 오류 코드에 정의된 기본 메시지 사용
  public static ErrorResponse of(ErrorCode errorCode) {
    return new ErrorResponse(errorCode, errorCode.getMessage());
  }

  // 상황에 맞는 별도 메시지 사용
  public static ErrorResponse of(ErrorCode errorCode, String message) {
    return new ErrorResponse(errorCode, message);
  }
}