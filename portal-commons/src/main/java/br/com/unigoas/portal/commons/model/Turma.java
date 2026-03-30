package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Turma acadêmica usada para organizar alunos e alocações docentes.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Turma implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nome;
    private String curso;
    private String periodo;
}
