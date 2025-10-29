package com.mx.ApiRestComedor.controller;

import com.mx.ApiRestComedor.entity.Mesas;
import com.mx.ApiRestComedor.service.MesasServicio;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/MesasWS")
@CrossOrigin
public class MesasWS {

    private final MesasServicio servicio;

    public MesasWS(MesasServicio servicio) { this.servicio = servicio; }

    // LISTAR
    // GET http://localhost:9003/MesasWS/mostrar
    @GetMapping("/mostrar")
    public ResponseEntity<List<Mesas>> mostrar() {
        return ResponseEntity.ok(servicio.listar());
    }

    // GUARDAR (validar id_mesa y num_mesa no se repita, id_mesero exista)
    // POST http://localhost:9003/MesasWS/guardar/1   (1 = id_mesero)
    @PostMapping("/guardar/{idMesero}")
    public ResponseEntity<?> guardar(@PathVariable("idMesero") Integer idMesero, @RequestBody Mesas body) {
        try {
            Mesas creado = servicio.guardar(idMesero, body);
            return ResponseEntity.created(URI.create("/MesasWS/buscar/" + creado.getId())).body(creado);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al guardar mesa");
        }
    }

    // BUSCARXID
    // GET http://localhost:9003/MesasWS/buscar/101
    @GetMapping("/buscar/{idMesa}")
    public ResponseEntity<?> buscar(@PathVariable("idMesa") Integer idMesa) {
        Optional<Mesas> op = servicio.buscarPorId(idMesa);
        return op.<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe la mesa con id " + idMesa));
    }

    // EDITAR (validar que el id_mesa exista y id_mesero exista si cambia)
    // PUT http://localhost:9003/MesasWS/editar/101
    @PutMapping("/editar/{idMesa}")
    public ResponseEntity<?> editar(@PathVariable("idMesa") Integer idMesa, @RequestBody Mesas body) {
        try {
            Optional<Mesas> op = servicio.editar(idMesa, body);
            return op.<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe la mesa con id " + idMesa));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error al editar mesa");
        }
    }

    // ELIMINAR (validar que el id_mesa exista)
    // DELETE http://localhost:9003/MesasWS/eliminar/101
    @DeleteMapping("/eliminar/{idMesa}")
    public ResponseEntity<?> eliminar(@PathVariable("idMesa") Integer idMesa) {
        boolean ok = servicio.eliminar(idMesa);
        if (ok) return ResponseEntity.noContent().build();
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe la mesa con id " + idMesa);
    }

    @GetMapping("/ping")
    public String ping() { return "MesasWS OK"; }
}
