package com.mx.ApiRestComedor.service;

import com.mx.ApiRestComedor.entity.Mesero;
import com.mx.ApiRestComedor.entity.Mesas;
import com.mx.ApiRestComedor.repository.MeseroRepository;
import com.mx.ApiRestComedor.repository.MesasRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MesasServicio {

    private final MesasRepository repo;
    private final MeseroRepository meseroRepo;

    public MesasServicio(MesasRepository repo, MeseroRepository meseroRepo) {
        this.repo = repo; this.meseroRepo = meseroRepo;
    }

    @Transactional(readOnly = true)
    public List<Mesas> listar() { return repo.findAll(); }

    @Transactional(readOnly = true)
    public Optional<Mesas> buscarPorId(Integer id) { return repo.findById(id); }

    @Transactional
    public Mesas guardar(Integer idMesero, Mesas mesa) {
        if (mesa.getId() == null) throw new IllegalArgumentException("ID_MESA es obligatorio (no autogenerado).");
        if (repo.existsById(mesa.getId())) throw new IllegalArgumentException("ID_MESA ya existe.");
        if (mesa.getNumMesa() == null || mesa.getNumMesa() <= 0) throw new IllegalArgumentException("NUM_MESA debe ser > 0.");
        if (mesa.getNumSillas() == null || mesa.getNumSillas() <= 0) throw new IllegalArgumentException("NUM_SILLAS debe ser > 0.");
        if (repo.existsByNumMesa(mesa.getNumMesa())) throw new IllegalArgumentException("NUM_MESA ya existe.");
        Mesero mesero = meseroRepo.findById(idMesero).orElseThrow(() -> new IllegalArgumentException("El MESERO " + idMesero + " no existe."));
        mesa.setMesero(mesero);
        return repo.save(mesa);
    }

    @Transactional
    public Optional<Mesas> editar(Integer idMesa, Mesas data) {
        return repo.findById(idMesa).map(db -> {
            if (data.getNumMesa() != null) {
                if (data.getNumMesa() <= 0) throw new IllegalArgumentException("NUM_MESA debe ser > 0.");
                // Si quiere cambiar a un num_mesa que ya existe en otra mesa, invalida
                if (!data.getNumMesa().equals(db.getNumMesa()) && repo.existsByNumMesa(data.getNumMesa()))
                    throw new IllegalArgumentException("NUM_MESA ya existe.");
                db.setNumMesa(data.getNumMesa());
            }
            if (data.getNumSillas() != null) {
                if (data.getNumSillas() <= 0) throw new IllegalArgumentException("NUM_SILLAS debe ser > 0.");
                db.setNumSillas(data.getNumSillas());
            }
            // Cambiar mesero (si viene anidado)
            if (data.getMesero() != null && data.getMesero().getId() != null) {
                Integer nuevoMeseroId = data.getMesero().getId();
                Mesero mesero = meseroRepo.findById(nuevoMeseroId)
                        .orElseThrow(() -> new IllegalArgumentException("El MESERO " + nuevoMeseroId + " no existe."));
                db.setMesero(mesero);
            }
            return repo.save(db);
        });
    }

    @Transactional
    public boolean eliminar(Integer idMesa) {
        if (!repo.existsById(idMesa)) return false;
        repo.deleteById(idMesa);
        return true;
    }
}
