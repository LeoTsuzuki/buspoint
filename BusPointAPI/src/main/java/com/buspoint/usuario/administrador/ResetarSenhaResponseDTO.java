package com.buspoint.usuario.administrador;

public record ResetarSenhaResponseDTO(
        Long idUsuario,
        String nomeUsuario,
        String emailUsuario,
        String senhaTemporaria,
        String mensagem
) {}
