package chnu.edu.websecurity26.config;

import chnu.edu.websecurity26.security.JwtAuthenticationFilter;
import chnu.edu.websecurity26.security.RestAccessDeniedHandler;
import chnu.edu.websecurity26.security.RestAuthenticationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final RestAuthenticationEntryPoint authenticationEntryPoint;
    private final RestAccessDeniedHandler accessDeniedHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(req -> req
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers("/", "/index.html", "/auth/**", "/h2-console/**").permitAll()

                        // role-based routes
                        .requestMatchers("/api/v1/items/hello/user").hasRole("USER")
                        .requestMatchers("/api/v1/items/hello/admin").hasRole("ADMIN")
                        .requestMatchers("/api/v1/items/hello/superadmin").hasRole("SUPERADMIN")

                        // authority-based routes
                        .requestMatchers(HttpMethod.GET, "/api/v1/items/**").hasAuthority("item:read")
                        .requestMatchers(HttpMethod.POST, "/api/v1/items/**").hasAuthority("item:write")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/items/**").hasAuthority("item:write")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/items/**").hasAuthority("item:delete")

                        .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }
}
