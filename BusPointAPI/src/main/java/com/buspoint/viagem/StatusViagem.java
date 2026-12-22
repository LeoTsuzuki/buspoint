package com.buspoint.viagem;

//Classe utilizada para armazenar os tipos de status
public enum StatusViagem {

    PENDENTE,
    EM_ANDAMENTO,
    FINALIZADA,
    // Viagem que não foi iniciada dentro do prazo (marcada automaticamente)
    NAO_REALIZADA
}