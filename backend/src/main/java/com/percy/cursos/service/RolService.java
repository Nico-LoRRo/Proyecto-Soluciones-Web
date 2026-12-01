package com.percy.cursos.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.percy.cursos.exception.BadRequestException;
import com.percy.cursos.exception.ConflictException;
import com.percy.cursos.exception.ResourceNotFoundException;
import com.percy.cursos.model.Rol;
import com.percy.cursos.repository.RolRepository;

@Service
@Transactional
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    public List<Rol> listarTodos() {
        return rolRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Rol obtenerPorId(Integer id) {
        return rolRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public Rol obtenerPorNombre(String nombre) {
        return rolRepository.findByNombre(nombre)
                .orElseThrow(() -> new ResourceNotFoundException("Rol no encontrado: " + nombre));
    }

    public Rol crear(Rol rol) {
        // Spring Security exige el prefijo ROLE_ para que hasRole('X') funcione
        if (rol.getNombre() == null || !rol.getNombre().matches("^ROLE_[A-Z_]+$")) {
            throw new BadRequestException("El nombre del rol debe tener el formato ROLE_NOMBRE (mayúsculas)");
        }
        if (rolRepository.existsByNombre(rol.getNombre())) {
            throw new ConflictException("El rol '" + rol.getNombre() + "' ya existe en el sistema");
        }
        return rolRepository.save(rol);
    }
}
