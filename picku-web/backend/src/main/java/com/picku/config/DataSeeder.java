package com.picku.config;

import com.picku.domain.Empresa;
import com.picku.domain.Perfil;
import com.picku.domain.Sede;
import com.picku.domain.Usuario;
import com.picku.repository.EmpresaRepository;
import com.picku.repository.PerfilRepository;
import com.picku.repository.SedeRepository;
import com.picku.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Siembra en el primer arranque:
 *  - el SUPER_ADMIN (sin empresa), que crea las empresas;
 *  - una empresa demo con su sede y su usuario ADMIN, para poder operar de una.
 * Los perfiles los crea Flyway (V1__init_v3.sql).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final EmpresaRepository empresaRepository;
    private final SedeRepository sedeRepository;
    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${picku.superadmin.username}")
    private String superUsername;
    @Value("${picku.superadmin.password}")
    private String superPassword;
    @Value("${picku.superadmin.nombre}")
    private String superNombre;

    @Value("${picku.admin.username}")
    private String adminUsername;
    @Value("${picku.admin.password}")
    private String adminPassword;
    @Value("${picku.admin.nombre}")
    private String adminNombre;
    @Value("${picku.demo.empresa}")
    private String demoEmpresa;
    @Value("${picku.demo.sede}")
    private String demoSede;

    public DataSeeder(EmpresaRepository empresaRepository,
                      SedeRepository sedeRepository,
                      UsuarioRepository usuarioRepository,
                      PerfilRepository perfilRepository,
                      PasswordEncoder passwordEncoder) {
        this.empresaRepository = empresaRepository;
        this.sedeRepository = sedeRepository;
        this.usuarioRepository = usuarioRepository;
        this.perfilRepository = perfilRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        sembrarSuperAdmin();
        sembrarEmpresaDemo();
    }

    private void sembrarSuperAdmin() {
        if (usuarioRepository.existsByUsername(superUsername)) {
            return;
        }
        Perfil superAdmin = perfilRepository.findByCodigo("SUPER_ADMIN")
                .orElseThrow(() -> new IllegalStateException("Falta el perfil SUPER_ADMIN (revisar Flyway)."));
        Usuario u = new Usuario();
        u.setEmpresa(null);                 // SUPER_ADMIN no pertenece a empresa
        u.setUsername(superUsername);
        u.setNombreCompleto(superNombre);
        u.setPasswordHash(passwordEncoder.encode(superPassword));
        u.getPerfiles().add(superAdmin);
        usuarioRepository.save(u);
        log.warn("SUPER_ADMIN '{}' creado con contraseña por defecto. CÁMBIALA tras el primer login.", superUsername);
    }

    private void sembrarEmpresaDemo() {
        if (usuarioRepository.existsByUsername(adminUsername)) {
            return;
        }
        Perfil admin = perfilRepository.findByCodigo("ADMIN")
                .orElseThrow(() -> new IllegalStateException("Falta el perfil ADMIN (revisar Flyway)."));

        Empresa empresa = new Empresa();
        empresa.setNombre(demoEmpresa);
        empresaRepository.save(empresa);

        Sede sede = new Sede();
        sede.setEmpresa(empresa);
        sede.setNombre(demoSede);
        sedeRepository.save(sede);

        Usuario u = new Usuario();
        u.setEmpresa(empresa);
        u.setUsername(adminUsername);
        u.setNombreCompleto(adminNombre);
        u.setPasswordHash(passwordEncoder.encode(adminPassword));
        u.getPerfiles().add(admin);
        usuarioRepository.save(u);

        log.warn("Empresa demo '{}' (sede '{}') y admin '{}' creados con contraseña por defecto. CÁMBIALA.",
                demoEmpresa, demoSede, adminUsername);
    }
}
