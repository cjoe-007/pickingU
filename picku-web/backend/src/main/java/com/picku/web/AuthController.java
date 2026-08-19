package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.security.JwtService;
import com.picku.service.UsuarioService;
import com.picku.web.dto.CambiarPasswordRequest;
import com.picku.web.dto.LoginRequest;
import com.picku.web.dto.LoginResponse;
import com.picku.web.dto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UsuarioRepository usuarioRepository,
                          UsuarioService usuarioService,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));
        Usuario u = usuarioRepository.findByUsername(request.username()).orElseThrow();
        String token = jwtService.generateToken(u.getUsername());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), usuarioService.toResponse(u));
    }

    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        Usuario u = usuarioRepository.findByUsername(authentication.getName()).orElseThrow();
        return usuarioService.toResponse(u);
    }

    /** Cambio de la propia contraseña (usuario logueado). */
    @PostMapping("/cambiar-password")
    @Transactional
    public void cambiarPassword(@Valid @RequestBody CambiarPasswordRequest req, Authentication authentication) {
        Usuario u = usuarioRepository.findByUsername(authentication.getName()).orElseThrow();
        if (!passwordEncoder.matches(req.actual(), u.getPasswordHash())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }
        u.setPasswordHash(passwordEncoder.encode(req.nueva()));
        usuarioRepository.save(u);
    }
}
