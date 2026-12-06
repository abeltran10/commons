package com.abeltran.config;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.abeltran.utils.Constants.HEADER_AUTHORIZACION_KEY;
import static com.abeltran.utils.Constants.TOKEN_BEARER_PREFIX;

public class JWTAuthorisationFilter extends BasicAuthenticationFilter {

    private String JWT_SECRET;

    public JWTAuthorisationFilter(AuthenticationManager authenticationManager, String JWT_SECRET) {
        super(authenticationManager);
        this.JWT_SECRET = JWT_SECRET;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                                    FilterChain chain) throws IOException, ServletException {

        String header = req.getHeader(HEADER_AUTHORIZACION_KEY);

        if (header == null || !header.startsWith(TOKEN_BEARER_PREFIX)) {
            chain.doFilter(req, res);
            return;
        }

        try {
            UsernamePasswordAuthenticationToken authentication = getAuthentication(req);
            SecurityContextHolder.getContext().setAuthentication(authentication);
            chain.doFilter(req, res);

        } catch (JWTVerificationException ex) {
            SecurityContextHolder.clearContext();
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        }
    }

    private UsernamePasswordAuthenticationToken getAuthentication(HttpServletRequest request) throws JWTVerificationException {
        ObjectMapper objectMapper = new ObjectMapper();

        String token = request.getHeader(HEADER_AUTHORIZACION_KEY);
        token = token.substring(token.indexOf(" ") + 1);

        if (!token.isEmpty()) {
            // Se procesa el token y se recupera el usuario.
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(this.JWT_SECRET))
                    .build(); //Reusable verifier instance
            String usuarioString = verifier.verify(token).getSubject();

            try {
                Map<String, Object> claims = objectMapper.readValue(
                        usuarioString, new TypeReference<>(){});

                Object usernameObj = claims.get("username");
                if (usernameObj == null) {
                    throw new JWTVerificationException("El token no contiene el claim 'username'");
                }

                List<GrantedAuthority> authorities = extractAuthorities(claims.get("roles"));
                String username = usernameObj.toString();

                UserDetails principal = User.withUsername(username)
                        .password("")
                        .authorities(authorities)
                        .build();

                return new UsernamePasswordAuthenticationToken(principal, null, authorities);
            } catch (JsonProcessingException e) {
                throw new JWTVerificationException("Payload del JWT no válido", e);
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private List<GrantedAuthority> extractAuthorities(Object rolesObj) {
        if (!(rolesObj instanceof List<?> rolesList)) {
            return Collections.emptyList();
        }
        return rolesList.stream()
                .map(Object::toString)
                .map(SimpleGrantedAuthority::new)
                .map(GrantedAuthority.class::cast)
                .toList();
    }
}
