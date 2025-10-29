package com.mx.ApiRestComedor.controller;

import com.mx.ApiRestComedor.entity.Mesero;
import com.mx.ApiRestComedor.service.MeseroServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/MeseroWS")
@CrossOrigin
public class MeseroWS {

    private final MeseroServicio servicio;

    public MeseroWS(MeseroServicio servicio) { this.servicio = servicio; }

    // LISTAR
    // GET http://localhost:9003/MeseroWS/mostrar
    @GetMapping("/mostrar")
    public ResponseEntity<List<Mesero>> mostrar() {
        return ResponseEntity.ok(servicio.listar());
    }

    // GUARDAR (validar id y nombre completo no se repita)
    // POST http://localhost:9003/MeseroWS/guardar
    @PostMapping("/guardar")
    public ResponseEntity<?> guardar(@RequestBody Mesero body) {
        try {
            Mesero creado = servicio.guardar(body);
            return ResponseEntity.created(URI.create("/MeseroWS/buscar/" + creado.getId())).body(creado);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al guardar mesero");
        }
    }

    // BUSCARXID
    // GET http://localhost:9003/MeseroWS/buscar/1
    @GetMapping("/buscar/{id}")
    public ResponseEntity<?> buscar(@PathVariable("id") Integer id) {
        Optional<Mesero> op = servicio.buscarPorId(id);
        return op.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe el mesero con id " + id));
    }

    // EDITAR (validar que el id exista)
    // PUT http://localhost:9003/MeseroWS/editar/1
    @PutMapping("/editar/{id}")
    public ResponseEntity<?> editar(@PathVariable("id") Integer id, @RequestBody Mesero body) {
        try {
            Optional<Mesero> op = servicio.editar(id, body);
            return op.<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe el mesero con id " + id));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al editar mesero");
        }
    }

    // ELIMINAR (validar que el id exista)
    // DELETE http://localhost:9003/MeseroWS/eliminar/1
    @DeleteMapping("/eliminar/{id}")
    public ResponseEntity<?> eliminar(@PathVariable("id") Integer id) {
        boolean ok = servicio.eliminar(id);
        if (ok) return ResponseEntity.noContent().build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe el mesero con id " + id);
    }

    @GetMapping("/ping")
    public String ping() { return "MeseroWS OK"; }
}
