package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.Professor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Repository para operações de Professor no Redis.
 * Utiliza HashOperations para armazenar professores como Hashes.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class ProfessorRepository {

    private static final String KEY_PREFIX = "professor:";

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
    }

    /**
     * Salva um professor no Redis.
     * Key: professor:{id}
     */
    public Professor save(Professor professor) {
        String key = KEY_PREFIX + professor.getId();

        hashOps.put(key, "id", professor.getId());
        hashOps.put(key, "nome", professor.getNome());
        hashOps.put(key, "email", professor.getEmail());
        hashOps.put(key, "areaAtuacao", professor.getAreaAtuacao());
        hashOps.put(key, "usuarioId", professor.getUsuarioId());

        log.info("Professor salvo no Redis (MASTER) - Key: {}, Professor: {}", key, professor);
        return professor;
    }

    /**
     * Busca um professor pelo ID.
     */
    public Professor findById(String id) {
        String key = KEY_PREFIX + id;
        Map<String, Object> entries = hashOps.entries(key);

        if (entries.isEmpty()) {
            log.info("Professor não encontrado (REPLICA) - Key: {}", key);
            return null;
        }

        Professor professor = mapToProfessor(entries);
        log.info("Professor encontrado (REPLICA) - Key: {}, Professor: {}", key, professor);
        return professor;
    }

    /**
     * Retorna todos os professores cadastrados.
     */
    public List<Professor> findAll() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        List<Professor> professores = new ArrayList<>();

        if (keys != null) {
            for (String key : keys) {
                Map<String, Object> entries = hashOps.entries(key);
                if (!entries.isEmpty()) {
                    professores.add(mapToProfessor(entries));
                }
            }
        }

        log.info("Listando todos os professores (REPLICA) - Total: {}", professores.size());
        return professores;
    }

    /**
     * Remove um professor pelo ID.
     */
    public void deleteById(String id) {
        String key = KEY_PREFIX + id;
        redisTemplate.delete(key);
        log.info("Professor removido do Redis (MASTER) - Key: {}", key);
    }

    /**
     * Verifica se um professor existe.
     */
    public boolean existsById(String id) {
        String key = KEY_PREFIX + id;
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    private Professor mapToProfessor(Map<String, Object> entries) {
        return Professor.builder()
                .id((String) entries.get("id"))
                .nome((String) entries.get("nome"))
                .email((String) entries.get("email"))
                .areaAtuacao((String) entries.get("areaAtuacao"))
                .usuarioId((String) entries.get("usuarioId"))
                .build();
    }
}
