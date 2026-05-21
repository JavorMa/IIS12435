package hr.algebra.issfinal.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String PRODUCT_API_PATTERN = "/api/v1/products/**";
    private static final String ROLE_FULL_ACCESS = "FULL_ACCESS";

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService, org.springframework.security.crypto.password.PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
        authenticationProvider.setPasswordEncoder(passwordEncoder);
        return authenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        try {
            return configuration.getAuthenticationManager();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to initialize AuthenticationManager", exception);
        }
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProvider authenticationProvider) {
        try {
            http
                    .csrf(csrf -> csrf.disable())
                    .cors(Customizer.withDefaults())
                    .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authenticationProvider(authenticationProvider)
                    .authorizeHttpRequests(authorize -> authorize
                            .requestMatchers("/", "/index.html", "/styles.css", "/app.js", "/favicon.ico").permitAll()
                            .requestMatchers("/api/auth/**").permitAll()
                            .requestMatchers("/api/v1/products/validate/**").permitAll()
                            .requestMatchers(HttpMethod.GET, PRODUCT_API_PATTERN).permitAll()
                            .requestMatchers(HttpMethod.POST, PRODUCT_API_PATTERN).hasRole(ROLE_FULL_ACCESS)
                            .requestMatchers(HttpMethod.PUT, PRODUCT_API_PATTERN).hasRole(ROLE_FULL_ACCESS)
                            .requestMatchers(HttpMethod.DELETE, PRODUCT_API_PATTERN).hasRole(ROLE_FULL_ACCESS)
                            .requestMatchers("/api/v1/products/import/**").hasRole(ROLE_FULL_ACCESS)
                            .requestMatchers("/api/custom/**").authenticated()
                            .requestMatchers("/api/weather/**").permitAll()
                            .requestMatchers("/api/soap/**").permitAll()
                            .requestMatchers("/graphql").authenticated()
                            .requestMatchers("/graphiql", "/graphiql/**").permitAll()
                            .anyRequest().permitAll()
                    )
                    .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

            return http.build();
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to build SecurityFilterChain", exception);
        }
    }
}