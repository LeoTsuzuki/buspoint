package com.buspoint.viagem;

import com.buspoint.viagem.dto.ViagemRequestDTO;
import com.buspoint.viagem.dto.ViagemResponseDTO;
import com.buspoint.viagem.dto.FinalizarViagemRequestDTO;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.buspoint.usuario.Usuario;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/viagens")
public class ViagemController {

    private final ViagemService viagemService;

    
    public ViagemController(ViagemService viagemService) {
        this.viagemService = viagemService;
    }

    //cadastra uma viagem
    @PreAuthorize ("hasRole('ADMINISTRADOR') or hasRole('MOTORISTA')")
    @PostMapping ("/cadastrar")
    public ResponseEntity<ViagemResponseDTO> cadastrar(
            @Valid @RequestBody ViagemRequestDTO dto) {

        ViagemResponseDTO viagem =
                viagemService.cadastrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(viagem);
    }

    //lista todas as viagens
    @PreAuthorize ("hasRole('ADMINISTRADOR') or hasRole('MOTORISTA')")
    @GetMapping ("/listar")
    public ResponseEntity<List<ViagemResponseDTO>> listarTodas() {
        return ResponseEntity.ok(
                viagemService.listarTodas()
        );
    }

    // Viagens do usuário logado (motorista: as dele / aluno: as das rotas em que está matriculado)
    @PreAuthorize ("hasAnyRole('ADMINISTRADOR','MOTORISTA','ALUNO')")
    @GetMapping ("/minhas")
    public ResponseEntity<List<ViagemResponseDTO>> listarMinhas(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                viagemService.listarMinhas(usuario)
        );
    }

    //busca a viagem pelo ID
    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping("/{idViagem}")
    public ResponseEntity<ViagemResponseDTO> buscarPorId(
            @PathVariable Long idViagem) {

        return ResponseEntity.ok(
                viagemService.buscarPorId(idViagem)
        );
    }

    
    //Inicia uma viagem pendente
    @PreAuthorize ("hasRole('MOTORISTA')")
    @PatchMapping("/{idViagem}/iniciar")
    public ResponseEntity<ViagemResponseDTO> iniciarViagem(
            @PathVariable Long idViagem,
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                viagemService.iniciarViagem(idViagem, usuario)
        );
    }

    // CORREÇÃO: Trocar a anotação @PatchMapping por @PutMapping para alinhar o contrato com o Front-end
    @PreAuthorize ("hasRole('MOTORISTA')")
    @PutMapping("/{idViagem}/finalizar")
    public ResponseEntity<ViagemResponseDTO> finalizarViagem(
            @PathVariable Long idViagem,
            @Valid @RequestBody(required = false) FinalizarViagemRequestDTO dto,
            @AuthenticationPrincipal Usuario usuario) {

        String observacao = dto == null
                ? null
                : dto.observacaoFinalizacao();

        return ResponseEntity.ok(
                viagemService.finalizarViagem(idViagem, observacao, usuario)
        );
    }

    // Exclui uma viagem (só o administrador, e só se estiver pendente ou não realizada)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping("/{idViagem}")
    public ResponseEntity<Void> excluir(@PathVariable Long idViagem) {
        viagemService.excluir(idViagem);
        return ResponseEntity.noContent().build();
    }

}