package com.shaanlab.chatpdf.Security;

import com.shaanlab.chatpdf.Service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;


@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	@Override
	protected void doFilterInternal(HttpServletRequest request,
	                                HttpServletResponse response,
	                                FilterChain filterChain) throws ServletException, IOException {
		String header = request.getHeader("Authorization");

		//Bearer  adsfhksd...

		if(header!=null && header.startsWith("Bearer ")){
			String jwtToken = header.substring(7);

			Long userId;

			try{
				userId = jwtService.getUserId(jwtToken);
			}catch (JwtException | IllegalArgumentException e){
				response.setStatus(401);
				return;
			}

			UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken = new UsernamePasswordAuthenticationToken(
					userId,null,List.of()
			);

			SecurityContextHolder.getContext().setAuthentication(usernamePasswordAuthenticationToken);
		}
		filterChain.doFilter(request,response);

	}


}








