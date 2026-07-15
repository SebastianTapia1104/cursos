package com.duoc.cursos.security.service;

import com.duoc.cursos.entity.Rol;
import com.duoc.cursos.entity.Usuario;
import com.duoc.cursos.repository.RolRepository;
import com.duoc.cursos.repository.UsuarioRepository;
import com.duoc.cursos.security.jwt.JwtService;
import com.duoc.cursos.security.model.CustomUserDetails;
import com.duoc.cursos.security.model.LoginRequest;
import com.duoc.cursos.security.model.RegisterRequest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public String register(RegisterRequest request) {
        String username = request.getUsername().trim().toLowerCase();
        if (usuarioRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("El usuario ya existe");
        }

        Usuario usuario = Usuario.builder()
                .username(username)
                .password(passwordEncoder.encode(request.getPassword()))
                .nombre(request.getNombre().trim())
                .email(request.getEmail().trim().toLowerCase())
                .activo(true)
                .roles(resolveRoles(request.getRoles()))
                .build();

        usuarioRepository.save(usuario);
        return jwtService.generateToken(new CustomUserDetails(usuario));
    }

    public String login(LoginRequest request) {
        String username = request.getUsername().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(username, request.getPassword())
            );
        } catch (Exception ex) {
            throw new BadCredentialsException("Credenciales invalidas");
        }

        Usuario usuario = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));
        return jwtService.generateToken(new CustomUserDetails(usuario));
    }

    private Set<Rol> resolveRoles(Set<String> roleNames) {
        Set<String> requested = (roleNames == null || roleNames.isEmpty())
                ? Set.of("ESTUDIANTE")
                : roleNames;

        Set<Rol> roles = new HashSet<>();
        for (String roleName : requested) {
            String normalized = roleName.trim().toUpperCase();
            if (normalized.startsWith("ROLE_")) {
                normalized = normalized.substring(5);
            }
            Rol rol = rolRepository.findByNombre(normalized)
                    .orElseThrow(() -> new IllegalArgumentException("Rol no valido: " + roleName));
            roles.add(rol);
        }
        return roles;
    }
}
