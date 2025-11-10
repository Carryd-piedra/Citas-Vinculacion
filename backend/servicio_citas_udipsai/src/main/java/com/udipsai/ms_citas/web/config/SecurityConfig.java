package com.udipsai.ms_citas.web.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static org.springframework.http.HttpMethod.DELETE;
import static org.springframework.http.HttpMethod.GET;
import static org.springframework.http.HttpMethod.PATCH;
import static org.springframework.http.HttpMethod.POST;
import static org.springframework.http.HttpMethod.PUT;
import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

import com.udipsai.ms_citas.web.config.JwtFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final LogFilter logFilter;

    @Autowired
    public SecurityConfig(JwtFilter jwtFilter, LogFilter logFilter) {
        this.jwtFilter = jwtFilter;
        this.logFilter = logFilter;
    }

    private static final String[] WHITE_LIST_URL = {
            "/api/pacientes/**",
            "/api/citas/**",
            "/actuator/**",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

    // private static final String[] POST_LIST_URL = {
    // "/api/secretarias",
    // "/api/coordinadores",
    // "/api/profesionales",
    // "/api/pasantes",
    // "/api/areas",
    // "/api/roles"
    // };

    // private static final String[] GET_LIST_URL = {
    // "/api/usuarios/**",
    // "/api/secretarias/**",
    // "/api/coordinadores/**",
    // "/api/profesionales/**",
    // "/api/pasantes/**",
    // "/api/areas/**",
    // "/api/roles/**"
    // };

    // private static final String[] PATCH_LIST_URL = {
    // "/api/usuarios/habilitar/**",
    // "/api/usuarios/deshabilitar/**",
    // "/api/usuarios/bloquear/**",
    // "/api/secretarias/habilitar/**",
    // "/api/secretarias/deshabilitar/**",
    // "/api/secretarias/bloquear/**",
    // "/api/coordinadores/habilitar/**",
    // "/api/coordinadores/deshabilitar/**",
    // "/api/coordinadores/bloquear/**",
    // "/api/profesionales/habilitar/**",
    // "/api/profesionales/deshabilitar/**",
    // "/api/profesionales/bloquear/**",
    // "/api/pasantes/habilitar/**",
    // "/api/pasantes/deshabilitar/**",
    // "/api/pasantes/bloquear/**",
    // "/api/areas/habilitar/**",
    // "/api/areas/deshabilitar/**",
    // "/api/areas/bloquear/**",
    // "/api/roles/habilitar/**",
    // "/api/roles/deshabilitar/**",
    // "/api/roles/bloquear/**"
    // };

    // private static final String[] DELETE_LIST_URL = {
    // "/api/usuarios/**",
    // "/api/secretarias/**",
    // "/api/coordinadores/**",
    // "/api/areas/**",
    // "/api/roles/**"
    // };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(AbstractHttpConfigurer::disable)
                .addFilterBefore(logFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS).and()
                .cors().and()
                .authorizeHttpRequests(
                        req -> req
                                // .requestMatchers(WHITE_LIST_URL).permitAll()
                                .requestMatchers(GET, "/actuator/**").hasAnyRole("ADMIN")
                                .requestMatchers(GET, "/swagger-ui/**").hasAnyRole("ADMIN")
                                .requestMatchers(GET, "/api/citas")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL", "PASANTE")
                                .requestMatchers(GET, "/api/citas/areas/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL", "PASANTE")
                                .requestMatchers(GET, "/api/citas/filtro/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL", "PASANTE")
                                .requestMatchers(GET, "/api/citas/filtros/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL", "PASANTE")
                                .requestMatchers(GET, "/api/citas/profesional/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL")
                                .requestMatchers(GET, "/api/citas/area/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL")
                                .requestMatchers(GET, "/api/citas/pendientes")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(GET, "/api/citas/finalizadas")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(GET, "/api/citas/canceladas")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(GET, "/api/citas/horas-libres/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(GET, "/api/pacientes")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(GET, "/api/pacientes/filtro")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(GET, "/api/citas/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(POST, "/api/citas")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(PUT, "/api/citas/reagendar/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(PATCH, "/api/citas/falta-justificada/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(PATCH, "/api/citas/falta-injustificada/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR")
                                .requestMatchers(PATCH, "/api/citas/finalizar/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL")
                                .requestMatchers(PATCH, "/api/citas/cancelar/**")
                                .hasAnyRole("ADMIN", "SECRETARIA", "COORDINADOR", "PROFESIONAL")
                                .requestMatchers("/error").permitAll()
                                .anyRequest().authenticated())
                .sessionManagement(session -> session.sessionCreationPolicy(STATELESS));

        return http.build();
    }
}
