package com.percy.cursos.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.percy.cursos.dto.RegistrarCompraRequest;
import com.percy.cursos.dto.RegistrarMermaRequest;
import com.percy.cursos.exception.ResourceNotFoundException;
import com.percy.cursos.model.Compra;
import com.percy.cursos.model.Merma;
import com.percy.cursos.model.Usuario;
import com.percy.cursos.repository.UsuarioRepository;
import com.percy.cursos.service.CompraService;
import jakarta.validation.Valid;

/**
 * Controlador REST para compras de mercadería e inventario de mermas en JaranaBar.
 * Base URL: /api/v1/compras
 */
@RestController
@RequestMapping("/api/v1/compras")
@PreAuthorize("hasRole('ADMIN')")
public class CompraController {

    private final CompraService compraService;
    private final UsuarioRepository usuarioRepository;

    public CompraController(CompraService compraService, UsuarioRepository usuarioRepository) {
        this.compraService = compraService;
        this.usuarioRepository = usuarioRepository;
    }

    // 1. Listar facturas de compra de mercadería
    @GetMapping
    public ResponseEntity<List<Compra>> listarCompras() {
        return ResponseEntity.ok(compraService.listarCompras());
    }

    // 2. Obtener detalle de factura de compra por ID
    @GetMapping("/{id}")
    public ResponseEntity<Compra> obtenerCompraPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(compraService.obtenerCompraPorId(id));
    }

    // 3. Registrar compra de mercadería (incrementa stock y actualiza costos referenciales)
    @PostMapping
    public ResponseEntity<Compra> registrarCompra(
            @Valid @RequestBody RegistrarCompraRequest req,
            Authentication authentication) {
        Usuario admin = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Administrador no encontrado: " + authentication.getName()));

        Compra compra = compraService.registrarCompra(req, admin);
        return ResponseEntity.status(HttpStatus.CREATED).body(compra);
    }

    // 4. Listar historial de roturas y mermas registradas
    @GetMapping("/mermas")
    public ResponseEntity<List<Merma>> listarMermas() {
        return ResponseEntity.ok(compraService.listarMermas());
    }

    // 5. Registrar merma de producto (baja autorizada de stock por rotura o vencimiento)
    @PostMapping("/mermas")
    public ResponseEntity<Merma> registrarMerma(
            @Valid @RequestBody RegistrarMermaRequest req,
            Authentication authentication) {
        Usuario supervisor = usuarioRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor no encontrado: " + authentication.getName()));

        Merma merma = compraService.registrarMerma(req, supervisor);
        return ResponseEntity.status(HttpStatus.CREATED).body(merma);
    }
}