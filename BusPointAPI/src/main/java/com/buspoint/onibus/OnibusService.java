package com.buspoint.onibus;

import com.buspoint.exception.RecursoNaoEncontradoException;
import com.buspoint.exception.RegraNegocioException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OnibusService {

    private final OnibusRepository onibusRepository;

    public OnibusService(OnibusRepository onibusRepository) {
        this.onibusRepository = onibusRepository;
    }

    @Transactional
    public Onibus cadastrar(Onibus onibus) {

        String placa = onibus.getPlacaOnibus()
                .trim()
                .toUpperCase();

        if (onibusRepository.existsByPlacaOnibus(placa)) {
            throw new RegraNegocioException(
                    "Já existe um ônibus cadastrado com essa placa."
            );
        }

        onibus.setIdOnibus(null);
        onibus.setPlacaOnibus(placa);
        onibus.setStatusOnibus(true);

        return onibusRepository.save(onibus);
    }

    @Transactional(readOnly = true)
    public List<Onibus> listarTodos() {
        return onibusRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Onibus> listarAtivos() {
        return onibusRepository.findByStatusOnibusTrue();
    }

    @Transactional(readOnly = true)
    public Onibus buscarPorId(Long id) {
        return onibusRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Ônibus não encontrado.")
                );
    }

    @Transactional
    public Onibus atualizar(Long id, Onibus dados) {

        Onibus onibus = buscarPorId(id);

        String novaPlaca = dados.getPlacaOnibus()
                .trim()
                .toUpperCase();

        if (!onibus.getPlacaOnibus().equalsIgnoreCase(novaPlaca)
                && onibusRepository.existsByPlacaOnibus(novaPlaca)) {

            throw new RegraNegocioException(
                    "Já existe um ônibus cadastrado com essa placa."
            );
        }

        onibus.setPlacaOnibus(novaPlaca);
        onibus.setCapacidadeOnibus(dados.getCapacidadeOnibus());

        return onibusRepository.save(onibus);
    }

    @Transactional
    public void desativar(Long id) {

        Onibus onibus = buscarPorId(id);

        onibus.setStatusOnibus(false);

        onibusRepository.save(onibus);
    }

    @Transactional
    public void ativar(Long id) {

        Onibus onibus = buscarPorId(id);

        onibus.setStatusOnibus(true);

        onibusRepository.save(onibus);
    }
}
