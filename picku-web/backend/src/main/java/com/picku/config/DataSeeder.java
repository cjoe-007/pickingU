package com.picku.config;

import com.picku.domain.Perfil;
import com.picku.domain.Usuario;
import com.picku.repository.PerfilRepository;
import com.picku.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Siembra el usuario administrador en el primer arranque, con hash BCrypt válido.
 * Los perfiles y catálogos ya vienen de Flyway (V1__init.sql).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${picku.admin.username}")
    private String adminUsername;

    @Value("${picku.admin.password}")
    private String adminPassword;

    @Value("${picku.admin.nombre}")
    private String adminNombre;

    public DataSeeder(UsuarioRepository usuarioRepository,
                      PerfilRepository perfilRepository,
                      PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.existsByUsername(adminUsername)) {
            log.info("Usuario admin '{}' ya existe; no se siembra.", adminUsername);
            return;
        }
        Perfil admin = perfilRepository.findByCodigo("ADMIN")
                .orElseThrow(() -> new IllegalStateException(
                        "Perfil ADMIN no encontrado. ¿Corrió la migración Flyway V1?"));

        Usuario u = new Usuario();
        u.setUsername(adminUsername);
        u.setPasswordHash(passwordEncoder.encode(adminPassword));
        u.setNombreCompleto(adminNombre);
        u.getPerfiles().add(admin);
        usuarioRepository.save(u);

        log.warn("Usuario admin '{}' creado con contraseña por defecto. "
                + "CÁMBIALA tras el primer inicio de sesión.", adminUsername);
    }
}
