package com.buspoint.usuario.administrador;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buspoint.usuario.enums.StatusUsuario;

@RestController
@RequestMapping("/api/administradores")
public class AdministradorController {

    private final AdministradorService service;

    public AdministradorController(AdministradorService service) {
        this.service = service;
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')") // <- A mágica da segurança acontece aqui
    @GetMapping ("/listar")
    public List<Administrador> buscarTodos() {
        return service.buscarTodos();
    }
    
    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @GetMapping("listarPorId/{id}")
    public Administrador buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping ("/cadastrar")
    public ResponseEntity<Administrador> cadastrar(@Valid @RequestBody CadastrarAdminDTO dados) {
        Administrador cadastrado = service.cadastrar(dados);
        return ResponseEntity.created(URI.create("/api/administradores/" + cadastrado.getIdUsuario()))
                .body(cadastrado);
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
    @PutMapping("atualizar/{id}")
    public Administrador atualizar(@PathVariable Long id, @Valid @RequestBody CadastrarAdminDTO dados) {
        return service.atualizar(id, dados);
    }

    @PreAuthorize ("hasRole('ADMINISTRADOR')")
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

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping("/alterar-status/{id}") // <- A mágica da segurança acontece aqui
    public ResponseEntity<Void> alterarStatus(@PathVariable Long id, @RequestParam StatusUsuario statusDto) {
        service.alterarStatusUsuario(id, statusDto);

        return ResponseEntity.ok().build(); //Retorna 204 No Content (sucesso sem corpo)
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PatchMapping("/resetar-senha/{id}")
    public ResponseEntity<ResetarSenhaResponseDTO> resetarSenha(@PathVariable Long id) {
        return ResponseEntity.ok(service.resetarSenhaUsuario(id));
    }
}
