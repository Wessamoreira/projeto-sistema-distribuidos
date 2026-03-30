package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.Turma;
import br.com.unigoas.portal.commons.repository.TurmaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Regras de negócio de turma.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TurmaService {

    private final TurmaRepository turmaRepository;

    public Turma cadastrar(Turma turma) {
        if (turma.getId() == null || turma.getId().isBlank()) {
            turma.setId(UUID.randomUUID().toString());
        }

        if (turma.getNome() == null || turma.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome da turma");
        }

        if (turma.getCurso() == null || turma.getCurso().isBlank()) {
            throw new IllegalArgumentException("Informe o curso da turma");
        }

        return turmaRepository.save(turma);
    }

    public Turma buscarPorId(String id) {
        return turmaRepository.findById(id);
    }

    public List<Turma> listarTodos() {
        return turmaRepository.findAll();
    }
}
