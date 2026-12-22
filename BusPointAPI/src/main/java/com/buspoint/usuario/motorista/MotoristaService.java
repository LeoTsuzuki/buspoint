package com.buspoint.usuario.motorista;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;
import java.util.List;
import com.buspoint.usuario.UsuarioRepository;
import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.usuario.enums.StatusUsuario;
import com.buspoint.usuario.motorista.dto.CadastrarMotoristaDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MotoristaService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final MotoristaRepository motoristaRepository;

    public MotoristaService (MotoristaRepository motoristaRepository,
                            UsuarioRepository usuarioRepository, 
                            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.motoristaRepository = motoristaRepository;
    }

    public List<Motorista> buscarTodos() {
        return motoristaRepository.findAll();
    }


    public Motorista buscarPorId(Long id) {
        return motoristaRepository.findById(id).orElseThrow(() ->
                new RecursoNaoEncontradoException("Usuario nao encontrado"));
    }

    @Transactional
    public void registrar(CadastrarMotoristaDTO dados) {

        if (dados.getSenha() == null || dados.getSenha().isBlank()) {
            throw new RegraNegocioException("A senha é obrigatória.");
        }

        if (usuarioRepository.findByEmailUsuario(dados.getEmail()).isPresent()) {
            throw new RegraNegocioException("Este e-mail já está em uso.");
        }
        
        if (motoristaRepository.existsByNumeroCnh(dados.getNumeroCnh())) {
            throw new RegraNegocioException("CNH já cadastrada.");
        }

        // 3. Conversão do DTO para a Entidade e aplicação das travas de segurança
        Motorista cadastroMotorista = new Motorista();

        cadastroMotorista.setNomeUsuario(dados.getNome());
        cadastroMotorista.setEmailUsuario(dados.getEmail());
        cadastroMotorista.setTelefoneUsuario(dados.getTelefone());
        cadastroMotorista.setSenhaUsuario(passwordEncoder.encode(dados.getSenha()));
        cadastroMotorista.setNumeroCnh(dados.getNumeroCnh());
        cadastroMotorista.setValidadeCnh(dados.getValidadeCnh());
        cadastroMotorista.setCategoriaCnh(dados.getCategoriaCnh());

        // Travas do sistema
        cadastroMotorista.setStatusUsuario(StatusUsuario.PENDENTE);
        cadastroMotorista.setLoginUsuario(LoginUsuario.MOTORISTA);

        // 4. Salva no banco
        motoristaRepository.save(cadastroMotorista);
    }


    @Transactional
    public Motorista atualizar(Long id, CadastrarMotoristaDTO dados) {
        Motorista existente = buscarPorId(id);

        if (dados.getSenha() != null) {
            throw new RegraNegocioException("A edicao cadastral não altera senhas. Omita senha");
        }
        validarDuplicidade(dados, id);
        // Alteramos somente os campos cadastrais permitidos.
        existente.setCategoriaCnh(dados.getCategoriaCnh());
        existente.setNomeUsuario(dados.getNome());
        existente.setEmailUsuario(dados.getEmail());
        existente.setTelefoneUsuario(dados.getTelefone());
        existente.setNumeroCnh(dados.getNumeroCnh());
        existente.setValidadeCnh(dados.getValidadeCnh());
        return motoristaRepository.saveAndFlush(existente);
    }

    @Transactional
    public void desativar(Long id) {
        Motorista existente = buscarPorId(id);
        existente.setStatusUsuario(StatusUsuario.INATIVO);
        motoristaRepository.saveAndFlush(existente);
    }

    private void validarDuplicidade(CadastrarMotoristaDTO dados, Long id) {
        boolean emailEmUso;
        
        if (id == null) {
            emailEmUso = usuarioRepository.existsByEmailUsuario(dados.getEmail());
        } else {
            // Na edicao, o proprio usuario pode manter seu email e login.
            emailEmUso = usuarioRepository.existsByEmailUsuarioAndIdUsuarioNot(dados.getEmail(), id);
        }
        if (emailEmUso) {
            throw new RegraNegocioException("Email ja cadastrado");
        }
        boolean identificadorEmUso = id == null
                ? motoristaRepository.existsByNumeroCnh(dados.getNumeroCnh())
                : motoristaRepository.existsByNumeroCnhAndIdUsuarioNot(dados.getNumeroCnh(), id);
        if (identificadorEmUso) {
            throw new RegraNegocioException("NumeroCnh ja cadastrado");
        }
    }
}
