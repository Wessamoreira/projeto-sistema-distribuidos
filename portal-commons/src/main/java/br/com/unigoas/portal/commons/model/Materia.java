package br.com.unigoas.portal.commons.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Matéria cadastrada no portal administrativo.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Materia implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nome;
    private String codigo;
    private String descricao;
    private Integer cargaHoraria;
}
