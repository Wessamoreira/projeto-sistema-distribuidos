package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.Aluno;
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
 * Repository para operações de Aluno no Redis.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class AlunoRepository {

    private static final String KEY_PREFIX = "aluno:";

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
    }

    public Aluno save(Aluno aluno) {
        String key = KEY_PREFIX + aluno.getId();

        hashOps.put(key, "id", aluno.getId());
        hashOps.put(key, "nome", aluno.getNome());
        hashOps.put(key, "matricula", aluno.getMatricula());
        hashOps.put(key, "email", aluno.getEmail());
        hashOps.put(key, "usuarioId", aluno.getUsuarioId());
        hashOps.put(key, "turmaIds", aluno.getTurmaIds());
        hashOps.put(key, "turmaNomes", aluno.getTurmaNomes());
        hashOps.put(key, "turmaId", aluno.getTurmaId());
        hashOps.put(key, "turmaNome", aluno.getTurmaNome());

        log.info("Aluno salvo no Redis (MASTER) - Key: {}, Aluno: {}", key, aluno);
        return aluno;
    }

    public Aluno findById(String id) {
        String key = KEY_PREFIX + id;
        Map<String, Object> entries = hashOps.entries(key);

        if (entries.isEmpty()) {
            log.info("Aluno não encontrado (REPLICA) - Key: {}", key);
            return null;
        }

        Aluno aluno = mapToAluno(entries);
        log.info("Aluno encontrado (REPLICA) - Key: {}, Aluno: {}", key, aluno);
        return aluno;
    }

    public List<Aluno> findAll() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        List<Aluno> alunos = new ArrayList<>();

        if (keys != null) {
            for (String key : keys) {
                Map<String, Object> entries = hashOps.entries(key);
                if (!entries.isEmpty()) {
                    alunos.add(mapToAluno(entries));
                }
            }
        }

        log.info("Listando todos os alunos (REPLICA) - Total: {}", alunos.size());
        return alunos;
    }

    public void deleteById(String id) {
        String key = KEY_PREFIX + id;
        redisTemplate.delete(key);
        log.info("Aluno removido do Redis (MASTER) - Key: {}", key);
    }

    public boolean existsById(String id) {
        String key = KEY_PREFIX + id;
        Boolean exists = redisTemplate.hasKey(key);
        return exists != null && exists;
    }

    private Aluno mapToAluno(Map<String, Object> entries) {
        List<String> turmaIds = toStringList(entries.get("turmaIds"));
        List<String> turmaNomes = toStringList(entries.get("turmaNomes"));

        String turmaIdLegada = (String) entries.get("turmaId");
        String turmaNomeLegado = (String) entries.get("turmaNome");

        if (turmaIds.isEmpty() && turmaIdLegada != null && !turmaIdLegada.isBlank()) {
            turmaIds = List.of(turmaIdLegada);
        }

        if (turmaNomes.isEmpty() && turmaNomeLegado != null && !turmaNomeLegado.isBlank()) {
            turmaNomes = List.of(turmaNomeLegado);
        }

        return Aluno.builder()
                .id((String) entries.get("id"))
                .nome((String) entries.get("nome"))
                .matricula((String) entries.get("matricula"))
                .email((String) entries.get("email"))
                .usuarioId((String) entries.get("usuarioId"))
                .turmaIds(turmaIds)
                .turmaNomes(turmaNomes)
                .turmaId(turmaIds.isEmpty() ? turmaIdLegada : turmaIds.get(0))
                .turmaNome(turmaNomes.isEmpty() ? turmaNomeLegado : turmaNomes.get(0))
                .build();
    }

    @SuppressWarnings("unchecked")
    private List<String> toStringList(Object valor) {
        if (valor == null) {
            return List.of();
        }

        if (valor instanceof List<?> lista) {
            return lista.stream()
                    .filter(java.util.Objects::nonNull)
                    .map(Object::toString)
                    .toList();
        }

        String valorTexto = valor.toString().trim();
        if (valorTexto.isEmpty()) {
            return List.of();
        }

        return List.of(valorTexto);
    }
}
