package org.wei.messagedistributionservice.conf;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.beans.factory.annotation.Value;

/**
 * @author deanwanghewei@gmail.com
 * @description
 * @date 2025年07月25日 16:39
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${app.security.admin_username}")
    private String username;
    
    @Value("${app.security.admin_password}")
    private String password;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests((requests) -> requests
                        // 允许公开访问的路径
                        .requestMatchers("/", "/public", "/login", "/css/**", "/js/**", "/images/**").permitAll()
                        .requestMatchers("/api/messages/forward/**").permitAll()
                        .requestMatchers("/users/**", "/groups/**", "/channels/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin((form) -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/home", true)
                        .permitAll()
                )
                .logout((logout) -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .csrf(csrf -> csrf.disable()); // 禁用CSRF保护，方便API测试

        return http.build();
    }

    // 最简单方案：内存用户（仅用于演示或测试！生产需用数据库）
    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails user = User.withDefaultPasswordEncoder()
                .username(username)
                .password(password) // 强烈建议在生产中加密且不硬编码！
                .roles("USER")
                .build();
        return new InMemoryUserDetailsManager(user);
    }
}