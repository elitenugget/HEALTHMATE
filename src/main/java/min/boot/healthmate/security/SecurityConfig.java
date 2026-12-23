package min.boot.healthmate.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

// Spring Security의 인증·인가, 로그인·로그아웃 및 비밀번호 해시 설정을 구성합니다.
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 회원가입 비밀번호를 안전하게 해시하기 위한 PasswordEncoder를 등록합니다.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    // API 인증 요구사항 및 로그인·로그아웃, CSRF 보호에 적용되는 보안 필터를 구성합니다.
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 회원가입, 로그인, CSRF 토큰 조회는 허용하고 나머지 API는 인증을 요구합니다.
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/members/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/members", "/api/members/login").permitAll()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .requestCache(cache -> cache.disable())
                // 인증되지 않은 요청은 401, 권한이 없는 요청은 403으로 응답합니다.
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint((request, response, exception) -> response.setStatus(401))
                        .accessDeniedHandler((request, response, exception) -> response.setStatus(403)))
                // 로그인 폼의 필드명과 성공 및 실패 응답을 설정합니다.
                .formLogin(login -> login
                        .loginProcessingUrl("/api/members/login")
                        .usernameParameter("login_id")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> response.setStatus(200))
                        .failureHandler((request, response, exception) -> response.setStatus(401)))
                // 로그아웃 시 세션을 무효화하고 세션 쿠키를 삭제합니다.
                .logout(logout -> logout
                        .logoutUrl("/api/members/logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) -> response.setStatus(200)));
        return http.build();
    }
}
