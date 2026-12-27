package com.shaanlab.chatpdf.Configuration;

import com.shaanlab.chatpdf.Security.JwtFilter;
import com.shaanlab.chatpdf.Service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {
	private final JwtService jwtService;
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception{

		http.csrf(csrf-> csrf.disable())
				.authorizeHttpRequests(auth-> auth
				.requestMatchers("/api/auth/login","/api/auth/register").permitAll()
				.anyRequest().authenticated())

				.exceptionHandling(exception->exception
						.authenticationEntryPoint((request,response,error)->
								response.setStatus(401)))
				.addFilterBefore(new JwtFilter(jwtService), UsernamePasswordAuthenticationFilter.class)
		;
		return http.build();
	}

	@Bean
	public PasswordEncoder passwordEncoder(){
		return new BCryptPasswordEncoder();
	}
}
