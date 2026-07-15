package com.duoc.cursos.config;

import com.duoc.cursos.entity.Curso;
import com.duoc.cursos.entity.Rol;
import com.duoc.cursos.entity.Usuario;
import com.duoc.cursos.repository.CursoRepository;
import com.duoc.cursos.repository.RolRepository;
import com.duoc.cursos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            Rol estudiante = ensureRole(rolRepository, "ESTUDIANTE");
            Rol instructor = ensureRole(rolRepository, "INSTRUCTOR");
            Rol admin = ensureRole(rolRepository, "ADMIN");

            if (!usuarioRepository.existsByUsername("admin")) {
                usuarioRepository.save(Usuario.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .nombre("Administrador")
                        .email("admin@cursos.duoc.cl")
                        .activo(true)
                        .roles(Set.of(admin))
                        .build());
            }

            if (!usuarioRepository.existsByUsername("instructor")) {
                usuarioRepository.save(Usuario.builder()
                        .username("instructor")
                        .password(passwordEncoder.encode("inst123"))
                        .nombre("Ana Instructor")
                        .email("instructor@cursos.duoc.cl")
                        .activo(true)
                        .roles(Set.of(instructor))
                        .build());
            }

            if (!usuarioRepository.existsByUsername("estudiante")) {
                usuarioRepository.save(Usuario.builder()
                        .username("estudiante")
                        .password(passwordEncoder.encode("est123"))
                        .nombre("Pedro Estudiante")
                        .email("estudiante@cursos.duoc.cl")
                        .activo(true)
                        .roles(Set.of(estudiante))
                        .build());
            }

            if (cursoRepository.count() == 0) {
                cursoRepository.save(Curso.builder()
                        .nombre("Spring Boot Cloud Native")
                        .instructor("Ana Instructor")
                        .duracionHoras(40)
                        .costo(new BigDecimal("120000"))
                        .descripcion("Microservicios, seguridad y despliegue cloud")
                        .build());
                cursoRepository.save(Curso.builder()
                        .nombre("AWS para Desarrolladores")
                        .instructor("Carlos Cloud")
                        .duracionHoras(30)
                        .costo(new BigDecimal("95000"))
                        .descripcion("S3, EC2, CI/CD y contenedores")
                        .build());
                cursoRepository.save(Curso.builder()
                        .nombre("Mensajeria con RabbitMQ")
                        .instructor("Lucia Colas")
                        .duracionHoras(20)
                        .costo(new BigDecimal("65000"))
                        .descripcion("Colas, exchanges y consumidores")
                        .build());
            }
        };
    }

    private Rol ensureRole(RolRepository rolRepository, String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseGet(() -> rolRepository.save(Rol.builder().nombre(nombre).build()));
    }
}
