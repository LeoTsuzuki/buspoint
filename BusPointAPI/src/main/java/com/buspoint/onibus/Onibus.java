package com.buspoint.onibus;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "onibus")
@Getter
@Setter
@NoArgsConstructor
public class Onibus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_onibus")
    private Long idOnibus;

    @NotBlank(message = "A placa do ônibus é obrigatória")
    @Size(max = 10)
    @Column(name = "placa_onibus", nullable = false, unique = true, length = 10)
    private String placaOnibus;

    @NotNull(message = "A capacidade do ônibus é obrigatória")
    @Min(value = 1, message = "A capacidade deve ser maior que zero")
    @Column(name = "capacidade_onibus", nullable = false)
    private Integer capacidadeOnibus;

    @Column(name = "status_onibus", nullable = false)
    private Boolean statusOnibus = true;
}