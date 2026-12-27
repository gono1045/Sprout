package com.example.sprout.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;

import jakarta.servlet.http.HttpServletResponse;

import com.example.sprout.security.SproutUserDetailsService;

@Configuration
public class SecurityConfig {

  private final SproutUserDetailsService userDetailsService;

  public SecurityConfig(SproutUserDetailsService userDetailsService) {
    this.userDetailsService = userDetailsService;
  }

  /**
   * 静的リソースをSpring Securityのフィルターチェーンから除外する。
   * フィルターチェーンを通すとデフォルトでCache-Control: no-storeが付与され、
   * ブラウザキャッシュが一切効かずパフォーマンスが悪化するため。
   */
  @Bean
  public WebSecurityCustomizer webSecurityCustomizer() {
    return (WebSecurity web) -> web.ignoring()
        .requestMatchers("/css/**", "/js/**", "/img/**", "/webjars/**");
  }

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

    http
        .csrf(csrf -> csrf.disable())

        .authorizeHttpRequests(auth -> auth

            .requestMatchers(
                "/login",
                "/register",
                "/password-reset/**",
                "/error")
            .permitAll()

            .anyRequest().authenticated())

        .formLogin(form -> form
            .loginPage("/login")
            .loginProcessingUrl("/login")
            .defaultSuccessUrl("/", true)
            .failureHandler((request, response, exception) -> {
              request.getSession().setAttribute("loginError",
                  "ログインIDまたはパスワードが正しくありません");
              response.sendRedirect("/login");
            })
            .permitAll())

        // ログイン切れの通信には、ログイン画面への転送ではなく401を返す
        // （転送すると画面側が成功と判断してしまう）
        .exceptionHandling(handling -> handling
            .authenticationEntryPoint(authenticationEntryPoint()))

        .logout(logout -> logout
            .logoutUrl("/logout")
            .logoutSuccessUrl("/login"));

    return http.build();
  }

  /**
   * 未ログイン時の応答。画面の移動（Acceptにtext/htmlを含む）はログイン画面へ転送し、
   * それ以外の通信は401を返す。
   */
  private AuthenticationEntryPoint authenticationEntryPoint() {
    AuthenticationEntryPoint loginPage = new LoginUrlAuthenticationEntryPoint("/login");
    return (request, response, exception) -> {
      String accept = request.getHeader("Accept");
      if (accept != null && accept.contains("text/html")) {
        loginPage.commence(request, response, exception);
      } else {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
      }
    };
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AuthenticationManager authenticationManager(
      AuthenticationConfiguration configuration) throws Exception {
    return configuration.getAuthenticationManager();
  }

}