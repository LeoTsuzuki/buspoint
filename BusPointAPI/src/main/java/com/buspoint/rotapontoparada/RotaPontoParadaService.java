package com.buspoint.rotapontoparada;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import com.buspoint.pontoparada.PontoParada;
import com.buspoint.pontoparada.PontoParadaRepository;
import com.buspoint.rota.Rota;
import com.buspoint.rota.RotaRepository;
import com.buspoint.rotapontoparada.dto.RotaPontoParadaRequestDTO;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import com.buspoint.usuario.Usuario;
import com.buspoint.usuario.enums.LoginUsuario;
import com.buspoint.viagem.ViagemRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RotaPontoParadaService {

    private final RotaPontoParadaRepository rotaPontoParadaRepository;
    private final RotaRepository rotaRepository;
    private final PontoParadaRepository pontoParadaRepository;
    private final ViagemRepository viagemRepository;

    public RotaPontoParadaService(
            RotaPontoParadaRepository rotaPontoParadaRepository,
            RotaRepository rotaRepository,
            PontoParadaRepository pontoParadaRepository,
            ViagemRepository viagemRepository) {

        this.rotaPontoParadaRepository = rotaPontoParadaRepository;
        this.rotaRepository = rotaRepository;
        this.pontoParadaRepository = pontoParadaRepository;
        this.viagemRepository = viagemRepository;
    }

    // Motorista só altera os pontos de rotas em que tem viagem
    private void exigirPermissaoNaRota(Long idRota, Usuario usuario) {
        if (usuario.getLoginUsuario() == LoginUsuario.MOTORISTA
                && !viagemRepository.existsByRotaIdRotaAndMotoristaIdUsuario(
                        idRota, usuario.getIdUsuario())) {
            throw new AccessDeniedException("Você não tem viagens nesta rota.");
        }
    }

    @Transactional
    public RotaPontoParada adicionarPonto(
            Long idRota,
            RotaPontoParadaRequestDTO dto,
            Usuario usuario) {

        exigirPermissaoNaRota(idRota, usuario);

        Rota rota = rotaRepository.findById(idRota)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Rota não encontrada.")
                );

        PontoParada ponto = pontoParadaRepository.findById(dto.idPonto())
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Ponto de parada não encontrado.")
                );

        boolean pontoJaExiste =
                rotaPontoParadaRepository
                        .existsByRotaIdRotaAndPontoParadaIdPonto(
                                idRota,
                                dto.idPonto()
                        );

        if (pontoJaExiste) {
            throw new RegraNegocioException(
                    "Este ponto já pertence à rota."
            );
        }

        boolean ordemOcupada =
                rotaPontoParadaRepository
                        .existsByRotaIdRotaAndOrdem(
                                idRota,
                                dto.ordem()
                        );

        if (ordemOcupada) {
            throw new RegraNegocioException(
                    "Já existe um ponto nesta posição da rota."
            );
        }

        RotaPontoParada rotaPontoParada =
                new RotaPontoParada();

        rotaPontoParada.setRota(rota);
        rotaPontoParada.setPontoParada(ponto);
        rotaPontoParada.setOrdem(dto.ordem());

        return rotaPontoParadaRepository.save(
                rotaPontoParada
        );
    }

    @Transactional(readOnly = true)
    public List<RotaPontoParada> listarPontosDaRota(
            Long idRota) {

        if (!rotaRepository.existsById(idRota)) {
            throw new RecursoNaoEncontradoException(
                    "Rota não encontrada."
            );
        }

        return rotaPontoParadaRepository
                .findByRotaIdRotaOrderByOrdemAsc(idRota);
    }

    @Transactional
    public void removerPonto(
            Long idRota,
            Long idPonto,
            Usuario usuario) {

        exigirPermissaoNaRota(idRota, usuario);

        RotaPontoParadaId id =
                new RotaPontoParadaId(
                        idRota,
                        idPonto
                );

        RotaPontoParada associacao =
                rotaPontoParadaRepository
                        .findById(id)
                        .orElseThrow(() ->
                                new RegraNegocioException(
                                        "O ponto não pertence a esta rota."
                                )
                        );

        rotaPontoParadaRepository.delete(associacao);
    }
}
