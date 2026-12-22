package com.buspoint.rotapontoparada;

import com.buspoint.rotapontoparada.dto.RotaPontoParadaRequestDTO;
import com.buspoint.rotapontoparada.dto.RotaPontoParadaResponseDTO;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.buspoint.usuario.Usuario;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rotas/{idRota}/pontos")
public class RotaPontoParadaController {

    private final RotaPontoParadaService service;

    public RotaPontoParadaController(
            RotaPontoParadaService service) {

        this.service = service;
    }

    // Administrador, ou motorista que tenha viagem nesta rota
    @PreAuthorize("hasAnyRole('ADMINISTRADOR','MOTORISTA')")
    @PostMapping("/cadastrar")
    public ResponseEntity<RotaPontoParadaResponseDTO> adicionarPonto(
            @PathVariable Long idRota,
            @Valid @RequestBody RotaPontoParadaRequestDTO dto,
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(RotaPontoParadaResponseDTO.fromEntity(
                        service.adicionarPonto(idRota, dto, usuario)
                ));
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR','MOTORISTA','ALUNO')")
    @GetMapping("/listar")
    public ResponseEntity<List<RotaPontoParadaResponseDTO>> listarPontos(
            @PathVariable Long idRota) {

        return ResponseEntity.ok(
                service.listarPontosDaRota(idRota)
                        .stream()
                        .map(RotaPontoParadaResponseDTO::fromEntity)
                        .toList()
        );
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR','MOTORISTA')")
    @DeleteMapping("/{idPonto}")
    public ResponseEntity<Void> removerPonto(
            @PathVariable Long idRota,
            @PathVariable Long idPonto,
            @AuthenticationPrincipal Usuario usuario) {

        service.removerPonto(idRota, idPonto, usuario);

        return ResponseEntity.noContent().build();
    }
}