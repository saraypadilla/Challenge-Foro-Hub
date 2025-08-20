package com.foro.forohub.service;

import com.foro.forohub.dto.TopicoRequestDTO;
import com.foro.forohub.dto.TopicoResponseDTO;
import com.foro.forohub.dto.TopicoUpdateDTO;
import com.foro.forohub.model.Topico;
import com.foro.forohub.model.TopicoStatus;
import com.foro.forohub.model.Usuario;
import com.foro.forohub.model.Curso;
import com.foro.forohub.repository.TopicoRepository;
import com.foro.forohub.repository.UsuarioRepository;
import com.foro.forohub.repository.CursoRepository;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TopicoService {

    private final TopicoRepository topicoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;

    public TopicoService(
            TopicoRepository topicoRepository,
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository
    ) {
        this.topicoRepository = topicoRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
    }

    @Transactional
    public TopicoResponseDTO crearTopico(TopicoRequestDTO dto) {
        // Validar duplicados
        topicoRepository.findByTituloAndMensaje(dto.titulo(), dto.mensaje())
                .ifPresent(t -> {
                    throw new IllegalArgumentException("Ya existe un tópico con el mismo título y mensaje");
                });

        // Buscar autor y curso
        Usuario autor = usuarioRepository.findById(dto.autorId())
                .orElseThrow(() -> new IllegalArgumentException("Autor no encontrado"));

        Curso curso = cursoRepository.findById(dto.cursoId())
                .orElseThrow(() -> new IllegalArgumentException("Curso no encontrado"));

        // Crear tópico con enum
        Topico topico = Topico.builder()
                .titulo(dto.titulo())
                .mensaje(dto.mensaje())
                .fechaCreacion(LocalDateTime.now())
                .status(TopicoStatus.ABIERTO) // Valor inicial del enum
                .autor(autor)
                .curso(curso)
                .build();

        Topico guardado = topicoRepository.save(topico);

        return new TopicoResponseDTO(
                guardado.getId(),
                guardado.getTitulo(),
                guardado.getMensaje(),
                guardado.getFechaCreacion(),
                guardado.getStatus().name(), // Convertimos enum a String para el DTO
                guardado.getAutor().getNombre(),
                guardado.getCurso().getNombre()
        );
    }

    public List<TopicoResponseDTO> listarTopicos() {
        List<Topico> topicos = topicoRepository.findAll();

        return topicos.stream()
                .map(t -> new TopicoResponseDTO(
                        t.getId(),
                        t.getTitulo(),
                        t.getMensaje(),
                        t.getFechaCreacion(),
                        t.getStatus().name(),
                        t.getAutor().getNombre(),
                        t.getCurso().getNombre()
                ))
                .collect(Collectors.toList());
    }

    public TopicoResponseDTO obtenerTopicoPorId(Long id) {
        Topico topico = topicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tópico no encontrado"));

        return new TopicoResponseDTO(
                topico.getId(),
                topico.getTitulo(),
                topico.getMensaje(),
                topico.getFechaCreacion(),
                topico.getStatus().name(),
                topico.getAutor().getNombre(),
                topico.getCurso().getNombre()
        );
    }

    @Transactional
    public TopicoResponseDTO actualizarTopico(Long id, TopicoUpdateDTO dto) {
        Topico topico = topicoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Tópico no encontrado"));

        // Validar duplicados
        topicoRepository.findByTituloAndMensaje(dto.titulo(), dto.mensaje())
                .ifPresent(t -> {
                    if (!t.getId().equals(id)) {
                        throw new IllegalArgumentException("Ya existe un tópico con el mismo título y mensaje");
                    }
                });

        // Actualizar datos
        topico.setTitulo(dto.titulo());
        topico.setMensaje(dto.mensaje());

        Topico actualizado = topicoRepository.save(topico);

        return new TopicoResponseDTO(
                actualizado.getId(),
                actualizado.getTitulo(),
                actualizado.getMensaje(),
                actualizado.getFechaCreacion(),
                actualizado.getStatus().name(),
                actualizado.getAutor().getNombre(),
                actualizado.getCurso().getNombre()
        );
    }

    @Transactional
    public void eliminarTopico(Long id) {
        if (!topicoRepository.existsById(id)) {
            throw new IllegalArgumentException("Tópico no encontrado");
        }
        topicoRepository.deleteById(id);
    }
}
