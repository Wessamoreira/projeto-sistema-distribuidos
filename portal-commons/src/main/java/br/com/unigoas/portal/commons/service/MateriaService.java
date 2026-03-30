package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.Materia;
import br.com.unigoas.portal.commons.repository.MateriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Regras de negócio de matéria.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class MateriaService {

    private final MateriaRepository materiaRepository;

    public Materia cadastrar(Materia materia) {
        if (materia.getId() == null || materia.getId().isBlank()) {
            materia.setId(UUID.randomUUID().toString());
        }

        if (materia.getNome() == null || materia.getNome().isBlank()) {
            throw new IllegalArgumentException("Informe o nome da matéria");
        }

        if (materia.getCodigo() == null || materia.getCodigo().isBlank()) {
            throw new IllegalArgumentException("Informe o código da matéria");
        }

        return materiaRepository.save(materia);
    }

    public Materia buscarPorId(String id) {
        return materiaRepository.findById(id);
    }

    public List<Materia> listarTodos() {
        return materiaRepository.findAll();
    }
}
