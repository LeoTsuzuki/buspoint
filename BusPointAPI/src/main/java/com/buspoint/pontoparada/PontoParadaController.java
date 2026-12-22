package com.buspoint.pontoparada;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

@RestController
@RequestMapping("/api/pontos-parada")
public class PontoParadaController {

    private final PontoParadaService pontoParadaService;

    public PontoParadaController(PontoParadaService pontoParadaService) {
        this.pontoParadaService = pontoParadaService;
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR') or hasRole('ALUNO') or hasRole('MOTORISTA')")
    @PostMapping ("/cadastrar")
    public ResponseEntity<PontoParada> cadastrarPonto(
            @RequestBody @Valid PontoParada pontoParada 
            ) {

        PontoParada novoPonto =
                pontoParadaService.cadastrar(pontoParada);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(novoPonto);
    }

    @PreAuthorize ("hasAnyRole('ADMINISTRADOR','MOTORISTA')")
    @GetMapping ("/listar")
    public ResponseEntity<List<PontoParada>> listarTodos() {

        return ResponseEntity.ok(
                pontoParadaService.listarTodos()
        );
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping("/{id}")
    public ResponseEntity<PontoParada> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                pontoParadaService.buscarPorId(id)
        );
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @PutMapping("/{id}")
    public ResponseEntity<PontoParada> atualizar(
            @PathVariable Long id,
            @RequestBody PontoParada pontoParada) {

        return ResponseEntity.ok(
                pontoParadaService.atualizar(id, pontoParada)
        );
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(
            @PathVariable Long id) {

        pontoParadaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}