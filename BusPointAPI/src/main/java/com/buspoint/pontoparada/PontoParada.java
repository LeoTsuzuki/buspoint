package com.buspoint.pontoparada;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "ponto_parada")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PontoParada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ponto")
    private Long idPonto;

    @NotBlank 
    @NotNull 
    @Column(name = "nome_ponto", nullable = false, length = 100)
    private String nomePonto;

    @NotBlank 
    @NotNull 
    @Column(name = "endereco", nullable = false, length = 255)
    private String endereco;

    @NotNull 
    @Column(name = "latitude", nullable = false)
    private Double latitude;

    @NotNull 
    @Column(name = "longitude", nullable = false)
    private Double longitude;
}