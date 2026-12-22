package com.buspoint.rota;

import com.buspoint.exception.RecursoNaoEncontradoException;

import com.buspoint.rota.dto.RotaRequestDTO;
import com.buspoint.rota.dto.RotaResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RotaService {

    private final RotaRepository rotaRepository;

    public RotaService(RotaRepository rotaRepository) {
        this.rotaRepository = rotaRepository;
    }

    @Transactional
    public RotaResponseDTO cadastrar(RotaRequestDTO dto) {

        Rota rota = new Rota();

        rota.setNomeRota(dto.nomeRota());
        rota.setHorarioInicio(dto.horarioInicio());
        rota.setHorarioFim(dto.horarioFim());
        rota.setTipo(dto.tipo());
        rota.setStatusRota(true);

        Rota rotaSalva = rotaRepository.save(rota);

        return RotaResponseDTO.fromEntity(rotaSalva);
    }

    @Transactional(readOnly = true)
    public List<RotaResponseDTO> listarTodas() {

        return rotaRepository.findAll()
                .stream()
                .map(RotaResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RotaResponseDTO> listarAtivas() {

        return rotaRepository.findByStatusRotaTrue()
                .stream()
                .map(RotaResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public RotaResponseDTO buscarPorId(Long id) {

        Rota rota = rotaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Rota não encontrada")
                );

        return RotaResponseDTO.fromEntity(rota);
    }

    @Transactional
    public RotaResponseDTO atualizar(Long id, RotaRequestDTO dto) {

        Rota rota = rotaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Rota não encontrada")
                );

        rota.setNomeRota(dto.nomeRota());
        rota.setHorarioInicio(dto.horarioInicio());
        rota.setHorarioFim(dto.horarioFim());
        rota.setTipo(dto.tipo());

        return RotaResponseDTO.fromEntity(
                rotaRepository.save(rota)
        );
    }

    @Transactional
    public void desativar(Long id) {

        Rota rota = rotaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Rota não encontrada")
                );

        rota.setStatusRota(false);

        rotaRepository.save(rota);
    }

    @Transactional
    public void ativar(Long id) {
        Rota rota = rotaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Rota não encontrada"));
        rota.setStatusRota(true);
        rotaRepository.save(rota);
        }
}
