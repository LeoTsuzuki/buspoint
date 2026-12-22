package com.buspoint.matricula;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import com.buspoint.matricula.dto.MatriculaRequestDTO;
import com.buspoint.matricula.dto.MatriculaResponseDTO;
import com.buspoint.rota.Rota;
import com.buspoint.rota.RotaRepository;
import com.buspoint.usuario.aluno.Aluno;
import com.buspoint.usuario.aluno.AlunoRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import com.buspoint.usuario.Usuario;
import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.viagem.ViagemRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final RotaRepository rotaRepository;
    private final ViagemRepository viagemRepository;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            AlunoRepository alunoRepository,
            RotaRepository rotaRepository,
            ViagemRepository viagemRepository) {

        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.rotaRepository = rotaRepository;
        this.viagemRepository = viagemRepository;
    }

    //cadastra um aluno a uma rota
    @Transactional
    public MatriculaResponseDTO cadastrar(MatriculaRequestDTO dto) {

        // Busca o aluno informado
        Aluno aluno = alunoRepository
                .findById(dto.idAluno())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Aluno não encontrado.")
                );

        // Busca a rota informada
        Rota rota = rotaRepository
                .findById(dto.idRota())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Rota não encontrada.")
                );
        
        if (Boolean.FALSE.equals(rota.getStatusRota())) {
            throw new RegraNegocioException("Esta rota está inativa.");
        }

        // Busca as matrículas ativas do aluno
        List<Matricula> matriculasAtivas = matriculaRepository
        .findByAlunoIdUsuario(dto.idAluno());

        // Verifica conflito de horário
        for (Matricula matricula : matriculasAtivas) {

                Rota rotaAtual = matricula.getRota();

                boolean possuiConflito =
                rota.getHorarioInicio()
                        .isBefore(rotaAtual.getHorarioFim())
                        &&
                        rota.getHorarioFim().isAfter(rotaAtual.getHorarioInicio());

                if (possuiConflito) {
                        throw new RegraNegocioException(
                        "O aluno já possui uma rota ativa neste horário."
                        );
                }
        }

        // Verifica se essa matrícula já existe
        boolean jaExiste = matriculaRepository
                .existsByAlunoIdUsuarioAndRotaIdRota(
                        dto.idAluno(),
                        dto.idRota()
                );

        if (jaExiste) {
            throw new RegraNegocioException(
                    "O aluno já possui matrícula nesta rota."
            );
        }

        //cria a matricula
        Matricula matricula = new Matricula();

        matricula.setAluno(aluno);
        matricula.setRota(rota);

        // pega automaticamente a data atual
        matricula.setDataMatricula(LocalDate.now());

        // Salva no banco
        Matricula salva = matriculaRepository.save(matricula);

        // Converte a entidade para DTO
        return MatriculaResponseDTO.fromEntity(salva);
    }

    //lista todas as matriculas
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarTodas() {

        return matriculaRepository
                .findAll()
                .stream()
                .map(MatriculaResponseDTO::fromEntity)
                .toList();
    }

    //busca por ID
    @Transactional(readOnly = true)
    public MatriculaResponseDTO buscarPorId(Long idMatricula) {

        Matricula matricula = matriculaRepository
                .findById(idMatricula)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Matrícula não encontrada.")
                );

        return MatriculaResponseDTO.fromEntity(matricula);
    }

    //lista todas as matriculas por aluno
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarPorAluno(Long idAluno) {

        return matriculaRepository
                .findByAlunoIdUsuario(idAluno)
                .stream()
                .map(MatriculaResponseDTO::fromEntity)
                .toList();
    }

    //lista as matriculas de uma rota
    @Transactional(readOnly = true)
    public List<MatriculaResponseDTO> listarPorRota(Long idRota, Usuario usuario) {

        // Motorista só enxerga os alunos de rotas em que tem viagem
        if (usuario.getLoginUsuario() == LoginUsuario.MOTORISTA
                && !viagemRepository.existsByRotaIdRotaAndMotoristaIdUsuario(
                        idRota, usuario.getIdUsuario())) {
            throw new AccessDeniedException("Você não tem viagens nesta rota.");
        }

        return matriculaRepository
                .findByRotaIdRota(idRota)
                .stream()
                .map(MatriculaResponseDTO::fromEntity)
                .toList();
    }

    @Transactional
    public void remover(Long idMatricula, Usuario usuario) {
        Matricula matricula = matriculaRepository
                .findById(idMatricula)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Matrícula não encontrada.")
                );

        // Aluno só pode desvincular a própria matrícula
        if (usuario.getLoginUsuario() == LoginUsuario.ALUNO
                && !matricula.getAluno().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new AccessDeniedException("Esta matrícula pertence a outro aluno.");
        }

        matriculaRepository.delete(matricula);
    }
}
