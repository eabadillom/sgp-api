package com.ferbo.sgp.api.filter;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.GenericFilterBean;
import org.springframework.stereotype.Component;

import com.ferbo.sgp.api.auth.JwtUtil;
import com.ferbo.sgp.api.model.ControlMovil;
import com.ferbo.sgp.api.repository.ControlMovilRepo;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

/**
 *
 * @author alberto
 */
@Component
public class JwtAuthenticationFilter extends GenericFilterBean {
    private static Logger log = LogManager.getLogger(JwtAuthenticationFilter.class);
    
    private final JwtUtil jwtUtil;

    @Autowired
    ControlMovilRepo controlMovilRepo;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        String ip = httpRequest.getRemoteAddr();
        String uri = httpRequest.getRequestURI();
        
        if (SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(request, response);
            return;
        }
        
        String authHeader = httpRequest.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("Petición sin token Bearer. uri={}", httpRequest.getRequestURI());
            chain.doFilter(request, response);
            return;
        }

        String jwt = authHeader.substring(7);
        
        boolean jwtValido;
        try {
            jwtValido = jwtUtil.isValid(jwt);
        } catch (Exception e) {
            log.warn("Token mal formado o con error de validación. ip={}, uri={}, causa={}", ip, uri, e.getClass().getSimpleName());
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        
        if (!jwtValido) {
            log.warn("Token inválido o expirado. ip={}, uri={}", ip, uri);
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Optional<ControlMovil> controlMovil = controlMovilRepo.findByToken(jwt);

        if (!controlMovil.isPresent() || !Boolean.TRUE.equals(controlMovil.get().getValido())) {
            log.warn("Token no registrado o revocado. ip={}, uri={}", ip, uri);
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        String username;
        try {
            username = jwtUtil.extractUsername(jwt);
        } catch (Exception e) {
            log.warn("No se pudo extraer el usuario del token. ip={}, uri={}, causa={}", ip, uri, e.getClass().getSimpleName());
            httpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        List<GrantedAuthority> authorities = Arrays.asList(new SimpleGrantedAuthority("ROLE_USER"));

        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(username, null, authorities);

        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(httpRequest));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        log.debug("Usuario autenticado: {}.", username);
        
        chain.doFilter(request, response);
    }
}
