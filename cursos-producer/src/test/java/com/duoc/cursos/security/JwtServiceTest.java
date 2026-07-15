package com.duoc.cursos.security;

import com.duoc.cursos.security.jwt.JwtService;
import com.duoc.cursos.security.model.CustomUserDetails;
import com.duoc.cursos.entity.Rol;
import com.duoc.cursos.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    private JwtService jwtService;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", "V2lFTHVIT2VjYzVvVUpjQ2hjNjNLMmVzeHBJQ1p3U0M=");
        ReflectionTestUtils.setField(jwtService, "jwtExpirationMs", 3600000L);

        Usuario usuario = Usuario.builder()
                .username("estudiante")
                .password("x")
                .nombre("Pedro")
                .email("p@duoc.cl")
                .activo(true)
                .roles(Set.of(Rol.builder().nombre("ESTUDIANTE").build()))
                .build();
        userDetails = new CustomUserDetails(usuario);
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateToken(userDetails);
        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUsername(token)).isEqualTo("estudiante");
        assertThat(jwtService.isTokenValid(token, userDetails)).isTrue();
    }
}
