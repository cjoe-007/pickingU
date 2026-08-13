package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.service.ImportacionPedidoService;
import com.picku.web.dto.ImportacionResultado;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/importaciones")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class ImportacionController {

    private final ImportacionPedidoService importacionService;
    private final UsuarioRepository usuarioRepository;

    public ImportacionController(ImportacionPedidoService importacionService,
                                 UsuarioRepository usuarioRepository) {
        this.importacionService = importacionService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportacionResultado importar(@RequestParam("file") MultipartFile file,
                                         Authentication authentication) {
        Usuario usuario = usuarioRepository.findByUsername(authentication.getName()).orElseThrow();
        return importacionService.importar(file, usuario);
    }
}
