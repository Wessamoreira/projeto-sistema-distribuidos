package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.AlocacaoTurma;
import br.com.unigoas.portal.commons.model.Materia;
import br.com.unigoas.portal.commons.model.Professor;
import br.com.unigoas.portal.commons.model.Turma;
import br.com.unigoas.portal.commons.repository.AlocacaoTurmaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Regras de negócio da alocação de professores nas turmas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlocacaoTurmaService {

    private final AlocacaoTurmaRepository alocacaoTurmaRepository;
    private final TurmaService turmaService;
    private final MateriaService materiaService;
    private final ProfessorService professorService;

    public AlocacaoTurma cadastrar(AlocacaoTurma alocacao) {
        if (alocacao.getId() == null || alocacao.getId().isBlank()) {
            alocacao.setId(UUID.randomUUID().toString());
        }

        if (alocacao.getTurmaId() == null || alocacao.getTurmaId().isBlank()) {
            throw new IllegalArgumentException("Selecione a turma");
        }
        if (alocacao.getMateriaId() == null || alocacao.getMateriaId().isBlank()) {
            throw new IllegalArgumentException("Selecione a matéria");
        }
        if (alocacao.getProfessorId() == null || alocacao.getProfessorId().isBlank()) {
            throw new IllegalArgumentException("Selecione o professor");
        }
        if (alocacao.getDiaSemana() == null) {
            throw new IllegalArgumentException("Selecione o dia da semana");
        }

        Turma turma = turmaService.buscarPorId(alocacao.getTurmaId());
        Materia materia = materiaService.buscarPorId(alocacao.getMateriaId());
        Professor professor = professorService.buscarPorId(alocacao.getProfessorId());

        if (turma == null) {
            throw new IllegalArgumentException("Turma não encontrada");
        }
        if (materia == null) {
            throw new IllegalArgumentException("Matéria não encontrada");
        }
        if (professor == null) {
            throw new IllegalArgumentException("Professor não encontrado");
        }

        validarChoques(alocacao);

        alocacao.setTurmaNome(turma.getNome());
        alocacao.setMateriaNome(materia.getNome());
        alocacao.setProfessorNome(professor.getNome());

        return alocacaoTurmaRepository.save(alocacao);
    }

    public AlocacaoTurma buscarPorId(String id) {
        return alocacaoTurmaRepository.findById(id);
    }

    public List<AlocacaoTurma> listarTodos() {
        return alocacaoTurmaRepository.findAll().stream()
                .sorted(Comparator.comparing(AlocacaoTurma::getTurmaNome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(alocacao -> alocacao.getDiaSemana().ordinal()))
                .toList();
    }

    public List<AlocacaoTurma> listarPorProfessor(String professorId) {
        return listarTodos().stream()
                .filter(alocacao -> Objects.equals(alocacao.getProfessorId(), professorId))
                .toList();
    }

    public List<AlocacaoTurma> listarPorTurma(String turmaId) {
        return listarTodos().stream()
                .filter(alocacao -> Objects.equals(alocacao.getTurmaId(), turmaId))
                .toList();
    }

    private void validarChoques(AlocacaoTurma novaAlocacao) {
        for (AlocacaoTurma existente : alocacaoTurmaRepository.findAll()) {
            if (Objects.equals(existente.getProfessorId(), novaAlocacao.getProfessorId())
                    && existente.getDiaSemana() == novaAlocacao.getDiaSemana()) {
                throw new IllegalArgumentException("Este professor já possui aula atribuída em "
                        + novaAlocacao.getDiaSemana().getDescricao());
            }

            if (Objects.equals(existente.getTurmaId(), novaAlocacao.getTurmaId())
                    && existente.getDiaSemana() == novaAlocacao.getDiaSemana()) {
                throw new IllegalArgumentException("Esta turma já possui uma matéria lançada em "
                        + novaAlocacao.getDiaSemana().getDescricao());
            }
        }
    }
}
