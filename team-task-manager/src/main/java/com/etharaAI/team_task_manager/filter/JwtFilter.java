package com.etharaAI.team_task_manager.filter;

import com.etharaAI.team_task_manager.entity.Users;
import com.etharaAI.team_task_manager.repository.UsersRepository;
import com.etharaAI.team_task_manager.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.io.IOException;

@Service
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final UsersRepository usersRepository;
    private final JwtUtils jwtUtils;
    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getServletPath();

        if (path.startsWith("/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }


        try {

            // IMPORTANT
            String mypath = request.getServletPath();

            // SKIP AUTH ROUTES
            if (mypath.startsWith("/auth/")) {
                filterChain.doFilter(request, response);
                return;
            }

            String requestHeader =
                    request.getHeader("Authorization");

            if (
                    requestHeader == null ||
                            !requestHeader.startsWith("Bearer ")
            ) {
                filterChain.doFilter(request, response);
                return;
            }

            String token =
                    requestHeader.substring(7);

            Long userId =
                    jwtUtils.getIdFromToken(token);

            if (
                    userId != null &&
                            SecurityContextHolder
                                    .getContext()
                                    .getAuthentication() == null
            ) {

                Users user =
                        usersRepository
                                .findById(userId)
                                .orElse(null);

                if (user == null) {

                    throw new UsernameNotFoundException(
                            "User with id " +
                                    userId +
                                    " not found"
                    );
                }

                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                user,
                                null,
                                user.getAuthorities()
                        );

                authToken.setDetails(
                        new WebAuthenticationDetailsSource()
                                .buildDetails(request)
                );

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(authToken);
            }

            filterChain.doFilter(request, response);

        } catch (Exception e) {

            handlerExceptionResolver.resolveException(
                    request,
                    response,
                    null,
                    e
            );
        }
    }
}
