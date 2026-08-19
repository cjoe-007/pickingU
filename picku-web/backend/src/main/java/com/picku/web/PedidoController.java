package com.picku.web;

import com.picku.domain.Usuario;
import com.picku.repository.UsuarioRepository;
import com.picku.security.EmpresaActual;
import com.picku.service.PedidoImportService;
import com.picku.service.PedidoService;
import com.picku.web.dto.ImportResultado;
import com.picku.web.dto.PedidoDetailResponse;
import com.picku.web.dto.PedidoResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@PreAuthorize("hasAnyRole('ADMIN','MATRICULADOR')")
public class PedidoController {

    private final PedidoService pedidoService;
    private final PedidoImportService pedidoImportService;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaActual empresaActual;

    public PedidoController(PedidoService pedidoService,
                            PedidoImportService pedidoImportService,
                            UsuarioRepository usuarioRepository,
                            EmpresaActual empresaActual) {
        this.pedidoService = pedidoService;
        this.pedidoImportService = pedidoImportService;
        this.usuarioRepository = usuarioRepository;
        this.empresaActual = empresaActual;
    }

    @GetMapping
    public List<PedidoResponse> listar(Authentication auth) {
        return pedidoService.listar(empresaActual.id(auth));
    }

    @GetMapping("/{id}")
    public PedidoDetailResponse obtener(@PathVariable Long id, Authentication auth) {
        return pedidoService.obtener(empresaActual.id(auth), id);
    }

    @PostMapping(value = "/importar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImportResultado importar(@RequestParam("file") MultipartFile file, Authentication auth) {
        Usuario u = usuarioRepository.findByUsername(auth.getName()).orElseThrow();
        return pedidoImportService.importar(empresaActual.id(auth), u, file);
    }

    @DeleteMapping("/{id}")
    public void eliminar(@PathVariable Long id, Authentication auth) {
        pedidoService.eliminar(empresaActual.id(auth), id);
    }
}
