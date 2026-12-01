package com.poomitda.global.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {

  /**
   * API 기본 정보와 JWT Bearer 인증 방식을 문서에 등록한다.
   *
   * @return OpenAPI 문서 설정
   */
  @Bean
  public OpenAPI poomitdaOpenAPI() {
    return new OpenAPI()
        .info(new Info()
            .title("품잇다 API")
            .version("0.0.1")
            .description("반려동물 임시보호 & 입양 매칭 플랫폼 품잇다의 API 문서입니다.")
        )
        .components(new Components()
            .addSecuritySchemes(
                "bearerAuth",
                new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT")
                    .description("로그인으로 발급받은 Access Token만 입력하세요.")
            )
        );
  }
}
