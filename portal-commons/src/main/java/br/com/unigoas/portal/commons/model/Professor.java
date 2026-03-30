package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Entidade que representa um professor no sistema.
 * Armazenada no Redis como Hash com key "professor:{id}".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Professor implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identificador único do professor.
     */
    private String id;

    /**
     * Nome completo do professor.
     */
    private String nome;

    /**
     * Email institucional do professor.
     */
    private String email;

    /**
     * Área principal de atuação.
     */
    private String areaAtuacao;

    /**
     * ID do usuário responsável pelo login do professor.
     */
    private String usuarioId;
}
