package com.buspoint.rotapontoparada.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/*
 Define os dados que o frontend/mobile precisa enviar
 para adicionar um ponto a uma rota.
 O id da rota não precisa estar aqui,
 pois ele será recebido pela URL.
 */
public record RotaPontoParadaRequestDTO(

        // Identifica qual ponto será adicionado.
        @NotNull(message = "O ponto de parada é obrigatório")
        Long idPonto,

        // Define a posição do ponto dentro da rota.
        @NotNull(message = "A ordem é obrigatória")
        @Min(
            value = 1,
            message = "A ordem deve iniciar em 1"
        )
        Integer ordem

) {
}