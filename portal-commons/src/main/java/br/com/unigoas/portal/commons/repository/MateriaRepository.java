package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.Materia;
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
 * Repositório Redis para matérias.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class MateriaRepository {

    private static final String KEY_PREFIX = "materia:";

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
    }

    public Materia save(Materia materia) {
        String key = KEY_PREFIX + materia.getId();
        hashOps.put(key, "id", materia.getId());
        hashOps.put(key, "nome", materia.getNome());
        hashOps.put(key, "codigo", materia.getCodigo());
        hashOps.put(key, "descricao", materia.getDescricao());
        hashOps.put(key, "cargaHoraria", materia.getCargaHoraria() == null ? null : materia.getCargaHoraria().toString());
        return materia;
    }

    public Materia findById(String id) {
        Map<String, Object> entries = hashOps.entries(KEY_PREFIX + id);
        return entries.isEmpty() ? null : mapToMateria(entries);
    }

    public List<Materia> findAll() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        List<Materia> materias = new ArrayList<>();
        if (keys != null) {
            for (String key : keys) {
                Map<String, Object> entries = hashOps.entries(key);
                if (!entries.isEmpty()) {
                    materias.add(mapToMateria(entries));
                }
            }
        }
        return materias;
    }

    public boolean existsById(String id) {
        Boolean exists = redisTemplate.hasKey(KEY_PREFIX + id);
        return exists != null && exists;
    }

    private Materia mapToMateria(Map<String, Object> entries) {
        String cargaHoraria = (String) entries.get("cargaHoraria");
        return Materia.builder()
                .id((String) entries.get("id"))
                .nome((String) entries.get("nome"))
                .codigo((String) entries.get("codigo"))
                .descricao((String) entries.get("descricao"))
                .cargaHoraria(cargaHoraria == null || cargaHoraria.isBlank() ? null : Integer.parseInt(cargaHoraria))
                .build();
    }
}
