package com.buspoint.viagem;

import com.buspoint.usuario.motorista.Motorista;
import com.buspoint.onibus.Onibus;
import com.buspoint.rota.Rota;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "viagem")
@Getter
@Setter
@NoArgsConstructor
public class Viagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_viagem")
    private Long idViagem;

    // data que a viagem foi realizada
    @Column(name = "data_viagem", nullable = false)
    private LocalDate dataViagem;

    //hora de inicio
    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    //obs: pode ser null caso a viagem ainda não tenha sido terminada
    @Column(name = "hora_fim")
    private LocalTime horaFim;

    //armazena o status da viagem: em andamento,pendente,finalizada
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusViagem status = StatusViagem.PENDENTE;

    //armazena a data e hora que a viagem foi iniciada
    @Column(name = "iniciada_em")
    private LocalDateTime iniciadaEm;

    // Observação ao finalizar a viagem
    @Column(name = "observacao_finalizacao", length = 255)
    private String observacaoFinalizacao;

    //linkagem da rota a ser utilizada
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rota", nullable = false)
    private Rota rota;

    //linkando o motorista responsável pela viagem.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_motorista", nullable = false)
    private Motorista motorista;

    // linkando o onibus utilizado na viagem.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_onibus", nullable = false)
    private Onibus onibus;
}