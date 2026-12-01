package com.percy.cursos.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.percy.cursos.model.HistorialAcceso;
import com.percy.cursos.model.Usuario;
import com.percy.cursos.repository.HistorialAccesoRepository;

@Service
@Transactional
public class HistorialAccesoService {

    private final HistorialAccesoRepository historialAccesoRepository;

    public HistorialAccesoService(HistorialAccesoRepository historialAccesoRepository) {
        this.historialAccesoRepository = historialAccesoRepository;
    }

    public HistorialAcceso registrarAcceso(Usuario usuario, String metodoIngreso, boolean exitoso, String ipTerminal) {
        HistorialAcceso acceso = new HistorialAcceso();
        acceso.setUsuario(usuario);
        acceso.setMetodoIngreso(metodoIngreso);
        acceso.setExitoso(exitoso);
        acceso.setIpTerminal(ipTerminal);
        acceso.setFechaHora(LocalDateTime.now());
        return historialAccesoRepository.save(acceso);
    }

    @Transactional(readOnly = true)
    public List<HistorialAcceso> listarTodos() {
        return historialAccesoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<HistorialAcceso> listarPorUsuario(Integer usuarioId) {
        return historialAccesoRepository.findByUsuarioIdOrderByFechaHoraDesc(usuarioId);
    }

    @Transactional(readOnly = true)
    public List<HistorialAcceso> listarPorRangoFecha(LocalDateTime inicio, LocalDateTime fin) {
        return historialAccesoRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(inicio, fin);
    }
}
