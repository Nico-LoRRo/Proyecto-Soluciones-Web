package com.percy.cursos.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.percy.cursos.dto.CategoriaDTO;
import com.percy.cursos.exception.BadRequestException;
import com.percy.cursos.exception.ConflictException;
import com.percy.cursos.exception.ResourceNotFoundException;
import com.percy.cursos.model.Categoria;
import com.percy.cursos.repository.CategoriaRepository;

@Service
@Transactional
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public CategoriaService(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Categoria> listarActivas() {
        return categoriaRepository.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public Categoria obtenerPorId(Integer id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada con ID: " + id));
    }

    // null/blank -> BARRA; solo se aceptan BARRA o COCINA (sin distinguir mayúsculas)
    private String normalizarEstacion(String estacion) {
        if (estacion == null || estacion.isBlank()) {
            return "BARRA";
        }
        String e = estacion.trim().toUpperCase();
        if (!e.equals("BARRA") && !e.equals("COCINA")) {
            throw new BadRequestException("La estación debe ser BARRA o COCINA");
        }
        return e;
    }

    public Categoria crear(CategoriaDTO dto) {
        if (categoriaRepository.existsByNombre(dto.getNombre())) {
            throw new ConflictException("Ya existe una categoría llamada: " + dto.getNombre());
        }

        Categoria cat = new Categoria();
        cat.setNombre(dto.getNombre());
        cat.setDescripcion(dto.getDescripcion());
        cat.setActivo(dto.getActivo() != null ? dto.getActivo() : true);
        cat.setEstacion(normalizarEstacion(dto.getEstacion()));

        return categoriaRepository.save(cat);
    }

    public Categoria actualizar(Integer id, CategoriaDTO dto) {
        Categoria cat = obtenerPorId(id);

        if (!cat.getNombre().equalsIgnoreCase(dto.getNombre()) && categoriaRepository.existsByNombre(dto.getNombre())) {
            throw new ConflictException("Ya existe una categoría llamada: " + dto.getNombre());
        }

        cat.setNombre(dto.getNombre());
        cat.setDescripcion(dto.getDescripcion());
        if (dto.getActivo() != null) {
            cat.setActivo(dto.getActivo());
        }
        if (dto.getEstacion() != null) {
            cat.setEstacion(normalizarEstacion(dto.getEstacion()));
        }

        return categoriaRepository.save(cat);
    }

    public void cambiarEstado(Integer id, boolean activo) {
        Categoria cat = obtenerPorId(id);
        cat.setActivo(activo);
        categoriaRepository.save(cat);
    }
}
