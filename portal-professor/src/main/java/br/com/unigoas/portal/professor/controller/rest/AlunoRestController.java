package br.com.unigoas.portal.professor.controller.rest;

import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.service.AlunoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para operações de Aluno.
 * Endpoint base: /api/v1/alunos
 */
@RestController
@RequestMapping("/api/v1/alunos")
@RequiredArgsConstructor
@Slf4j
public class AlunoRestController {

    private final AlunoService alunoService;

    /**
     * Cadastra um novo aluno.
     * POST /api/v1/alunos
     */
    @PostMapping
    public ResponseEntity<Aluno> cadastrar(@RequestBody Aluno aluno) {
        log.info("REST - Cadastrando novo aluno: {}", aluno.getNome());
        Aluno alunoSalvo = alunoService.cadastrar(aluno);
        return ResponseEntity.status(HttpStatus.CREATED).body(alunoSalvo);
    }

    /**
     * Busca um aluno pelo ID.
     * GET /api/v1/alunos/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<Aluno> buscarPorId(@PathVariable String id) {
        log.info("REST - Buscando aluno por ID: {}", id);
        Aluno aluno = alunoService.buscarPorId(id);

        if (aluno == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(aluno);
    }

    /**
     * Lista todos os alunos.
     * GET /api/v1/alunos
     */
    @GetMapping
    public ResponseEntity<List<Aluno>> listarTodos() {
        log.info("REST - Listando todos os alunos");
        List<Aluno> alunos = alunoService.listarTodos();
        return ResponseEntity.ok(alunos);
    }

    /**
     * Atualiza um aluno existente.
     * PUT /api/v1/alunos/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Aluno> atualizar(@PathVariable String id, @RequestBody Aluno aluno) {
        log.info("REST - Atualizando aluno ID: {}", id);
        aluno.setId(id);
        Aluno alunoAtualizado = alunoService.atualizar(aluno);

        if (alunoAtualizado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(alunoAtualizado);
    }

    /**
     * Remove um aluno pelo ID.
     * DELETE /api/v1/alunos/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable String id) {
        log.info("REST - Removendo aluno ID: {}", id);

        if (!alunoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }

        alunoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
