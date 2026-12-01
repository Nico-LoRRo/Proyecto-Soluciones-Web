package com.percy.cursos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.percy.cursos.model.Usuario;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsername(String username);
    Optional<Usuario> findByPin(String pin);
    boolean existsByUsername(String username);
    boolean existsByPin(String pin);
    List<Usuario> findByActivoTrue();
    List<Usuario> findByRol(String rol);
    long countByRolAndActivoTrue(String rol);
}
