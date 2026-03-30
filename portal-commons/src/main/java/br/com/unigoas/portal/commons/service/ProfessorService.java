package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.Professor;
import br.com.unigoas.portal.commons.repository.ProfessorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Service responsável pelas regras de negócio de Professor.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ProfessorService {

    private final ProfessorRepository professorRepository;

    /**
     * Cadastra um novo professor no sistema.
     */
    public Professor cadastrar(Professor professor) {
        log.info("Iniciando cadastro de professor - Nome: {}, Email: {}", professor.getNome(), professor.getEmail());

        if (professor.getId() == null || professor.getId().isEmpty()) {
            professor.setId(UUID.randomUUID().toString());
            log.info("ID gerado para o professor: {}", professor.getId());
        }

        Professor professorSalvo = professorRepository.save(professor);
        log.info("Professor cadastrado com sucesso - ID: {}", professorSalvo.getId());
        return professorSalvo;
    }

    /**
     * Busca um professor pelo ID.
     */
    public Professor buscarPorId(String id) {
        log.info("Buscando professor por ID: {}", id);

        Professor professor = professorRepository.findById(id);
        if (professor == null) {
            log.warn("Professor não encontrado - ID: {}", id);
        }

        return professor;
    }

    /**
     * Lista todos os professores cadastrados.
     */
    public List<Professor> listarTodos() {
        log.info("Listando todos os professores cadastrados");

        List<Professor> professores = professorRepository.findAll();
        log.info("Total de professores encontrados: {}", professores.size());
        return professores;
    }

    /**
     * Atualiza os dados de um professor existente.
     */
    public Professor atualizar(Professor professor) {
        log.info("Atualizando professor - ID: {}", professor.getId());

        if (!professorRepository.existsById(professor.getId())) {
            log.warn("Professor não encontrado para atualização - ID: {}", professor.getId());
            return null;
        }

        Professor professorAtualizado = professorRepository.save(professor);
        log.info("Professor atualizado com sucesso - ID: {}", professorAtualizado.getId());
        return professorAtualizado;
    }

    /**
     * Remove um professor pelo ID.
     */
    public void remover(String id) {
        log.info("Removendo professor - ID: {}", id);
        professorRepository.deleteById(id);
        log.info("Professor removido com sucesso - ID: {}", id);
    }

    /**
     * Verifica se um professor existe.
     */
    public boolean existe(String id) {
        return professorRepository.existsById(id);
    }
}
