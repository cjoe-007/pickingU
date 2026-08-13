package com.picku.web;

import com.picku.domain.Perfil;
import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.security.JwtService;
import com.picku.web.dto.LoginRequest;
import com.picku.web.dto.LoginResponse;
import com.picku.web.dto.UsuarioResponse;
import jakarta.validation.Valid;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          UsuarioRepository usuarioRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        // Lanza AuthenticationException (401) si las credenciales no son válidas.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        Usuario u = usuarioRepository.findByUsername(request.username()).orElseThrow();
        String token = jwtService.generateToken(u.getUsername());
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), toResponse(u));
    }

    @GetMapping("/me")
    public UsuarioResponse me(Authentication authentication) {
        Usuario u = usuarioRepository.findByUsername(authentication.getName()).orElseThrow();
        return toResponse(u);
    }

    private UsuarioResponse toResponse(Usuario u) {
        var perfiles = u.getPerfiles().stream().map(Perfil::getCodigo).sorted().toList();
        return new UsuarioResponse(u.getId(), u.getUsername(), u.getNombreCompleto(), u.getTemaPref(), perfiles);
    }
}
