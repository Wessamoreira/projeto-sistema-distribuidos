package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Entidade base de autenticação do sistema.
 * Armazenada no Redis como Hash com key "usuario:{id}".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Identificador único do usuário.
     */
    private String id;

    /**
     * Login único usado no portal de autenticação.
     */
    private String login;

    /**
     * Senha do usuário.
     * Em uma evolução futura, o ideal é armazenar hash em vez do valor puro.
     */
    private String senha;

    /**
     * Perfil usado para decidir para qual portal o usuário será redirecionado.
     */
    private PerfilUsuario perfil;

    /**
     * ID da entidade de negócio vinculada ao usuário.
     * Ex.: alunoId ou professorId.
     */
    private String entidadeId;

    /**
     * Indica se o usuário está ativo.
     */
    private Boolean ativo;
}
