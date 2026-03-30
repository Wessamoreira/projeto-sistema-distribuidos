package br.com.unigoas.portal.aluno.controller.rest;

import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.Nota;
import br.com.unigoas.portal.commons.service.AlunoService;
import br.com.unigoas.portal.commons.service.NotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Controller REST para consulta de boletim do aluno.
 */
@RestController
@RequestMapping("/api/v1/boletim")
@RequiredArgsConstructor
@Slf4j
public class BoletimRestController {

    private final NotaService notaService;
    private final AlunoService alunoService;

    @GetMapping("/{alunoId}")
    public ResponseEntity<Map<String, Object>> consultarBoletim(@PathVariable String alunoId) {
        Aluno aluno = alunoService.buscarPorId(alunoId);
        if (aluno == null) {
            return ResponseEntity.notFound().build();
        }

        List<Nota> notas = notaService.consultarBoletim(alunoId);
        double media = notas.stream()
                .map(Nota::getMediaFinal)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);

        Map<String, Object> boletim = new HashMap<>();
        boletim.put("aluno", aluno);
        boletim.put("notas", notas);
        boletim.put("totalDisciplinas", notas.size());
        boletim.put("mediaGeral", Math.round(media * 100.0) / 100.0);
        return ResponseEntity.ok(boletim);
    }

    @GetMapping("/{alunoId}/alocacao/{alocacaoId}")
    public ResponseEntity<Nota> consultarNota(
            @PathVariable String alunoId,
            @PathVariable String alocacaoId) {
        Nota nota = notaService.buscarPorAlunoEAlocacao(alunoId, alocacaoId);
        return nota == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(nota);
    }
}
