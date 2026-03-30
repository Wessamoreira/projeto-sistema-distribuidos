package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Entidade que representa o lançamento A1/A2 de um aluno em uma alocação acadêmica.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Nota implements Serializable {

    private static final long serialVersionUID = 1L;

    private String alunoId;
    private String alunoNome;
    private String turmaId;
    private String turmaNome;
    private String alocacaoId;
    private String materiaId;
    private String materiaNome;
    private String professorId;
    private String professorNome;
    private Double a1;
    private Double a2;
    private Double mediaFinal;
    private LocalDateTime dataLancamento;
}
