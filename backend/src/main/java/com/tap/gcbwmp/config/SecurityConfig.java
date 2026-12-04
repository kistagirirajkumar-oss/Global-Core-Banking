package com.tap.gcbwmp.config;
import com.tap.gcbwmp.security.JwtAuthenticationFilter;
import com.tap.gcbwmp.security.RestAuthenticationEntryPoint;
import com.tap.gcbwmp.security.RestAccessDeniedHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.*;
import java.util.List;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
 @Bean CorsConfigurationSource corsConfigurationSource(@Value("${app.cors.allowed-origin}") String origin){CorsConfiguration c=new CorsConfiguration();c.setAllowedOrigins(List.of(origin,"http://localhost:5173","http://127.0.0.1:5173").stream().distinct().toList());c.setAllowedMethods(List.of("GET","POST","PUT","DELETE","OPTIONS"));c.setAllowedHeaders(List.of("Authorization","Content-Type","Idempotency-Key","X-XSRF-TOKEN"));c.setAllowCredentials(true);UrlBasedCorsConfigurationSource s=new UrlBasedCorsConfigurationSource();s.registerCorsConfiguration("/**",c);return s;}
 @Bean SecurityFilterChain security(HttpSecurity http,JwtAuthenticationFilter jwt,RestAuthenticationEntryPoint entry,RestAccessDeniedHandler denied)throws Exception{CookieCsrfTokenRepository repo=CookieCsrfTokenRepository.withHttpOnlyFalse();CsrfTokenRequestAttributeHandler handler=new CsrfTokenRequestAttributeHandler();return http.csrf(c->c.csrfTokenRepository(repo).csrfTokenRequestHandler(handler)).cors(cors->{}).exceptionHandling(e->e.authenticationEntryPoint(entry).accessDeniedHandler(denied)).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)).authorizeHttpRequests(a->a.requestMatchers(HttpMethod.GET,"/api/v1/auth/me").authenticated().requestMatchers(HttpMethod.POST,"/api/v1/auth/logout").authenticated().requestMatchers("/api/v1/auth/**","/api/v1/csrf","/api/v1/health","/error").permitAll().requestMatchers(HttpMethod.OPTIONS,"/**").permitAll().requestMatchers(HttpMethod.POST,"/api/v1/accounts").hasRole("CUSTOMER").requestMatchers("/api/v1/customers/me").hasRole("CUSTOMER").requestMatchers("/api/v1/dashboard/banker","/api/v1/customers","/api/v1/customers/*","/api/v1/accounts/*/status").hasRole("BANKER").requestMatchers("/api/v1/dashboard/customer","/api/v1/transfers").hasRole("CUSTOMER").requestMatchers(HttpMethod.GET,"/api/v1/transfers/*").authenticated().anyRequest().authenticated()).addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();}
}
