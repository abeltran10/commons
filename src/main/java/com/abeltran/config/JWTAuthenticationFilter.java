package com.abeltran.config;

import com.abeltran.dto.LoginCredentialsRequest;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.abeltran.utils.Constants.*;

public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authManager;
    private String JWT_SECRET;

    public JWTAuthenticationFilter(AuthenticationManager authenticationManager, String JWT_SECRET) {
        this.authManager = authenticationManager;
        this.JWT_SECRET = JWT_SECRET;
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
                                              HttpServletResponse response,
                                              AuthenticationException failed) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
                                                HttpServletResponse response) throws AuthenticationException {
        ObjectMapper objectMapper = new ObjectMapper();

        try {
            LoginCredentialsRequest credenciales = objectMapper.readValue(
                    request.getInputStream(), LoginCredentialsRequest.class);

            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            credenciales.getUsername(),
                            credenciales.getPassword());

            return authManager.authenticate(authToken);
        } catch (IOException e) {
            throw new RuntimeException("Error al leer las credenciales de inicio de sesión", e);
        }
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain chain,
                                            Authentication auth) throws JWTCreationException, IOException {
        ObjectMapper objectMapper = new ObjectMapper();

        Map<String, String> claimsPayload = buildSubjectPayload(auth);
        String subjectJson = objectMapper.writeValueAsString(claimsPayload);

        long now = System.currentTimeMillis();
        String token = JWT.create()
                .withSubject(subjectJson)
                .withExpiresAt(new Date(now + + TOKEN_EXPIRATION_TIME))
                .sign(Algorithm.HMAC256(this.JWT_SECRET));

        response.addHeader(HEADER_AUTHORIZACION_KEY, TOKEN_BEARER_PREFIX + " " + token);

        response.getWriter().write(subjectJson);
        response.getWriter().flush();
    }

    private Map<String, String> buildSubjectPayload(Authentication auth) {
        Map<String, String> payload = new LinkedHashMap<>();
        Object principal = auth.getPrincipal();

        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        if (principal instanceof UserDetails userDetails) {
            payload.put("username", userDetails.getUsername());
        } else {
            payload.put("username", auth.getName());
        }

        if (!roles.isEmpty()) {
            payload.put("rol", roles.get(0));
        }

        return payload;
    }
}
