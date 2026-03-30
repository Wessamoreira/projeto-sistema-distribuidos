package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.AlocacaoTurma;
import br.com.unigoas.portal.commons.model.DiaSemanaAula;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Repositório Redis para alocações acadêmicas.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class AlocacaoTurmaRepository {

    private static final String KEY_PREFIX = "alocacao:";

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
    }

    public AlocacaoTurma save(AlocacaoTurma alocacao) {
        String key = KEY_PREFIX + alocacao.getId();
        hashOps.put(key, "id", alocacao.getId());
        hashOps.put(key, "turmaId", alocacao.getTurmaId());
        hashOps.put(key, "turmaNome", alocacao.getTurmaNome());
        hashOps.put(key, "materiaId", alocacao.getMateriaId());
        hashOps.put(key, "materiaNome", alocacao.getMateriaNome());
        hashOps.put(key, "professorId", alocacao.getProfessorId());
        hashOps.put(key, "professorNome", alocacao.getProfessorNome());
        hashOps.put(key, "diaSemana", alocacao.getDiaSemana() == null ? null : alocacao.getDiaSemana().name());
        return alocacao;
    }

    public AlocacaoTurma findById(String id) {
        Map<String, Object> entries = hashOps.entries(KEY_PREFIX + id);
        return entries.isEmpty() ? null : mapToAlocacao(entries);
    }

    public List<AlocacaoTurma> findAll() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        List<AlocacaoTurma> alocacoes = new ArrayList<>();
        if (keys != null) {
            for (String key : keys) {
                Map<String, Object> entries = hashOps.entries(key);
                if (!entries.isEmpty()) {
                    alocacoes.add(mapToAlocacao(entries));
                }
            }
        }
        return alocacoes;
    }

    private AlocacaoTurma mapToAlocacao(Map<String, Object> entries) {
        String diaSemana = (String) entries.get("diaSemana");
        return AlocacaoTurma.builder()
                .id((String) entries.get("id"))
                .turmaId((String) entries.get("turmaId"))
                .turmaNome((String) entries.get("turmaNome"))
                .materiaId((String) entries.get("materiaId"))
                .materiaNome((String) entries.get("materiaNome"))
                .professorId((String) entries.get("professorId"))
                .professorNome((String) entries.get("professorNome"))
                .diaSemana(diaSemana == null || diaSemana.isBlank() ? null : DiaSemanaAula.valueOf(diaSemana))
                .build();
    }
}
