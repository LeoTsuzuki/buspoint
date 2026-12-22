package com.buspoint.rotapontoparada;

import java.io.Serializable;
import java.util.Objects;


 /* Representa a chave primária composta da tabela -> rota_ponto_parada.
 A chave é formada por: id_rota + id_ponto */

public class RotaPontoParadaId implements Serializable {

    private Long rota;
    private Long pontoParada;

    public RotaPontoParadaId() {
    }

    public RotaPontoParadaId(Long rota, Long pontoParada) {
        this.rota = rota;
        this.pontoParada = pontoParada;
    }

    public Long getRota() {
        return rota;
    }

    public void setRota(Long rota) {
        this.rota = rota;
    }

    public Long getPontoParada() {
        return pontoParada;
    }

    public void setPontoParada(Long pontoParada) {
        this.pontoParada = pontoParada;
    }

    
    //Permite ao Java comparar duas chaves compostas.
    @Override
    public boolean equals(Object o) {

        if (this == o) {
            return true;
        }

        if (!(o instanceof RotaPontoParadaId that)) {
            return false;
        }

        return Objects.equals(rota, that.rota)
                && Objects.equals(pontoParada, that.pontoParada);
    }

    
    // Gera o código utilizado na comparação dos IDs.
    @Override
    public int hashCode() {
        return Objects.hash(rota, pontoParada);
    }
}