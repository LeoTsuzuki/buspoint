package com.buspoint.auth.dto;

public record LoginResponseDTO(
    String token, 
    String tipoLogin
) {}