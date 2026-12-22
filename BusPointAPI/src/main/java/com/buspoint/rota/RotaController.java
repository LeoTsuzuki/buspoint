package com.buspoint.rota;

import com.buspoint.rota.dto.RotaRequestDTO;
import com.buspoint.rota.dto.RotaResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rotas")
public class RotaController {

    private final RotaService rotaService;

    public RotaController(RotaService rotaService) {
        this.rotaService = rotaService;
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping
    public ResponseEntity<RotaResponseDTO> cadastrar(
            @Valid @RequestBody RotaRequestDTO dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(rotaService.cadastrar(dto));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @GetMapping ("/listar")
    public ResponseEntity<List<RotaResponseDTO>> listarTodas() {

        return ResponseEntity.ok(
                rotaService.listarTodas()
        );
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR','MOTORISTA','ALUNO')")
    @GetMapping("/ativas")
    public ResponseEntity<List<RotaResponseDTO>> listarAtivas() {

        return ResponseEntity.ok(
                rotaService.listarAtivas()
        );
    }

    @PreAuthorize("hasAnyRole('ADMINISTRADOR','MOTORISTA','ALUNO')")
    @GetMapping("/{id}")
    public ResponseEntity<RotaResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                rotaService.buscarPorId(id)
        );
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping("alterar/{id}")
    public ResponseEntity<RotaResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody RotaRequestDTO dto) {

        return ResponseEntity.ok(
                rotaService.atualizar(id, dto)
        );
    }

    @PatchMapping("/{id}/desativar")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<Void> desativar(
            @PathVariable Long id) {

        rotaService.desativar(id);

        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(@PathVariable Long id) {
        rotaService.ativar(id);
        return ResponseEntity.noContent().build();
    }
}