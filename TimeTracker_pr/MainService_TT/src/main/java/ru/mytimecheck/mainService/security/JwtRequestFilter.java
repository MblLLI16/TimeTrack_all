package ru.mytimecheck.mainService.security

;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;
import ru.mytimecheck.mainService.models.entities.User;
import ru.mytimecheck.mainService.models.enums.UserType;
import ru.mytimecheck.mainService.services.UserService;
import ru.mytimecheck.mainService.utils.JwtUtil;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    private final UserService userService;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");
        UUID userId = null;
        String jwt = null;
        String tokenType = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
            try {
                Claims claims = JwtUtil.getClaims(jwt).getBody();
                tokenType = claims.get("tokenType").toString();
                if(tokenType.equals("access")){
                    userId = UUID.fromString(claims.get("sub").toString());
                }

            } catch (ExpiredJwtException e) {
                log.warn("Token timeout");
            } catch (Exception e) {
                log.warn("Wrong token");
            }
        }

        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            User user = userService.findByAuthId(userId);
            List<SimpleGrantedAuthority> authorities = mapAuthorities(user.getUserRoles());
            UserDetails userDetails = new CustomUserDetails(user, authorities);
            UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(
                    userDetails,
                    null,
                    authorities
            );
            SecurityContextHolder.getContext().setAuthentication(token);
        }
        filterChain.doFilter(request, response);
    }

    private List<SimpleGrantedAuthority> mapAuthorities(Set<UserType> userTypes){
        return userTypes.stream().map(o->new SimpleGrantedAuthority(o.toString())).toList();
    }
}
