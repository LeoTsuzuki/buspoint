package com.buspoint.onibus;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/onibus")
public class OnibusController {

    private final OnibusService onibusService;

    public OnibusController(OnibusService onibusService) {
        this.onibusService = onibusService;
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR') or hasRole('MOTORISTA')")
    @PostMapping ("/cadastrar")
    public ResponseEntity<Onibus> cadastrar(
            @Valid @RequestBody Onibus onibus) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(onibusService.cadastrar(onibus));
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR') or hasRole('MOTORISTA')")
    @GetMapping ("/listar")
    public ResponseEntity<List<Onibus>> listarTodos() {
        return ResponseEntity.ok(
                onibusService.listarTodos()
        );
    }
    @PreAuthorize ("hasRole('ADMINISTRADOR') or hasRole('MOTORISTA')")
    @GetMapping("/ativos")
    public ResponseEntity<List<Onibus>> listarAtivos() {
        return ResponseEntity.ok(
                onibusService.listarAtivos()
        );
    }

    @PreAuthorize ("hasAnyRole('ADMINISTRADOR','MOTORISTA','ALUNO')")
    @GetMapping("/{id}")
    public ResponseEntity<Onibus> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                onibusService.buscarPorId(id)
        );
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @PutMapping("atualizar/{id}")
    public ResponseEntity<Onibus> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody Onibus onibus) {

        return ResponseEntity.ok(
                onibusService.atualizar(id, onibus)
        );
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @PatchMapping("/{id}/desativar")
    public ResponseEntity<Void> desativar(
            @PathVariable Long id) {

        onibusService.desativar(id);

        return ResponseEntity.noContent().build();
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @PatchMapping("/{id}/ativar")
    public ResponseEntity<Void> ativar(
            @PathVariable Long id) {

        onibusService.ativar(id);

        return ResponseEntity.noContent().build();
    }
}