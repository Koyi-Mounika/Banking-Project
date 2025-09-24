package Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/**") // Apply to all routes
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/users/register", "/api/users/login").permitAll()  // Public registration & login
                        .requestMatchers("/api/accounts/create").hasRole("ADMIN")  // Use hasAuthority instead of hasRole if you don't have 'ROLE_' prefix
                        .requestMatchers("/api/transactions/deposit","/api/transactions/withdraw","/api/transactions/transfer","/api/transactions/mini-statement","/api/transactions/search").hasAnyRole("ADMIN","CUSTOMER")
                        .anyRequest().authenticated()  // Ensure other endpoints are secured
                )
                .httpBasic(Customizer.withDefaults())  // Basic Authentication (consider JWT for production)
                .csrf(csrf -> csrf.disable());  // Disable CSRF for APIs (optional)

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // ✅ Needed for encoding passwords
    }
}
