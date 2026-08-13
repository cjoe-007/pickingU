package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.service.NotificacionService;
import com.picku.web.dto.NotificacionResponse;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionController {

    private final NotificacionService notificacionService;
    private final UsuarioRepository usuarioRepository;

    public NotificacionController(NotificacionService notificacionService,
                                  UsuarioRepository usuarioRepository) {
        this.notificacionService = notificacionService;
        this.usuarioRepository = usuarioRepository;
    }

    @GetMapping
    public List<NotificacionResponse> listar(@RequestParam(required = false, defaultValue = "false") boolean soloNoLeidas,
                                             Authentication auth) {
        Usuario u = usuario(auth);
        return notificacionService.listar(u.getId(), soloNoLeidas);
    }

    @PostMapping("/{id}/leida")
    public void marcarLeida(@PathVariable Long id, Authentication auth) {
        notificacionService.marcarLeida(id, usuario(auth).getId());
    }

    private Usuario usuario(Authentication auth) {
        return usuarioRepository.findByUsername(auth.getName()).orElseThrow();
    }
}
