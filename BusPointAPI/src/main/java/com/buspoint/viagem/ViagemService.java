package com.buspoint.viagem;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import com.buspoint.onibus.Onibus;
import com.buspoint.onibus.OnibusRepository;
import com.buspoint.rota.Rota;
import com.buspoint.rota.RotaRepository;
import com.buspoint.usuario.motorista.Motorista;
import com.buspoint.usuario.motorista.MotoristaRepository;
import com.buspoint.viagem.dto.ViagemRequestDTO;
import com.buspoint.viagem.dto.ViagemResponseDTO;
import com.buspoint.registrotransporte.RegistroTransporte;
import com.buspoint.registrotransporte.RegistroTransporteRepository;
import com.buspoint.registrotransporte.TipoRegistro;
import com.buspoint.matricula.Matricula;
import com.buspoint.matricula.MatriculaRepository;
import com.buspoint.usuario.Usuario;
import com.buspoint.usuario.enums.LoginUsuario;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class ViagemService {

    private final ViagemRepository viagemRepository;
    private final RotaRepository rotaRepository;
    private final MotoristaRepository motoristaRepository;
    private final OnibusRepository onibusRepository;
    private final RegistroTransporteRepository registroTransporteRepository;
    private final MatriculaRepository matriculaRepository;

    // Minutos após o horário de início em que a viagem ainda pode ser iniciada
    @Value("${buspoint.viagem.tolerancia-inicio-minutos:60}")
    private long toleranciaInicioMinutos;

    // instanciando os repositorys que serão usados
    public ViagemService(
            ViagemRepository viagemRepository,
            RotaRepository rotaRepository,
            MotoristaRepository motoristaRepository,
            OnibusRepository onibusRepository,
            RegistroTransporteRepository registroTransporteRepository,
            MatriculaRepository matriculaRepository) {

        this.viagemRepository = viagemRepository;
        this.rotaRepository = rotaRepository;
        this.motoristaRepository = motoristaRepository;
        this.onibusRepository = onibusRepository;
        this.registroTransporteRepository = registroTransporteRepository;
        this.matriculaRepository = matriculaRepository;
    }

    
    @Transactional
    public ViagemResponseDTO cadastrar(ViagemRequestDTO dto) {

        // Busca a rota
        Rota rota = rotaRepository
                .findById(dto.idRota())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Rota não encontrada.")
                );

        // Busca o motorista
        Motorista motorista = motoristaRepository
                .findById(dto.idMotorista())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Motorista não encontrado.")
                );

        // Busca o onibus informado
        Onibus onibus = onibusRepository
                .findById(dto.idOnibus())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Ônibus não encontrado.")
                );

        //cria a viagem
        Viagem viagem = new Viagem();

        viagem.setDataViagem(dto.dataViagem());
        viagem.setHoraInicio(dto.horaInicio());

        viagem.setRota(rota);
        viagem.setMotorista(motorista);
        viagem.setOnibus(onibus);

        //esse set faz com que toda viagem começa como pendente
        viagem.setStatus(StatusViagem.PENDENTE);

        // Salva a viagem no banco
        Viagem salva = viagemRepository.save(viagem);

        // Converte a entidade salva para o DTO de resposta
        return ViagemResponseDTO.fromEntity(salva);
    }

    //lista as viagens cadastradas
    @Transactional(readOnly = true)
    public List<ViagemResponseDTO> listarTodas() {

        return viagemRepository
                .findAll()
                .stream()
                .map(ViagemResponseDTO::fromEntity)
                .toList();
    }

    // Viagens "do usuário logado":
    //  - MOTORISTA: as viagens em que ele é o motorista;
    //  - ALUNO: as viagens das rotas em que ele está matriculado;
    //  - ADMINISTRADOR: todas.
    @Transactional(readOnly = true)
    public List<ViagemResponseDTO> listarMinhas(Usuario usuario) {

        List<Viagem> viagens;

        if (usuario.getLoginUsuario() == LoginUsuario.MOTORISTA) {
            viagens = viagemRepository.findByMotoristaIdUsuario(usuario.getIdUsuario());
        } else if (usuario.getLoginUsuario() == LoginUsuario.ALUNO) {
            List<Long> idsRota = matriculaRepository
                    .findByAlunoIdUsuario(usuario.getIdUsuario())
                    .stream()
                    .map(Matricula::getRota)
                    .map(Rota::getIdRota)
                    .toList();

            viagens = idsRota.isEmpty()
                    ? List.of()
                    : viagemRepository.findByRotaIdRotaIn(idsRota);
        } else {
            viagens = viagemRepository.findAll();
        }

        return viagens.stream().map(ViagemResponseDTO::fromEntity).toList();
    }

    //busca a viagem pelo ID
    @Transactional(readOnly = true)
    public ViagemResponseDTO buscarPorId(Long idViagem) {

        Viagem viagem = viagemRepository
                .findById(idViagem)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Viagem não encontrada.")
                );

        return ViagemResponseDTO.fromEntity(viagem);
    }

    //inicia a viagem
    @Transactional
    public ViagemResponseDTO iniciarViagem(Long idViagem, Usuario usuario) {

        // Busca a viagem pelo ID
        Viagem viagem = viagemRepository
                .findById(idViagem)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Viagem não encontrada.")
                );

        // Só o motorista responsável pela viagem pode iniciá-la
        exigirMotoristaDaViagem(viagem, usuario);

        // Verifica se a viagem está pendente.
        if (viagem.getStatus() != StatusViagem.PENDENTE) {
            throw new RegraNegocioException(
                    "Apenas viagens pendentes podem ser iniciadas."
            );
        }

        // Verifica se a viagem está agendada para hoje
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        if (!viagem.getDataViagem().equals(hoje)) {
        throw new RegraNegocioException(viagem.getDataViagem().isAfter(hoje)
                ? "Esta viagem está agendada para " + viagem.getDataViagem() + " e só pode ser iniciada no dia."
                : "A data desta viagem já passou.");
        }

        // Prazo: depois do horário previsto + tolerância, a viagem não pode mais ser iniciada
        LocalDateTime limiteInicio = LocalDateTime.of(viagem.getDataViagem(), viagem.getHoraInicio())
                .plusMinutes(toleranciaInicioMinutos);
        if (LocalDateTime.now(ZoneId.of("America/Sao_Paulo")).isAfter(limiteInicio)) {
            throw new RegraNegocioException(
                    "O prazo para iniciar esta viagem terminou. Ela será marcada como não realizada.");
        }

        viagem.setIniciadaEm(LocalDateTime.now(ZoneId.of("America/Sao_Paulo")));

        // Altera o estado da viagem para em andamento
        viagem.setStatus(StatusViagem.EM_ANDAMENTO);

        // Salva a alteração no banco
        Viagem salva = viagemRepository.save(viagem);

        // Retorna a viagem atualizada
        return ViagemResponseDTO.fromEntity(salva);
    }

    //finaliza a viagem(só pode ser finalizada se estiver em andamento)
    @Transactional
    public ViagemResponseDTO finalizarViagem(
            Long idViagem,
            String observacaoFinalizacao,
            Usuario usuario) {

        // Busca a viagem pelo ID
        Viagem viagem = viagemRepository
                .findById(idViagem)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Viagem não encontrada.")
                );

        // Só o motorista responsável pela viagem pode finalizá-la
        exigirMotoristaDaViagem(viagem, usuario);

        // Verifica se a viagem está em andamento
        if (viagem.getStatus() != StatusViagem.EM_ANDAMENTO) {
            throw new RegraNegocioException(
                    "Apenas viagens em andamento podem ser finalizadas."
            );
        }

        long embarques = registroTransporteRepository
                .countByViagemIdViagemAndTipoRegistroAndStatusTrue(
                        idViagem,
                        TipoRegistro.EMBARQUE
                );

        long desembarques = registroTransporteRepository
                .countByViagemIdViagemAndTipoRegistroAndStatusTrue(
                        idViagem,
                        TipoRegistro.DESEMBARQUE
                );

        long alunosABordo = embarques - desembarques;

        // Exige observação quando ainda existem alunos embarcados
        if (alunosABordo > 0
                && (observacaoFinalizacao == null
                || observacaoFinalizacao.isBlank())) {

            throw new RegraNegocioException(
                    "Informe uma observação para finalizar com alunos embarcados"
            );
        }

        List<RegistroTransporte> aBordo = registroTransporteRepository
        .findByViagemIdViagemAndTipoRegistroAndStatusTrue(idViagem, TipoRegistro.EMBARQUE)
        .stream()
        .filter(e -> !registroTransporteRepository
                .existsByAlunoIdUsuarioAndViagemIdViagemAndTipoRegistroAndStatusTrue(
                        e.getAluno().getIdUsuario(), idViagem, TipoRegistro.DESEMBARQUE))
        .toList();

        for (RegistroTransporte embarque : aBordo) {
        RegistroTransporte desembarque = new RegistroTransporte();
        desembarque.setAluno(embarque.getAluno());
        desembarque.setViagem(viagem);
        desembarque.setTipoRegistro(TipoRegistro.DESEMBARQUE);
        desembarque.setDataHora(LocalDateTime.now());
        desembarque.setJustificativa("Desembarque automático ao finalizar" + (observacaoFinalizacao == null || observacaoFinalizacao.isBlank() ? "" : ": " + observacaoFinalizacao));
        desembarque.setStatus(true);
        registroTransporteRepository.save(desembarque);
        }

        // Altera o status para finalizada
        viagem.setStatus(StatusViagem.FINALIZADA);
        viagem.setObservacaoFinalizacao(observacaoFinalizacao);

        // Registra o horario
        viagem.setHoraFim(LocalTime.now());

        // Salva
        Viagem salva = viagemRepository.save(viagem);

        // Converte a entidade para o DTO de resposta
        return ViagemResponseDTO.fromEntity(salva);
    }

    // Marca como NAO_REALIZADA as viagens pendentes que passaram do prazo de início
    @Transactional
    public int marcarViagensNaoRealizadas() {
        LocalDateTime limite = LocalDateTime.now(ZoneId.of("America/Sao_Paulo"))
                .minusMinutes(toleranciaInicioMinutos);
        return viagemRepository.marcarPendentesVencidas(
                StatusViagem.PENDENTE, StatusViagem.NAO_REALIZADA,
                limite.toLocalDate(), limite.toLocalTime());
    }

    // Exclui uma viagem pendente ou não realizada (ex.: agendamento feito por engano)
    @Transactional
    public void excluir(Long idViagem) {

        Viagem viagem = viagemRepository
                .findById(idViagem)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Viagem não encontrada.")
                );

        // Só viagens que não aconteceram (pendentes ou não realizadas) podem ser excluídas
        if (viagem.getStatus() != StatusViagem.PENDENTE
                && viagem.getStatus() != StatusViagem.NAO_REALIZADA) {
            throw new RegraNegocioException(
                    "Só é possível excluir viagens pendentes ou não realizadas. Esta viagem está "
                            + (viagem.getStatus() == StatusViagem.EM_ANDAMENTO
                                ? "em andamento."
                                : "finalizada.")
            );
        }

        // Proteção extra: uma viagem pendente não deveria ter registros de embarque
        if (!registroTransporteRepository.findByViagemIdViagem(idViagem).isEmpty()) {
            throw new RegraNegocioException(
                    "Esta viagem já possui registros de embarque e não pode ser excluída."
            );
        }

        viagemRepository.delete(viagem);
    }

    private void exigirMotoristaDaViagem(Viagem viagem, Usuario usuario) {
        if (usuario == null
                || !viagem.getMotorista().getIdUsuario().equals(usuario.getIdUsuario())) {
            throw new AccessDeniedException("Esta viagem pertence a outro motorista.");
        }
    }

    
}
