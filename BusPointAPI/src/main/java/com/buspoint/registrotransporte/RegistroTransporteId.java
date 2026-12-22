package com.buspoint.registrotransporte;

import java.io.Serializable;
import java.util.Objects;

// Chave composta do registro de transporte
public class RegistroTransporteId implements Serializable {

    private Long aluno;
    private Long viagem;
    private TipoRegistro tipoRegistro;

    public RegistroTransporteId() {
    }

    public RegistroTransporteId(
            Long aluno,
            Long viagem,
            TipoRegistro tipoRegistro) {

        this.aluno = aluno;
        this.viagem = viagem;
        this.tipoRegistro = tipoRegistro;
    }

    public Long getAluno() {
        return aluno;
    }

    public void setAluno(Long aluno) {
        this.aluno = aluno;
    }

    public Long getViagem() {
        return viagem;
    }

    public void setViagem(Long viagem) {
        this.viagem = viagem;
    }

    public TipoRegistro getTipoRegistro() {
        return tipoRegistro;
    }

    public void setTipoRegistro(TipoRegistro tipoRegistro) {
        this.tipoRegistro = tipoRegistro;
    }

    // Compara duas chaves
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (!(o instanceof RegistroTransporteId that)) return false;

        return Objects.equals(aluno, that.aluno)
                && Objects.equals(viagem, that.viagem)
                && tipoRegistro == that.tipoRegistro;
    }

    // Gera o código da chave
    @Override
    public int hashCode() {
        return Objects.hash(aluno, viagem, tipoRegistro);
    }
}