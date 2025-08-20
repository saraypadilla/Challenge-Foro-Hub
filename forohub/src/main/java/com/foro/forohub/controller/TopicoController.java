package com.foro.forohub.controller;

import com.foro.forohub.dto.TopicoRequestDTO;
import com.foro.forohub.dto.TopicoResponseDTO;
import com.foro.forohub.dto.TopicoUpdateDTO;
import com.foro.forohub.service.TopicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    private final TopicoService topicoService;

    public TopicoController(TopicoService topicoService) {
        this.topicoService = topicoService;
    }

    // Crear tópico
    @PostMapping
    public ResponseEntity<TopicoResponseDTO> crearTopico(@RequestBody @Valid TopicoRequestDTO dto) {
        TopicoResponseDTO topico = topicoService.crearTopico(dto);
        return ResponseEntity.ok(topico);
    }

    // Listar todos los tópicos
    @GetMapping
    public ResponseEntity<List<TopicoResponseDTO>> listarTopicos() {
        List<TopicoResponseDTO> topicos = topicoService.listarTopicos();
        return ResponseEntity.ok(topicos);
    }

    // Detallar un tópico por ID
    @GetMapping("/{id}")
    public ResponseEntity<TopicoResponseDTO> obtenerTopicoPorId(@PathVariable Long id) {
        TopicoResponseDTO topico = topicoService.obtenerTopicoPorId(id);
        return ResponseEntity.ok(topico);
    }

    // Actualizar un tópico
    @PutMapping("/{id}")
    public ResponseEntity<TopicoResponseDTO> actualizarTopico(
            @PathVariable Long id,
            @RequestBody @Valid TopicoUpdateDTO dto
    ) {
        TopicoResponseDTO actualizado = topicoService.actualizarTopico(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    // Eliminar un tópico
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarTopico(@PathVariable Long id) {
        topicoService.eliminarTopico(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }
}
