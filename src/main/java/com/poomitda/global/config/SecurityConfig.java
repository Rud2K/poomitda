package com.poomitda.global.config;

import com.poomitda.domain.member.service.MemberAuthenticationService;
import com.poomitda.global.security.handler.*;
import com.poomitda.global.security.jwt.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

  private final CustomAuthenticationEntryPoint authenticationEntryPoint;
  private final CustomAccessDeniedHandler accessDeniedHandler;
  private final JwtTokenProvider jwtTokenProvider;
  private final MemberAuthenticationService memberAuthenticationService;

  /**
   * 헤더 기반 토큰 인증을 위한 보안 정책과 접근 규칙을 설정한다.
   *
   * @param http HTTP 보안 설정을 구성하는 빌더
   * @return 설정이 적용된 보안 필터 체인
   */
  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http
  ) {
    http
        // 인증 쿠키 없이 요청 헤더로 토큰을 전달하므로 CSRF 보호 비활성화
        .csrf(AbstractHttpConfigurer::disable)

        // 인증 정보를 HTTP 세션에 저장하거나 세션에서 조회하지 않음
        .sessionManagement(session -> session
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        )

        // 직접 구현할 JSON 로그인 API를 사용
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable)

        // Access Token을 검증하고 인증 정보를 등록
        .addFilterBefore(
            new JwtAuthenticationFilter(
                jwtTokenProvider,
                authenticationEntryPoint,
                memberAuthenticationService
            ),
            UsernamePasswordAuthenticationFilter.class
        )

        // 인증 실패 및 권한 부족 응답을 공통 오류 형식으로 반환
        .exceptionHandling(exception -> exception
            .authenticationEntryPoint(authenticationEntryPoint)
            .accessDeniedHandler(accessDeniedHandler)
        )

        .authorizeHttpRequests(authorize -> authorize
            // 로그인 없이 OpenAPI 문서와 Swagger UI 조회 허용
            .requestMatchers(
                HttpMethod.GET,
                "/v3/api-docs",
                "/v3/api-docs/**",
                "/v3/api-docs.yaml",
                "/swagger-ui.html",
                "/swagger-ui/**"
            ).permitAll()

            // 로그인 없이 접근할 수 있는 회원가입 및 로그인 API
            .requestMatchers(
                HttpMethod.POST,
                "/api/members/signup",
                "/api/auth/login"
            ).permitAll()

            // Access Token 없이 접근하고, Service에서 Refresh Token을 검증
            .requestMatchers(
                HttpMethod.POST,
                "/api/auth/reissue"
            ).permitAll()

            // /me가 공개되지 않도록 인증 규칙을 먼저 적용
            .requestMatchers(
                HttpMethod.GET,
                "/api/members/me"
            ).authenticated()

            // 로그인 없이 접근할 수 있는 중복 확인 및 조회 API
            .requestMatchers(
                HttpMethod.GET,
                "/api/members/check-email",
                "/api/members/check-nickname",
                "/api/members/{memberId}",
                "/api/posts"
            ).permitAll()

            // 이미지 업로드와 공고 등록은 보호자 권한만 허용
            .requestMatchers(
                HttpMethod.POST,
                "/api/images",
                "/api/posts"
            ).hasAuthority("ROLE_PROTECTOR")

            // 공고 상세 조회는 일반 회원과 보호자만 허용
            .requestMatchers(
                HttpMethod.GET,
                "/api/posts/{postId}"
            ).hasAnyAuthority("ROLE_USER", "ROLE_PROTECTOR")

            // 신청서 작성은 일반 회원과 보호자만 허용
            .requestMatchers(
                HttpMethod.POST,
                "/api/applications"
            ).hasAnyAuthority("ROLE_USER", "ROLE_PROTECTOR")

            // 내 신청 목록과 신청 상세 조회는 일반 회원과 보호자만 허용
            .requestMatchers(
                HttpMethod.GET,
                "/api/applications",
                "/api/applications/me",
                "/api/applications/{applicationId}"
            ).hasAnyAuthority("ROLE_USER", "ROLE_PROTECTOR")

            // 신청 취소는 일반 회원과 보호자만 허용
            .requestMatchers(
                HttpMethod.PATCH,
                "/api/applications/{applicationId}/cancel"
            ).hasAnyAuthority("ROLE_USER", "ROLE_PROTECTOR")

            // 신청 심사 시작, 거절, 승인은 보호자만 허용
            .requestMatchers(
                HttpMethod.PATCH,
                "/api/applications/{applicationId}/review",
                "/api/applications/{applicationId}/reject",
                "/api/applications/{applicationId}/approve"
            ).hasAnyAuthority("ROLE_PROTECTOR")

            // 위 규칙에 해당하지 않는 요청은 인증 필요
            .anyRequest().authenticated()
        );

    return http.build();
  }
}
