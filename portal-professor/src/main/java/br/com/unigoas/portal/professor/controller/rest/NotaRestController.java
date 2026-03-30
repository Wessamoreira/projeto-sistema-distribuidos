package br.com.unigoas.portal.professor.controller.rest;

import br.com.unigoas.portal.commons.model.Nota;
import br.com.unigoas.portal.commons.service.NotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para operações de nota.
 */
@RestController
@RequestMapping("/api/v1/notas")
@RequiredArgsConstructor
@Slf4j
public class NotaRestController {

    private final NotaService notaService;

    @PostMapping
    public ResponseEntity<Nota> lancar(@RequestBody Nota nota) {
        try {
            Nota notaSalva = notaService.lancar(nota);
            return ResponseEntity.status(HttpStatus.CREATED).body(notaSalva);
        } catch (IllegalArgumentException e) {
            log.error("Erro ao lançar nota: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/aluno/{alunoId}/alocacao/{alocacaoId}")
    public ResponseEntity<Nota> buscarPorAlunoEAlocacao(
            @PathVariable String alunoId,
            @PathVariable String alocacaoId) {
        Nota nota = notaService.buscarPorAlunoEAlocacao(alunoId, alocacaoId);
        return nota == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(nota);
    }

    @GetMapping("/aluno/{alunoId}")
    public ResponseEntity<List<Nota>> consultarBoletim(@PathVariable String alunoId) {
        return ResponseEntity.ok(notaService.consultarBoletim(alunoId));
    }

    @GetMapping("/alocacao/{alocacaoId}")
    public ResponseEntity<List<Nota>> consultarPorAlocacao(@PathVariable String alocacaoId) {
        return ResponseEntity.ok(notaService.consultarPorAlocacao(alocacaoId));
    }

    @PutMapping
    public ResponseEntity<Nota> atualizar(@RequestBody Nota nota) {
        try {
            return ResponseEntity.ok(notaService.atualizar(nota));
        } catch (IllegalArgumentException e) {
            log.error("Erro ao atualizar nota: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/aluno/{alunoId}/alocacao/{alocacaoId}")
    public ResponseEntity<Void> remover(
            @PathVariable String alunoId,
            @PathVariable String alocacaoId) {
        notaService.remover(alunoId, alocacaoId);
        return ResponseEntity.noContent().build();
    }
}
