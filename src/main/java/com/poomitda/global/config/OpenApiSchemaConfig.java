package com.poomitda.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.Schema;
import java.util.*;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiSchemaConfig {

  /**
   * 생성된 OpenAPI 스키마를 기존 API의 null 허용 및 입력 제약과 일치시킨다.
   *
   * @return 문서 스키마 보정기
   */
  @Bean
  public OpenApiCustomizer poomitdaSchemaCustomizer() {
    return openApi -> {
      allowNullableEnums(openApi);
      restrictPledgeToTrue(openApi);
      restrictVoidDataToNull(openApi);
      correctMinimumLengths(openApi);
    };
  }

  private void allowNullableEnums(OpenAPI openApi) {
    Map<String, List<String>> fields = Map.ofEntries(
        Map.entry("SignupRequest", List.of("preferredRegion", "preferredSpecies")),
        Map.entry("UpdateMyInfoRequest", List.of("preferredRegion", "preferredSpecies")),
        Map.entry("MyInfoResponse", List.of("preferredRegion", "preferredSpecies")),
        Map.entry("UpdateMyInfoResponse", List.of("preferredRegion", "preferredSpecies")),
        Map.entry("PostDetailResponse", List.of("closedReason")),
        Map.entry("PostListItemResponse", List.of("closedReason")),
        Map.entry("ApplicationDetailResponse", List.of("completionMethod", "rejectionReason")),
        Map.entry("MyApplicationListItemResponse", List.of("completionMethod", "rejectionReason")),
        Map.entry("PostApplicationListItemResponse", List.of("completionMethod", "rejectionReason")),
        Map.entry("ApplicationApproveResponse", List.of("completionMethod"))
    );

    fields.forEach((schemaName, propertyNames) ->
        propertyNames.forEach(propertyName -> {
          Schema<?> schema = property(openApi, schemaName, propertyName);
          if (schema != null && schema.getEnum() != null && !schema.getEnum().contains(null)) {
            schema.addEnumItemObject(null);
          }
        })
    );
  }

  private void restrictPledgeToTrue(OpenAPI openApi) {
    Schema<?> original = property(openApi, "CreateApplicationRequest", "pledgeAgreed");
    if (original == null) return;

    // 문자열 "true"가 아닌 boolean true만 허용한다.
    Schema<Boolean> pledge = new Schema<>();
    pledge.setTypes(Set.of("boolean"));
    pledge.setEnum(List.of(Boolean.TRUE));
    pledge.setDescription(original.getDescription());
    pledge.setExample(Boolean.TRUE);

    Schema<?> requestSchema = openApi
        .getComponents()
        .getSchemas().get("CreateApplicationRequest");

    requestSchema.getProperties().put("pledgeAgreed", pledge);
  }

  private void restrictVoidDataToNull(OpenAPI openApi) {
    Schema<?> data = property(openApi, "SuccessResponseVoid", "data");
    if (data == null) return;

    data.setType("null");
    data.setTypes(Set.of("null"));
  }

  private void correctMinimumLengths(OpenAPI openApi) {
    Map<String, List<String>> fields = Map.of(
        "LoginRequest", List.of("email"),
        "SignupRequest", List.of("email", "nickname"),
        "CreatePostRequest", List.of("title", "breed", "district", "fosterPeriod"),
        "PostImageRequest", List.of("imageUrl"),
        "CreateApplicationRequest", List.of("occupation", "familyAges")
    );

    fields.forEach((schemaName, propertyNames) ->
        propertyNames.forEach(propertyName -> {
          Schema<?> schema = property(openApi, schemaName, propertyName);
          if (schema != null) schema.setMinLength(1);
        })
    );

    // ParameterObject의 쿼리 입력은 components가 아닌 해당 operation에 생성된다.
    if (openApi.getPaths() == null) return;
    Map<String, String> queryFields = Map.of(
        "/api/members/check-email", "email",
        "/api/members/check-nickname", "nickname",
        "/api/posts", "district"
    );
    queryFields.forEach((path, parameterName) -> {
      var pathItem = openApi.getPaths().get(path);
      if (pathItem == null || pathItem.getGet() == null
          || pathItem.getGet().getParameters() == null) return;

      pathItem.getGet().getParameters().stream()
          .filter(parameter -> "query".equals(parameter.getIn())
              && parameterName.equals(parameter.getName()))
          .filter(parameter -> parameter.getSchema() != null)
          .forEach(parameter -> parameter.getSchema().setMinLength(1));
    });
  }

  private Schema<?> property(OpenAPI openApi, String schemaName, String propertyName) {
    if (openApi.getComponents() == null || openApi.getComponents().getSchemas() == null) {
      return null;
    }
    Schema<?> schema = openApi.getComponents().getSchemas().get(schemaName);
    if (schema == null || schema.getProperties() == null) return null;
    return schema.getProperties().get(propertyName);
  }
}
