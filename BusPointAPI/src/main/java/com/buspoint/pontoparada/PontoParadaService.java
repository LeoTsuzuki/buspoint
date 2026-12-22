package com.buspoint.pontoparada;

import com.buspoint.exception.RecursoNaoEncontradoException;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PontoParadaService {

    private final PontoParadaRepository pontoParadaRepository;

    public PontoParadaService(PontoParadaRepository pontoParadaRepository) {
        this.pontoParadaRepository = pontoParadaRepository;
    }

    public PontoParada cadastrar(PontoParada pontoParada) {
        return pontoParadaRepository.save(pontoParada);
    }

    public List<PontoParada> listarTodos() {
        return pontoParadaRepository.findAll();
    }

    public PontoParada buscarPorId(Long id) {
        return pontoParadaRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException("Ponto de parada não encontrado."));
    }

    public PontoParada atualizar(Long id, PontoParada dados) {

        PontoParada pontoParada = buscarPorId(id);

        pontoParada.setNomePonto(dados.getNomePonto());
        pontoParada.setEndereco(dados.getEndereco());
        pontoParada.setLatitude(dados.getLatitude());
        pontoParada.setLongitude(dados.getLongitude());

        return pontoParadaRepository.save(pontoParada);
    }

    public void excluir(Long id) {

        PontoParada pontoParada = buscarPorId(id);

        pontoParadaRepository.delete(pontoParada);
    }
}
