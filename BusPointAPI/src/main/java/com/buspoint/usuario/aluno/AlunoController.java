package com.buspoint.usuario.aluno;

import java.net.URI;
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

import com.buspoint.usuario.aluno.dto.CadastrarAlunoDTO;

@RestController
@RequestMapping("/api/alunos")
public class AlunoController {

    private final AlunoService service;

    public AlunoController(AlunoService service) {
        this.service = service;
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping ("/listar")
    public List<Aluno> buscarTodos() {
        return service.buscarTodos();
    }

    @PreAuthorize("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #id")
    @GetMapping("listarPorId/{id}")
    public Aluno buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping ("/cadastrar")
    public ResponseEntity<? > cadastrar(@Valid @RequestBody CadastrarAlunoDTO dados) {
        service.cadastrar(dados);
        return ResponseEntity.status(201).body("Aluno cadastrado com sucesso");
    }

    @PreAuthorize("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #id")
    @PutMapping("atualizar/{id}")
    public Aluno atualizar(@PathVariable Long id, @Valid @RequestBody CadastrarAlunoDTO dados) {
        return service.atualizar(id, dados);
    }

    @PreAuthorize("hasRole('ADMINISTRADOR') or authentication.principal.idUsuario == #id")
    @PatchMapping("/desativar/{id}")
    public ResponseEntity<Void> desativar(@PathVariable Long id) {
        service.desativar(id);
        return ResponseEntity.noContent().build();
    }

    // Trata tambem duplicidades causadas por dois cadastros simultaneos.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> tratarConflito(DataIntegrityViolationException erro) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", "Os dados conflitam com um registro ou uma restricao do banco"));
    }
}
