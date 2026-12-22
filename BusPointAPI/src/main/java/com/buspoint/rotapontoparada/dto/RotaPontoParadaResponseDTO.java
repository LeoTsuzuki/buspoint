package com.buspoint.rotapontoparada.dto;

import com.buspoint.rotapontoparada.RotaPontoParada;

/*
 Define os dados que a API devolve para o frontend/mobile.
 Evita devolver diretamente toda a entidade RotaPontoParada
 com seus relacionamentos JPA.
 */
public record RotaPontoParadaResponseDTO(

        Long idPonto,
        String nomePonto,
        String endereco,
        Double latitude,
        Double longitude,
        Integer ordem

) {

    //Converte a entidade RotaPontoParada para o formato de resposta da API.
    public static RotaPontoParadaResponseDTO fromEntity(
            RotaPontoParada rotaPontoParada) {

        return new RotaPontoParadaResponseDTO(

                rotaPontoParada
                        .getPontoParada()
                        .getIdPonto(),

                rotaPontoParada
                        .getPontoParada()
                        .getNomePonto(),

                rotaPontoParada
                        .getPontoParada()
                        .getEndereco(),

                rotaPontoParada
                        .getPontoParada()
                        .getLatitude(),

                rotaPontoParada
                        .getPontoParada()
                        .getLongitude(),

                rotaPontoParada.getOrdem()
        );
    }
}