package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.Turma;
import br.com.unigoas.portal.commons.repository.AlunoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Service responsável pelas regras de negócio de Aluno.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final TurmaService turmaService;

    public Aluno cadastrar(Aluno aluno) {
        log.info("Iniciando cadastro de aluno - Nome: {}, Matricula: {}", aluno.getNome(), aluno.getMatricula());

        if (aluno.getId() == null || aluno.getId().isEmpty()) {
            aluno.setId(UUID.randomUUID().toString());
        }

        validarCamposBasicos(aluno);
        preencherTurmas(aluno);

        Aluno alunoSalvo = alunoRepository.save(aluno);
        log.info("Aluno cadastrado com sucesso - ID: {}", alunoSalvo.getId());
        return alunoSalvo;
    }

    public Aluno buscarPorId(String id) {
        log.info("Buscando aluno por ID: {}", id);
        Aluno aluno = alunoRepository.findById(id);

        if (aluno == null) {
            log.warn("Aluno não encontrado - ID: {}", id);
        }

        return aluno;
    }

    public List<Aluno> listarTodos() {
        log.info("Listando todos os alunos cadastrados");

        List<Aluno> alunos = alunoRepository.findAll().stream()
                .sorted(Comparator.comparing(Aluno::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();

        log.info("Total de alunos encontrados: {}", alunos.size());
        return alunos;
    }

    public List<Aluno> listarPorTurma(String turmaId) {
        if (turmaId == null || turmaId.isBlank()) {
            return List.of();
        }

        return listarTodos().stream()
                .filter(aluno -> pertenceATurma(aluno, turmaId))
                .toList();
    }

    public boolean pertenceATurma(Aluno aluno, String turmaId) {
        if (aluno == null || turmaId == null || turmaId.isBlank()) {
            return false;
        }

        return obterTurmaIds(aluno).contains(turmaId);
    }

    public List<String> obterTurmaIds(Aluno aluno) {
        if (aluno == null) {
            return List.of();
        }

        List<String> turmaIds = new ArrayList<>();

        if (aluno.getTurmaIds() != null) {
            aluno.getTurmaIds().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(valor -> !valor.isBlank())
                    .forEach(turmaIds::add);
        }

        if (turmaIds.isEmpty() && aluno.getTurmaId() != null && !aluno.getTurmaId().isBlank()) {
            turmaIds.add(aluno.getTurmaId().trim());
        }

        return turmaIds.stream().distinct().toList();
    }

    public List<String> obterTurmaNomes(Aluno aluno) {
        if (aluno == null) {
            return List.of();
        }

        List<String> turmaNomes = new ArrayList<>();

        if (aluno.getTurmaNomes() != null) {
            aluno.getTurmaNomes().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(valor -> !valor.isBlank())
                    .forEach(turmaNomes::add);
        }

        if (turmaNomes.isEmpty() && aluno.getTurmaNome() != null && !aluno.getTurmaNome().isBlank()) {
            turmaNomes.add(aluno.getTurmaNome().trim());
        }

        return turmaNomes.stream().distinct().toList();
    }

    public Aluno atualizar(Aluno aluno) {
        log.info("Atualizando aluno - ID: {}", aluno.getId());

        if (!alunoRepository.existsById(aluno.getId())) {
            log.warn("Aluno não encontrado para atualização - ID: {}", aluno.getId());
            return null;
        }

        validarCamposBasicos(aluno);
        preencherTurmas(aluno);

        Aluno alunoAtualizado = alunoRepository.save(aluno);
        log.info("Aluno atualizado com sucesso - ID: {}", alunoAtualizado.getId());
        return alunoAtualizado;
    }

    public void remover(String id) {
        log.info("Removendo aluno - ID: {}", id);
        alunoRepository.deleteById(id);
        log.info("Aluno removido com sucesso - ID: {}", id);
    }

    public boolean existe(String id) {
        return alunoRepository.existsById(id);
    }

    private void validarCamposBasicos(Aluno aluno) {
        if (aluno.getNome() == null || aluno.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome do aluno");
        }
        if (aluno.getMatricula() == null || aluno.getMatricula().isBlank()) {
            throw new IllegalArgumentException("Informe a matrícula do aluno");
        }
        if (aluno.getEmail() == null || aluno.getEmail().isBlank()) {
            throw new IllegalArgumentException("Informe o email do aluno");
        }
        if (obterTurmaIds(aluno).isEmpty()) {
            throw new IllegalArgumentException("Selecione ao menos uma turma para o aluno");
        }
    }

    private void preencherTurmas(Aluno aluno) {
        List<String> turmaIds = obterTurmaIds(aluno);
        if (turmaIds.isEmpty()) {
            aluno.setTurmaIds(List.of());
            aluno.setTurmaNomes(List.of());
            aluno.setTurmaId(null);
            aluno.setTurmaNome(null);
            return;
        }

        List<String> turmaNomes = new ArrayList<>();
        for (String turmaId : turmaIds) {
            Turma turma = turmaService.buscarPorId(turmaId);
            if (turma == null) {
                throw new IllegalArgumentException("Turma não encontrada para o aluno");
            }
            turmaNomes.add(turma.getNome());
        }

        aluno.setTurmaIds(turmaIds);
        aluno.setTurmaNomes(turmaNomes);
        aluno.setTurmaId(turmaIds.get(0));
        aluno.setTurmaNome(turmaNomes.get(0));
    }
}
