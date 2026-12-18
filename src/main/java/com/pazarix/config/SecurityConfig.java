package com.pazarix.config;

import com.pazarix.security.RoleBasedSuccessHandler;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AnyRequestMatcher;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, RoleBasedSuccessHandler successHandler) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth

                .requestMatchers("/", "/products/fragment", "/product/**", "/store/**", "/tracking",
                        "/login", "/register", "/error", "/error/**",
                        "/api/public/**",
                        "/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico").permitAll()

                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/seller/**").hasRole("SELLER")
                .requestMatchers("/cart/**", "/checkout/**", "/orders/**", "/favorites/**", "/addresses/**",
                        "/api/cart/**", "/api/checkout/**", "/api/favorites/**", "/api/reviews/**",
                        "/api/orders/**", "/api/addresses/**", "/api/returns/**").hasRole("CUSTOMER")

                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("email")
                .passwordParameter("password")
                .successHandler(successHandler)
                .failureHandler((req, res, ex) -> {
                    String reason = ex instanceof org.springframework.security.authentication.DisabledException
                            ? "disabled" : "bad";
                    res.sendRedirect(req.getContextPath() + "/login?error=" + reason);
                })
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .deleteCookies("JSESSIONID"))
            .exceptionHandling(ex -> ex
                // AJAX (/api/**) isteklerinde login sayfasına yönlendirmek yerine 401 JSON döndür
                .defaultAuthenticationEntryPointFor((req, res, e) -> {
                    res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    res.setContentType("application/json;charset=UTF-8");
                    res.getWriter().write("{\"success\":false,\"message\":\"Bu işlem için giriş yapmalısınız.\",\"login\":true}");
                }, req -> req.getRequestURI().contains("/api/"))
                .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
                        AnyRequestMatcher.INSTANCE)
                .accessDeniedHandler((req, res, e) -> {
                    if (req.getRequestURI().contains("/api/")) {
                        res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        res.setContentType("application/json;charset=UTF-8");
                        res.getWriter().write("{\"success\":false,\"message\":\"Bu işlem için yetkiniz yok.\"}");
                    } else {
                        res.sendError(HttpServletResponse.SC_FORBIDDEN);
                    }
                }));
        // CSRF koruması AÇIK: formlarda gizli alan, AJAX isteklerinde X-CSRF-TOKEN başlığı gönderilir.
        return http.build();
    }
}
