package com.buspoint.usuario.aluno;

import com.buspoint.usuario.Usuario;
import com.buspoint.usuario.enums.LoginUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "aluno")
@PrimaryKeyJoinColumn(name = "id_usuario")
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public class Aluno extends Usuario {

    @NotNull
    @Column(name = "numero_matricula", nullable = false, unique = true)
    private Integer matricula;

    @NotBlank
    @Size(max = 50)
    @Column(name = "periodo", nullable = false, length = 50)
    private String periodo;

    @Override 
    public LoginUsuario getLoginUsuario () {
        return LoginUsuario.ALUNO;
    }

    /**
     * @return String return the periodo
     */
    public String getPeriodo() {
        return periodo;
    }

    /**
     * @param periodo the periodo to set
     */
    public void setPeriodo(String periodo) {
        this.periodo = periodo;
    }


}

