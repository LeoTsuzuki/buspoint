package com.buspoint.registrotransporte;

import com.buspoint.registrotransporte.dto.RegistroTransporteRequestDTO;
import com.buspoint.registrotransporte.dto.RegistroTransporteResponseDTO;
import com.buspoint.registrotransporte.dto.InvalidarRegistroRequestDTO;

import com.buspoint.usuario.Usuario;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registros-transporte")
public class RegistroTransporteController {

    private final RegistroTransporteService registroTransporteService;

    public RegistroTransporteController(
            RegistroTransporteService registroTransporteService) {

        this.registroTransporteService = registroTransporteService;
    }

    // Cadastra um registro de transporte
    @PreAuthorize ("hasRole('MOTORISTA') or (hasRole('ALUNO') and #dto.idAluno() == authentication.principal.idUsuario)")
    @PostMapping ("/cadastrar")
    public ResponseEntity<RegistroTransporteResponseDTO> cadastrar(
            @Valid @RequestBody RegistroTransporteRequestDTO dto,
            @AuthenticationPrincipal Usuario usuario) {

        RegistroTransporteResponseDTO registro =
                registroTransporteService.cadastrar(dto, usuario);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registro);
    }

    // Invalida um registro feito por engano
    @PreAuthorize ("hasAnyRole('ADMINISTRADOR','MOTORISTA')")
    @PatchMapping("/{idAluno}/{idViagem}/{tipoRegistro}/invalidar")
    public ResponseEntity<RegistroTransporteResponseDTO> invalidar(
            @PathVariable Long idAluno,
            @PathVariable Long idViagem,
            @PathVariable TipoRegistro tipoRegistro,
            @Valid @RequestBody InvalidarRegistroRequestDTO dto) {

        return ResponseEntity.ok(
                registroTransporteService.invalidar(
                        idAluno,
                        idViagem,
                        tipoRegistro,
                        dto.justificativa()
                )
        );
    }

    // Lista todos os registros
    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping
    public ResponseEntity<List<RegistroTransporteResponseDTO>> listarTodos() {

        return ResponseEntity.ok(
                registroTransporteService.listarTodos()
        );
    }

    // Lista os registros de um aluno
    @PreAuthorize ("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #idAluno")
    @GetMapping("/aluno/{idAluno}")
    public ResponseEntity<List<RegistroTransporteResponseDTO>> listarPorAluno(
            @PathVariable Long idAluno) {

        return ResponseEntity.ok(
                registroTransporteService.listarPorAluno(idAluno)
        );
    }

    // Lista os registros de uma viagem
    @PreAuthorize ("hasAnyRole('ADMINISTRADOR','MOTORISTA')")
    @GetMapping("/viagem/{idViagem}")
    public ResponseEntity<List<RegistroTransporteResponseDTO>> listarPorViagem(
            @PathVariable Long idViagem) {

        return ResponseEntity.ok(
                registroTransporteService.listarPorViagem(idViagem)
        );
    }
}