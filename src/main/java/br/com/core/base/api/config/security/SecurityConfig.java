package br.com.core.base.api.config.security;

import br.com.core.base.api.common.multitenancy.TenantDirectory;
import br.com.core.base.api.common.multitenancy.TenantInterceptorFilter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.access.ExceptionTranslationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static br.com.core.base.api.common.constant.SecurityConstants.HANDLER_EXCEPTION_RESOLVER_BEAN;
import static br.com.core.base.api.common.constant.SecurityConstants.PUBLIC_AUTH_ENDPOINTS;
import static br.com.core.base.api.common.constant.SecurityConstants.PUBLIC_SWAGGER_ENDPOINTS;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http,
      CustomJwtAuthenticationConverter converter, TenantDirectory tenantDirectory,
      @Qualifier(HANDLER_EXCEPTION_RESOLVER_BEAN) HandlerExceptionResolver exceptionResolver)
      throws Exception {
    http.authorizeHttpRequests(
        authorize -> authorize.requestMatchers(PUBLIC_AUTH_ENDPOINTS).permitAll()
            .requestMatchers(PUBLIC_SWAGGER_ENDPOINTS).permitAll().anyRequest().authenticated())
        .csrf(AbstractHttpConfigurer::disable)
        .oauth2ResourceServer(
            oauth2 -> oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(converter)))
        .addFilterAfter(new TenantInterceptorFilter(tenantDirectory, exceptionResolver),
            ExceptionTranslationFilter.class)
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
    return http.build();
  }

  @Bean
  public AuthenticationManager authenticationManager(
      AuthenticationConfiguration authenticationConfiguration) throws Exception {
    return authenticationConfiguration.getAuthenticationManager();
  }
}
