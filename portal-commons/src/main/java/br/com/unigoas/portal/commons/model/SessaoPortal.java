package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Representa uma sessão autenticada compartilhada via Redis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SessaoPortal implements Serializable {

    private static final long serialVersionUID = 1L;

    private String token;
    private String usuarioId;
    private String login;
    private PerfilUsuario perfil;
    private String entidadeId;
    private LocalDateTime criadaEm;
}
