package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Vínculo de uma matéria com uma turma, professor e dia da semana.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlocacaoTurma implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String turmaId;
    private String turmaNome;
    private String materiaId;
    private String materiaNome;
    private String professorId;
    private String professorNome;
    private DiaSemanaAula diaSemana;
}
