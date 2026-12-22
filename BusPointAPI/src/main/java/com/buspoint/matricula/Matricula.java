package com.buspoint.matricula;

import com.buspoint.rota.Rota;
import com.buspoint.usuario.aluno.Aluno;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(
    name = "matricula",
    uniqueConstraints = {
        // Impede que o mesmo aluno seja matriculado
        // duas vezes na mesma rota.
        @UniqueConstraint(
            name = "uk_matricula_aluno_rota",
            columnNames = {"id_aluno", "id_rota"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Matricula {

   
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_matricula")
    private Long idMatricula;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_aluno", nullable = false)
    private Aluno aluno;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rota", nullable = false)
    private Rota rota;

    @Column(name = "data_matricula", nullable = false)
    private LocalDate dataMatricula;
}