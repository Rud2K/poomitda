package com.poomitda.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.ALWAYS)
@Schema(description = "공통 성공 응답")
public final class SuccessResponse<T> {

  @Schema(
      description = "처리 결과 코드",
      example = "SUCCESS",
      allowableValues = {"SUCCESS"},
      requiredMode = Schema.RequiredMode.REQUIRED
  )
  private final String code;

  @Schema(
      description = "API별 성공 메시지",
      requiredMode = Schema.RequiredMode.REQUIRED
  )
  private final String message;

  @Schema(
      description = "API별 응답 데이터. 반환 데이터가 없는 성공 응답에서는 null입니다.",
      requiredMode = Schema.RequiredMode.REQUIRED
  )
  private final T data;

  private SuccessResponse(String message, T data) {
    this.code = "SUCCESS";
    this.message = message;
    this.data = data;
  }

  // 응답 데이터가 있는 성공 응답
  public static <T> SuccessResponse<T> of(String message, T data) {
    return new SuccessResponse<>(message, data);
  }

  // 응답 데이터가 없는 성공 응답
  public static SuccessResponse<Void> of(String message) {
    return new SuccessResponse<>(message, null);
  }
}