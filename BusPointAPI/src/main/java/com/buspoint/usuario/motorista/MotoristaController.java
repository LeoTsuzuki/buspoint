package com.buspoint.usuario.motorista;

import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buspoint.usuario.motorista.dto.CadastrarMotoristaDTO;

@RestController
@RequestMapping("/api/motoristas")
public class MotoristaController {

    private final MotoristaService motoristaService;

    public MotoristaController(MotoristaService service) {
        this.motoristaService = service;
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping ("/listar")
    public List<Motorista> buscarTodos() {
        return motoristaService.buscarTodos();
    }

    // Onde antes estava @PreAuthorize("hasRole('ADMINISTRADOR')") no método de buscarPorId
    // CORREÇÃO: Usamos o SpEL (Spring Expression Language) para verificar se o ID 
    // da URL bate com o ID do usuário logado (authentication.principal).
    @PreAuthorize("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #id")
    @GetMapping("listarPorId/{id}")
    public Motorista buscarPorId(@PathVariable Long id) {
        return motoristaService.buscarPorId(id);
    }

    @PostMapping ("/cadastrar")
    public ResponseEntity<? > cadastrar(@Valid @RequestBody CadastrarMotoristaDTO dados) {
        motoristaService.registrar(dados);
        return ResponseEntity.status(201).body("Motorista cadastrado com sucesso");
    }


    @PreAuthorize("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #id")
    @PutMapping("atualizar/{id}")
    public Motorista atualizar(@PathVariable Long id, @Valid @RequestBody CadastrarMotoristaDTO dados) {
        return motoristaService.atualizar(id, dados);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #id")
    @PatchMapping("/desativar/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        motoristaService.desativar(id);
        return ResponseEntity.noContent().build();
    }

    // Trata tambem duplicidades causadas por dois cadastros simultaneos.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> tratarConflito(DataIntegrityViolationException erro) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", "Os dados conflitam com um registro ou uma restricao do banco"));
    }
}
