package com.example.todolist.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig{

  @Bean
  public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    http
      .csrf((csrf) -> csrf.disable())

      // 어떤 URL은 로그인 없이 접근 가능
      // 어떤 URL은 로그인 필요
      .authorizeHttpRequests(auth -> auth
        .requestMatchers(
          "/", 
                      "/login", 
                      "/signup", 
                      "/error",
                      "/users/new", 
                      "/css/**", 
                      "/js/**", 
                      "/images/**"
                    ).permitAll()
        .anyRequest().authenticated()
      )
      // 일반 로그인 설정
      .formLogin(form -> form
        .loginPage("/login")
        .loginProcessingUrl("/login")
        .usernameParameter("email")
        .passwordParameter("password")
        .defaultSuccessUrl("/todos", true)
        .failureUrl("/login?error=true")
        .permitAll()
      )
      // 구글/네이버/카카오 로그인 설정
      // .oauth2Login(oauth -> oauth
      //   .loginPage("/login")
      //   .defaultSuccessUrl("/todos", true)
      //   .userInfoEndpoint(userInfo -> userInfo
      //     .userService(customOAuth2UserService)
      //   )
      // )
      //로그아웃 설정
      .logout(logout -> logout
        .logoutUrl("/logout")
        .logoutSuccessUrl("/login?logout=true")
        .invalidateHttpSession(true)
        .deleteCookies("JSESSIONID")
      );

    return http.build();

    }
    @Bean
    public PasswordEncoder passwordEncoder() {
      return new BCryptPasswordEncoder();
    }
}
