package com.duoc.cursos.security;

import com.duoc.cursos.entity.Rol;
import com.duoc.cursos.entity.Usuario;
import com.duoc.cursos.repository.RolRepository;
import com.duoc.cursos.repository.UsuarioRepository;
import com.duoc.cursos.security.jwt.JwtService;
import com.duoc.cursos.security.model.LoginRequest;
import com.duoc.cursos.security.model.RegisterRequest;
import com.duoc.cursos.security.service.AuthService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void registerExitoso() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("nuevo");
        request.setPassword("pass");
        request.setNombre("Nuevo");
        request.setEmail("nuevo@duoc.cl");
        request.setRoles(Set.of("ESTUDIANTE"));

        when(usuarioRepository.existsByUsername("nuevo")).thenReturn(false);
        when(rolRepository.findByNombre("ESTUDIANTE")).thenReturn(Optional.of(Rol.builder().nombre("ESTUDIANTE").build()));
        when(passwordEncoder.encode("pass")).thenReturn("hashed");
        when(usuarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken(any())).thenReturn("token-xyz");

        String token = authService.register(request);
        assertThat(token).isEqualTo("token-xyz");
    }

    @Test
    void registerUsuarioDuplicado() {
        RegisterRequest request = new RegisterRequest();
        request.setUsername("admin");
        request.setPassword("x");
        request.setNombre("A");
        request.setEmail("a@a.cl");
        when(usuarioRepository.existsByUsername("admin")).thenReturn(true);
        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void loginExitoso() {
        LoginRequest request = new LoginRequest();
        request.setUsername("estudiante");
        request.setPassword("est123");

        Usuario usuario = Usuario.builder()
                .username("estudiante")
                .password("hashed")
                .nombre("Pedro")
                .email("p@duoc.cl")
                .activo(true)
                .roles(Set.of(Rol.builder().nombre("ESTUDIANTE").build()))
                .build();

        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(usuarioRepository.findByUsername("estudiante")).thenReturn(Optional.of(usuario));
        when(jwtService.generateToken(any())).thenReturn("jwt-token");

        assertThat(authService.login(request)).isEqualTo("jwt-token");
    }

    @Test
    void loginFalla() {
        LoginRequest request = new LoginRequest();
        request.setUsername("estudiante");
        request.setPassword("mala");
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));
        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }
}
