package com.mx.ApiRestComedor.service;

import com.mx.ApiRestComedor.entity.Mesero;
import com.mx.ApiRestComedor.repository.MeseroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class MeseroServicio {

    private final MeseroRepository repo;

    public MeseroServicio(MeseroRepository repo) { this.repo = repo; }

    @Transactional(readOnly = true)
    public List<Mesero> listar() { return repo.findAll(); }

    @Transactional(readOnly = true)
    public Optional<Mesero> buscarPorId(Integer id) { return repo.findById(id); }

    @Transactional
    public Mesero guardar(Mesero m) {
        if (m.getId() == null) throw new IllegalArgumentException("ID es obligatorio (no autogenerado).");
        if (repo.existsById(m.getId())) throw new IllegalArgumentException("ID ya existe.");
        if (estaVacio(m.getNombre()) || estaVacio(m.getApp())) throw new IllegalArgumentException("NOMBRE y APP son obligatorios.");
        if (m.getSueldo() == null || m.getSueldo().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("SUELDO debe ser > 0.");
        if (repo.existsNombreCompleto(m.getNombre(), m.getApp(), m.getApm()))
            throw new IllegalArgumentException("El nombre completo ya existe.");

        return repo.save(m);
    }

    @Transactional
    public Optional<Mesero> editar(Integer id, Mesero data) {
        return repo.findById(id).map(db -> {
            // Toma el valor nuevo si viene, si no, conserva el actual
            String nuevoNombre = (data.getNombre() != null) ? data.getNombre().trim() : db.getNombre();
            String nuevoApp    = (data.getApp()    != null) ? data.getApp().trim()    : db.getApp();
            String nuevoApm    = (data.getApm()    != null) ? data.getApm().trim()    : db.getApm();

            // Validaciones: nombre/app no vacíos después del fallback
            if (nuevoNombre == null || nuevoNombre.isEmpty() ||
                nuevoApp == null || nuevoApp.isEmpty()) {
                throw new IllegalArgumentException("NOMBRE y APP no pueden quedar vacíos.");
            }

            // Validación de sueldo si lo envían
            if (data.getSueldo() != null && data.getSueldo().compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("SUELDO debe ser > 0.");
            }

            // Duplicado de nombre completo (permitiendo el propio registro)
            boolean duplicado = repo.existsNombreCompleto(nuevoNombre, nuevoApp, nuevoApm)
                    && !(igual(db.getNombre(), nuevoNombre) && igual(db.getApp(), nuevoApp) && igual(db.getApm(), nuevoApm));
            if (duplicado) {
                throw new IllegalArgumentException("El nombre completo ya existe.");
            }

            // Asignar cambios
            db.setNombre(nuevoNombre);
            db.setApp(nuevoApp);
            db.setApm(nuevoApm);
            if (data.getSueldo() != null) db.setSueldo(data.getSueldo());

            return repo.save(db);
        });
    }


    @Transactional
    public boolean eliminar(Integer id) {
        if (!repo.existsById(id)) return false;
        repo.deleteById(id);
        return true;
    }

    private boolean estaVacio(String s) { return s == null || s.trim().isEmpty(); }
    private boolean igual(String a, String b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }
}
