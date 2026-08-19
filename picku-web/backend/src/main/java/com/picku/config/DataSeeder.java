package com.picku.config;

import com.picku.domain.Empresa;
import com.picku.domain.Perfil;
import com.picku.domain.Usuario;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.PerfilRepository;
import com.picku.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Siembra el usuario administrador de la Empresa 1 en el primer arranque.
 * La empresa, perfiles y estados los crea Flyway (V1__init_v2.sql).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${picku.admin.username}")
    private String adminUsername;

    @Value("${picku.admin.password}")
    private String adminPassword;

    @Value("${picku.admin.nombre}")
    private String adminNombre;

    public DataSeeder(EmpresaRepository empresaRepository,
                      UsuarioRepository usuarioRepository,
                      PerfilRepository perfilRepository,
                      PasswordEncoder passwordEncoder) {
        this.empresaRepository = empresaRepository;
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
        Empresa empresa = empresaRepository.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Falta la Empresa 1 (revisar Flyway V1)."));
        Perfil admin = perfilRepository.findByCodigo("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Falta el perfil ADMIN (revisar Flyway V1)."));

        Usuario u = new Usuario();
        u.setEmpresa(empresa);
        u.setUsername(adminUsername);
        u.setPasswordHash(passwordEncoder.encode(adminPassword));
        u.setNombreCompleto(adminNombre);
        u.getPerfiles().add(admin);
        usuarioRepository.save(u);

        log.warn("Usuario admin '{}' creado en '{}' con contraseña por defecto. CÁMBIALA tras el primer login.",
                adminUsername, empresa.getNombre());
    }
}
