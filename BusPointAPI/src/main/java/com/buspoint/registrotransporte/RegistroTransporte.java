package com.buspoint.registrotransporte;

import com.buspoint.usuario.aluno.Aluno;
import com.buspoint.viagem.Viagem;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

// Registra a participação do aluno em uma viagem
@Entity
@Table(name = "registro_transporte")
@IdClass(RegistroTransporteId.class)
@Getter
@Setter
@NoArgsConstructor
public class RegistroTransporte {

    // Aluno que participou da viagem
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", nullable = false)
    private Aluno aluno;

    // Viagem realizada pelo aluno
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_viagem", nullable = false)
    private Viagem viagem;

    // Data e hora do registro
    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    // Justificativa do registro quando necessária
    @Column(name = "justificativa", length = 255)
    private String justificativa;

    // Tipo do registro
    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_registro", nullable = false, length = 30)
    private TipoRegistro tipoRegistro;

    // Status do registro
    @Column(name = "status", nullable = false)
    private Boolean status = true;
}