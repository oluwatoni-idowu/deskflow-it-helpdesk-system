package com.deskflow.it;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
    @Bean UserDetailsService userDetailsService(UserRepository users){
        return username -> users.findByEmailIgnoreCase(username)
            .map(u -> User.withUsername(u.getEmail()).password(u.getPassword())
                .roles(u.getRole().name()).build())
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }
    @Bean SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/login","/css/**","/error").permitAll()
            .requestMatchers("/admin/**").hasRole("ADMIN")
            .requestMatchers("/technician/**").hasAnyRole("TECHNICIAN","ADMIN")
            .requestMatchers("/employee/**","/tickets/**").hasAnyRole("EMPLOYEE","TECHNICIAN","ADMIN")
            .requestMatchers("/assets/**","/").authenticated()
            .anyRequest().authenticated())
          .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/",true).permitAll())
          .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll());
        return http.build();
    }
}
