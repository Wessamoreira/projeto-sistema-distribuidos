package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.Turma;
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
 * Repositório Redis para turmas.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class TurmaRepository {

    private static final String KEY_PREFIX = "turma:";

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
    }

    public Turma save(Turma turma) {
        String key = KEY_PREFIX + turma.getId();
        hashOps.put(key, "id", turma.getId());
        hashOps.put(key, "nome", turma.getNome());
        hashOps.put(key, "curso", turma.getCurso());
        hashOps.put(key, "periodo", turma.getPeriodo());
        return turma;
    }

    public Turma findById(String id) {
        Map<String, Object> entries = hashOps.entries(KEY_PREFIX + id);
        return entries.isEmpty() ? null : mapToTurma(entries);
    }

    public List<Turma> findAll() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        List<Turma> turmas = new ArrayList<>();
        if (keys != null) {
            for (String key : keys) {
                Map<String, Object> entries = hashOps.entries(key);
                if (!entries.isEmpty()) {
                    turmas.add(mapToTurma(entries));
                }
            }
        }
        return turmas;
    }

    public boolean existsById(String id) {
        Boolean exists = redisTemplate.hasKey(KEY_PREFIX + id);
        return exists != null && exists;
    }

    private Turma mapToTurma(Map<String, Object> entries) {
        return Turma.builder()
                .id((String) entries.get("id"))
                .nome((String) entries.get("nome"))
                .curso((String) entries.get("curso"))
                .periodo((String) entries.get("periodo"))
                .build();
    }
}
