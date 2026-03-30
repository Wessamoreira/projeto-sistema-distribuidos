package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidade que representa um aluno no sistema.
 * Armazenada no Redis como Hash com key "aluno:{id}".
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Aluno implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nome;
    private String matricula;
    private String email;
    private String usuarioId;
    @Builder.Default
    private List<String> turmaIds = new ArrayList<>();
    @Builder.Default
    private List<String> turmaNomes = new ArrayList<>();
    private String turmaId;
    private String turmaNome;
}
