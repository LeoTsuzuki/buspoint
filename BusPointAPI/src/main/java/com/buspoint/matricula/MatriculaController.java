package com.buspoint.matricula;

import com.buspoint.matricula.dto.MatriculaRequestDTO;
import com.buspoint.matricula.dto.MatriculaResponseDTO;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.buspoint.usuario.Usuario;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    //cadastra (o aluno só pode matricular a si mesmo)
    @PreAuthorize ("hasRole('ADMINISTRADOR') or (hasRole('ALUNO') and #dto.idAluno() == authentication.principal.idUsuario)")
    @PostMapping
    public ResponseEntity<MatriculaResponseDTO> cadastrar(
            @Valid @RequestBody MatriculaRequestDTO dto) {

        MatriculaResponseDTO matricula =
                matriculaService.cadastrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(matricula);
    }

    //lista todas as matriculas
    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping ("/listar")
    public ResponseEntity<List<MatriculaResponseDTO>> listarTodas() {

        return ResponseEntity.ok(
                matriculaService.listarTodas()
        );
    }

    //busca por ID
    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping("/{idMatricula}")
    public ResponseEntity<MatriculaResponseDTO> buscarPorId(
            @PathVariable Long idMatricula) {

        return ResponseEntity.ok(
                matriculaService.buscarPorId(idMatricula)
        );
    }

    //lista as matriculas de uma rota (administrador, ou motorista que tenha viagem nessa rota)
    @PreAuthorize ("hasAnyRole('ADMINISTRADOR','MOTORISTA')")
    @GetMapping("/rota/{idRota}")
    public ResponseEntity<List<MatriculaResponseDTO>> listarPorRota(
            @PathVariable Long idRota,
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                matriculaService.listarPorRota(idRota, usuario)
        );
    }

    //lista as matriculas de um aluno (o próprio aluno ou o administrador)
    @PreAuthorize ("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #idAluno")
    @GetMapping("/aluno/{idAluno}")
    public ResponseEntity<List<MatriculaResponseDTO>> listarPorAluno(
            @PathVariable Long idAluno) {

        return ResponseEntity.ok(
                matriculaService.listarPorAluno(idAluno)
        );
    }

    // Administrador remove qualquer matrícula; o aluno só desvincula a própria
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','ALUNO')")
    @DeleteMapping("/{idMatricula}")
    public ResponseEntity<Void> remover(
            @PathVariable Long idMatricula,
            @AuthenticationPrincipal Usuario usuario) {
        matriculaService.remover(idMatricula, usuario);
        return ResponseEntity.noContent().build();
    }
}