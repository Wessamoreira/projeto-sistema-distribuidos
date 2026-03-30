package br.com.unigoas.portal.commons.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Dias letivos disponíveis para alocação acadêmica.
 */
@Getter
@RequiredArgsConstructor
public enum DiaSemanaAula {

    SEGUNDA("Segunda-feira"),
    TERCA("Terça-feira"),
    QUARTA("Quarta-feira"),
    QUINTA("Quinta-feira"),
    SEXTA("Sexta-feira");

    private final String descricao;
}
