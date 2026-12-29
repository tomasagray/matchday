package net.tomasbot.matchday.config;

import com.mysql.cj.jdbc.MysqlDataSource;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.rememberme.*;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@Profile({"production", "dev-persistent"})
public class SecurityConfig {

  public static final String ADMIN = "admin";
  public static final int MIN_PASS_LEN = 14;
  public static final String QUERY_PARAM_NAME = "remember";
  public static final int REMEMBER_ME_FOR = 30 * 24 * 60 * 60; // 30 days

  @Value("${DB_URL}")
  private String dbUrl;

  @Value("${DB_USER}")
  private String dbUser;

  @Value("${DB_PASSWORD}")
  private String dbPassword;

  @Value("${ALLOWED_ORIGINS}")
  private List<String> origins;

  @Value("${REMEMBER_ME_KEY}")
  private String rememberMeKey;

  @Bean
  UrlBasedCorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();

    config.setAllowedOrigins(origins);

    config.setAllowCredentials(true);
    config.setMaxAge(3_600L);
    config.setAllowedMethods(List.of("*"));
    config.setAllowedHeaders(List.of("*"));

    config.setExposedHeaders(
        List.of("Location", "ETag", "Link", "WWW-Authenticate", "Retry-After"));

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);

    return source;
  }

  @Bean
  @SuppressWarnings("removal")
  JdbcTokenRepositoryImpl tokenRepository(DataSource dataSource) {
    JdbcTokenRepositoryImpl repository = new JdbcTokenRepositoryImpl();

    // TODO: update to non-deprecated implementation, when available
    repository.setDataSource(dataSource);

    return repository;
  }

  @Bean
  PersistentTokenBasedRememberMeServices rememberMeServices(
      UserDetailsService userDetailsService, JdbcTokenRepositoryImpl tokenRepository) {
    // configure remember me service
    PersistentTokenBasedRememberMeServices remember =
        new PersistentTokenBasedRememberMeServices(
            rememberMeKey, userDetailsService, tokenRepository);

    // set URL query param & cookie names
    remember.setParameter(QUERY_PARAM_NAME);
    remember.setCookieName(QUERY_PARAM_NAME);

    // how long to remember user
    remember.setTokenValiditySeconds(REMEMBER_ME_FOR);

    return remember;
  }

  @Bean
  DataSource dataSource() {
    return DataSourceBuilder.create()
        .type(MysqlDataSource.class)
        .url(dbUrl)
        .username(dbUser)
        .password(dbPassword)
        .build();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(16);
  }

  @Bean
  public AuthenticationManager authenticationManager(
      UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
    DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
    provider.setPasswordEncoder(passwordEncoder);

    return new ProviderManager(provider);
  }

  @Bean
  UserDetailsManager users(DataSource dataSource) {
    return new JdbcUserDetailsManager(dataSource);
  }

  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http,
      UrlBasedCorsConfigurationSource corsConfigurationSource,
      PersistentTokenBasedRememberMeServices rememberMeServices) {

    http.cors(cors -> cors.configurationSource(corsConfigurationSource))
        .csrf(csrf -> csrf.csrfTokenRepository(new CookieCsrfTokenRepository()))
        .httpBasic(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(authorize ->
            authorize
                .requestMatchers("/admin/**")
                .hasRole(Roles.ADMIN.name())
                .requestMatchers("/csrf-token", "/info", "/error")
                .permitAll()
                .anyRequest()
                .authenticated())
        .rememberMe(remember -> remember.rememberMeServices(rememberMeServices))
        .formLogin(form ->
            form.loginProcessingUrl("/login")
                .successHandler((request, response, authentication) ->
                    response.setStatus(HttpServletResponse.SC_NO_CONTENT))
                .failureHandler((request, response, exception) ->
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED))
                .permitAll())
        .exceptionHandling(exceptions ->
            exceptions.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)));

    return http.build();
  }

  public enum Roles {
    ADMIN,
    USER,
  }
}
