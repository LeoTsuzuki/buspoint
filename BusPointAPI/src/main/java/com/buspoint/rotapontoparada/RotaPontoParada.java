package com.buspoint.rotapontoparada;

import com.buspoint.pontoparada.PontoParada;
import com.buspoint.rota.Rota;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


//Representa a ligação entre uma rota e um ponto de parada.
@Entity
@Table(
    name = "rota_ponto_parada",
    uniqueConstraints = {
        // Dentro da mesma rota não podem existir
        // dois pontos ocupando a mesma ordem.
        @UniqueConstraint(
            name = "uk_rota_ponto_ordem",
            columnNames = {"id_rota", "ordem"}
        )
    }
)
@IdClass(RotaPontoParadaId.class)
@Getter
@Setter
@NoArgsConstructor
public class RotaPontoParada {

    
    //A rota faz parte da chave primária composta.
     
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rota", nullable = false)
    private Rota rota;

    //O ponto também faz parte da chave primária composta.
     
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ponto", nullable = false)
    private PontoParada pontoParada;

    
    //Define a posição do ponto dentro da rota.
     
    @Column(name = "ordem", nullable = false)
    private Integer ordem;
}