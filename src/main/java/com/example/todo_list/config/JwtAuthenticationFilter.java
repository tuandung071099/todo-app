package com.example.todo_list.config;

import com.example.todo_list.service.CustomUserDetailsService;
import com.example.todo_list.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, CustomUserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Nếu không có header Authorization hoặc không bắt đầu bằng "Bearer " thì cho đi tiếp (Spring Security sẽ tự chặn nếu API yêu cầu đăng nhập)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {

            // Cắt bỏ chuỗi "Bearer " (7 ký tự đầu) để lấy nguyên chuỗi JWT Token
            final String jwt = authHeader.substring(7);
            final String userName = jwtService.extractUserName(jwt);

            // Nếu lấy được userName và user chưa được xác thực trong phiên hiện tại
            if (userName != null && SecurityContextHolder.getContext()
                                                         .getAuthentication() == null) {
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userName);
                IO.println("1 " + userDetails.getUsername());
                IO.println("2 " + jwtService.isTokenValid(jwt, userDetails));

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    IO.println("2 " + authToken.getName());
                    // Lưu thông tin user đã xác thực vào hệ thống
                    SecurityContextHolder.getContext()
                                         .setAuthentication(authToken);
                }
            }
        } catch (UsernameNotFoundException e) {
            IO.println("LỖI JWT FILTER: " + e.getMessage());
            throw new RuntimeException(e);
        }

        filterChain.doFilter(request, response);
    }
}
