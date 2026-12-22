package com.buspoint.registrotransporte;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import com.buspoint.registrotransporte.dto.RegistroTransporteRequestDTO;
import com.buspoint.registrotransporte.dto.RegistroTransporteResponseDTO;
import com.buspoint.usuario.aluno.Aluno;
import com.buspoint.usuario.aluno.AlunoRepository;
import com.buspoint.viagem.Viagem;
import com.buspoint.viagem.ViagemRepository;
import com.buspoint.matricula.MatriculaRepository;
import com.buspoint.viagem.StatusViagem;
import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.usuario.enums.StatusUsuario;
import com.buspoint.usuario.Usuario;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RegistroTransporteService {

    private final RegistroTransporteRepository registroTransporteRepository;
    private final AlunoRepository alunoRepository;
    private final ViagemRepository viagemRepository;
    private final MatriculaRepository matriculaRepository;

    public RegistroTransporteService(
        RegistroTransporteRepository registroTransporteRepository,
        AlunoRepository alunoRepository,
        ViagemRepository viagemRepository,
        MatriculaRepository matriculaRepository) {

                this.registroTransporteRepository = registroTransporteRepository;
                this.alunoRepository = alunoRepository;
                this.viagemRepository = viagemRepository;
                this.matriculaRepository = matriculaRepository;
        }

    // Cadastra um registro de transporte
    @Transactional
    public RegistroTransporteResponseDTO cadastrar(
        RegistroTransporteRequestDTO dto, Usuario usuario) {

    // Busca o aluno
    Aluno aluno = alunoRepository
            .findById(dto.idAluno())
            .orElseThrow(() ->
                    new RecursoNaoEncontradoException("Aluno não encontrado")
            );

    // Busca a viagem
    Viagem viagem = viagemRepository
            .findById(dto.idViagem())
            .orElseThrow(() ->
                    new RecursoNaoEncontradoException("Viagem não encontrada")
            );
        if (usuario != null && usuario.getLoginUsuario() == LoginUsuario.ALUNO) {
                if (!usuario.getIdUsuario().equals(dto.idAluno())) {
                        throw new RegraNegocioException("Você só pode registrar o seu próprio embarque.");
                }
                if (dto.tipoRegistro() == TipoRegistro.EMBARQUE && viagem.getIniciadaEm() != null
                        && LocalDateTime.now().isAfter(viagem.getIniciadaEm().plusMinutes(10))) {
                        throw new RegraNegocioException("O prazo de 10 minutos para embarcar terminou. Fale com o motorista.");
                }
        }

        

    // Verifica se a viagem está em andamento
    if (viagem.getStatus() != StatusViagem.EM_ANDAMENTO) {
        throw new RegraNegocioException(
                "A viagem precisa estar em andamento"
        );
    }

   // O aluno precisa estar ativo
        if (aluno.getStatusUsuario() != StatusUsuario.ATIVO) {
                throw new RegraNegocioException("O aluno não está ativo");
        }
        
        // E precisa ter matrícula na rota da viagem
        boolean possuiMatricula = matriculaRepository
                .existsByAlunoIdUsuarioAndRotaIdRota(
                        dto.idAluno(),
                        viagem.getRota().getIdRota()
                );
        
        if (!possuiMatricula) {
                throw new RegraNegocioException("O aluno não possui matrícula nesta rota");
        }

    // Verifica se o registro já existe
    boolean jaExiste = registroTransporteRepository
            .existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistroAndStatusTrue(
                    dto.idAluno(),
                    dto.idViagem(),
                    dto.tipoRegistro()
            );

    if (jaExiste) {
        throw new RegraNegocioException(
                "Este registro de transporte já existe"
        );
    }

    // Valida o embarque
    if (dto.tipoRegistro() == TipoRegistro.EMBARQUE) {

        // Verifica se o aluno está embarcado em outra viagem
        boolean embarcadoEmOutraViagem =
                estaEmbarcadoEmOutraViagem(
                        dto.idAluno(),
                        dto.idViagem()
                );

        if (embarcadoEmOutraViagem) {
            throw new RegraNegocioException(
                    "O aluno já está embarcado em outra viagem"
            );
        }

        long embarques = registroTransporteRepository
                .countByViagemIdViagemAndTipoRegistroAndStatusTrue(
                        dto.idViagem(),
                        TipoRegistro.EMBARQUE
                );

        long desembarques = registroTransporteRepository
                .countByViagemIdViagemAndTipoRegistroAndStatusTrue(
                        dto.idViagem(),
                        TipoRegistro.DESEMBARQUE
                );

        long alunosABordo = embarques - desembarques;

        int capacidade = viagem
                .getOnibus()
                .getCapacidadeOnibus();

        // Verifica a capacidade do ônibus
        if (alunosABordo >= capacidade) {
            throw new RegraNegocioException(
                    "O ônibus atingiu sua capacidade máxima"
            );
        }
    }

    // Valida o desembarque
    if (dto.tipoRegistro() == TipoRegistro.DESEMBARQUE) {

        boolean possuiEmbarque = registroTransporteRepository
                .existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistroAndStatusTrue(
                        dto.idAluno(),
                        dto.idViagem(),
                        TipoRegistro.EMBARQUE
                );

        if (!possuiEmbarque) {
            throw new RegraNegocioException(
                    "O desembarque não pode ser registrado sem um embarque"
            );
        }
    }

        // Cria o registro
        RegistroTransporte registro = new RegistroTransporte();

        registro.setAluno(aluno);
        registro.setViagem(viagem);
        registro.setTipoRegistro(dto.tipoRegistro());
        registro.setDataHora(LocalDateTime.now());
        registro.setJustificativa(dto.justificativa());
        registro.setStatus(true);

        RegistroTransporte salvo =
                registroTransporteRepository.save(registro);

        return RegistroTransporteResponseDTO.fromEntity(salvo);
    }

    // Verifica se o aluno está embarcado em outra viagem
    private boolean estaEmbarcadoEmOutraViagem(
            Long idAluno,
            Long idViagemAtual) {

        List<RegistroTransporte> embarques =
                registroTransporteRepository
                        .findByAlunoIdUsuarioAndTipoRegistroAndStatusTrue(
                                idAluno,
                                TipoRegistro.EMBARQUE
                        );

        for (RegistroTransporte embarque : embarques) {

            Long idViagem = embarque
                    .getViagem()
                    .getIdViagem();

            // Ignora a viagem atual
            if (idViagem.equals(idViagemAtual)) {
                continue;
            }

            boolean possuiDesembarque =
                    registroTransporteRepository
                            .existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistroAndStatusTrue(
                                    idAluno,
                                    idViagem,
                                    TipoRegistro.DESEMBARQUE
                            );

            if (!possuiDesembarque) {
                return true;
            }
        }

        return false;
    }

    // Invalida um registro feito por engano
    @Transactional
    public RegistroTransporteResponseDTO invalidar(
            Long idAluno,
            Long idViagem,
            TipoRegistro tipoRegistro,
            String justificativa) {

        RegistroTransporteId id = new RegistroTransporteId(
                idAluno,
                idViagem,
                tipoRegistro
        );

        RegistroTransporte registro = registroTransporteRepository
                .findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Registro de transporte não encontrado")
                );

        if (!registro.getStatus()) {
            throw new RegraNegocioException(
                    "O registro de transporte já está invalidado"
            );
        }

        // Impede desembarque ativo sem embarque ativo
        if (tipoRegistro == TipoRegistro.EMBARQUE) {
            boolean possuiDesembarque = registroTransporteRepository
                    .existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistroAndStatusTrue(
                            idAluno,
                            idViagem,
                            TipoRegistro.DESEMBARQUE
                    );

            if (possuiDesembarque) {
                throw new RegraNegocioException(
                        "Invalide o desembarque antes de invalidar o embarque"
                );
            }
        }

        registro.setStatus(false);
        registro.setJustificativa(justificativa);

        RegistroTransporte salvo =
                registroTransporteRepository.save(registro);

        return RegistroTransporteResponseDTO.fromEntity(salvo);
    }

    // Lista todos os registros
    @Transactional(readOnly = true)
    public List<RegistroTransporteResponseDTO> listarTodos() {

        return registroTransporteRepository
                .findAll()
                .stream()
                .map(RegistroTransporteResponseDTO::fromEntity)
                .toList();
    }

    // Lista os registros de um aluno
    @Transactional(readOnly = true)
    public List<RegistroTransporteResponseDTO> listarPorAluno(
            Long idAluno) {

        return registroTransporteRepository
                .findByAlunoIdUsuario(idAluno)
                .stream()
                .map(RegistroTransporteResponseDTO::fromEntity)
                .toList();
    }

    // Lista os registros de uma viagem
    @Transactional(readOnly = true)
    public List<RegistroTransporteResponseDTO> listarPorViagem(
            Long idViagem) {

        return registroTransporteRepository
                .findByViagemIdViagem(idViagem)
                .stream()
                .map(RegistroTransporteResponseDTO::fromEntity)
                .toList();
    }
}
