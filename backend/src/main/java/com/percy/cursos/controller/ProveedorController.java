package com.percy.cursos.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.percy.cursos.dto.ProveedorDTO;
import com.percy.cursos.model.Proveedor;
import com.percy.cursos.service.ProveedorService;
import jakarta.validation.Valid;

/**
 * Controlador REST para la gestión de proveedores y distribuidores en JaranaBar.
 * Base URL: /api/v1/proveedores
 */
@RestController
@RequestMapping("/api/v1/proveedores")
@PreAuthorize("hasRole('ADMIN')")
public class ProveedorController {

    private final ProveedorService proveedorService;

    public ProveedorController(ProveedorService proveedorService) {
        this.proveedorService = proveedorService;
    }

    // 1. Listar todos los proveedores
    @GetMapping
    public ResponseEntity<List<Proveedor>> listarTodos() {
        return ResponseEntity.ok(proveedorService.listarTodos());
    }

    // 2. Obtener proveedor por ID
    @GetMapping("/{id}")
    public ResponseEntity<Proveedor> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(proveedorService.obtenerPorId(id));
    }

    // 3. Buscar proveedor por RUC o DNI
    @GetMapping("/ruc/{rucDni}")
    public ResponseEntity<Proveedor> obtenerPorRuc(@PathVariable String rucDni) {
        return ResponseEntity.ok(proveedorService.obtenerPorRuc(rucDni));
    }

    // 4. Crear nuevo proveedor con validación de RUC
    @PostMapping
    public ResponseEntity<Proveedor> crear(@Valid @RequestBody ProveedorDTO dto) {
        Proveedor nuevo = proveedorService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    // 5. Actualizar razón social, contacto o teléfono de proveedor
    @PutMapping("/{id}")
    public ResponseEntity<Proveedor> actualizar(@PathVariable Integer id, @Valid @RequestBody ProveedorDTO dto) {
        return ResponseEntity.ok(proveedorService.actualizar(id, dto));
    }

    // 6. Eliminar proveedor
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        proveedorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}