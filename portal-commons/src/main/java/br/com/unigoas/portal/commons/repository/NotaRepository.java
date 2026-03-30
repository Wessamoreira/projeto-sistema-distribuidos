package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.Nota;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Repository para operações de Nota no Redis.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class NotaRepository {

    private static final String NOTA_KEY_PREFIX = "nota:";
    private static final String BOLETIM_KEY_PREFIX = "boletim:";
    private static final String ALOCACAO_KEY_PREFIX = "alocacao-notas:";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;
    private SetOperations<String, Object> setOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
        setOps = redisTemplate.opsForSet();
    }

    public Nota save(Nota nota) {
        String notaKey = montarNotaKey(nota.getAlunoId(), nota.getAlocacaoId());
        String boletimKey = BOLETIM_KEY_PREFIX + nota.getAlunoId();
        String alocacaoKey = ALOCACAO_KEY_PREFIX + nota.getAlocacaoId();

        hashOps.put(notaKey, "alunoId", nota.getAlunoId());
        hashOps.put(notaKey, "alunoNome", nota.getAlunoNome());
        hashOps.put(notaKey, "turmaId", nota.getTurmaId());
        hashOps.put(notaKey, "turmaNome", nota.getTurmaNome());
        hashOps.put(notaKey, "alocacaoId", nota.getAlocacaoId());
        hashOps.put(notaKey, "materiaId", nota.getMateriaId());
        hashOps.put(notaKey, "materiaNome", nota.getMateriaNome());
        hashOps.put(notaKey, "professorId", nota.getProfessorId());
        hashOps.put(notaKey, "professorNome", nota.getProfessorNome());
        hashOps.put(notaKey, "a1", formatarNumero(nota.getA1()));
        hashOps.put(notaKey, "a2", formatarNumero(nota.getA2()));
        hashOps.put(notaKey, "mediaFinal", formatarNumero(nota.getMediaFinal()));
        hashOps.put(notaKey, "dataLancamento", nota.getDataLancamento() == null ? null : nota.getDataLancamento().format(FORMATTER));

        setOps.add(boletimKey, notaKey);
        setOps.add(alocacaoKey, notaKey);

        log.info("Nota salva no Redis (MASTER) - Key: {}, Matéria: {}, Aluno: {}", notaKey, nota.getMateriaNome(), nota.getAlunoNome());
        return nota;
    }

    public Nota findByAlunoIdAndAlocacaoId(String alunoId, String alocacaoId) {
        Map<String, Object> entries = hashOps.entries(montarNotaKey(alunoId, alocacaoId));
        return entries.isEmpty() ? null : mapToNota(entries);
    }

    public List<Nota> findAllByAlunoId(String alunoId) {
        return listarPorIndice(BOLETIM_KEY_PREFIX + alunoId);
    }

    public List<Nota> findAllByAlocacaoId(String alocacaoId) {
        return listarPorIndice(ALOCACAO_KEY_PREFIX + alocacaoId);
    }

    public void delete(String alunoId, String alocacaoId) {
        String notaKey = montarNotaKey(alunoId, alocacaoId);
        setOps.remove(BOLETIM_KEY_PREFIX + alunoId, notaKey);
        setOps.remove(ALOCACAO_KEY_PREFIX + alocacaoId, notaKey);
        redisTemplate.delete(notaKey);
        log.info("Nota removida do Redis (MASTER) - Key: {}", notaKey);
    }

    private List<Nota> listarPorIndice(String indiceKey) {
        Set<Object> notaKeys = setOps.members(indiceKey);
        List<Nota> notas = new ArrayList<>();

        if (notaKeys != null) {
            for (Object notaKeyObj : notaKeys) {
                String notaKey = String.valueOf(notaKeyObj);
                Map<String, Object> entries = hashOps.entries(notaKey);
                if (!entries.isEmpty()) {
                    notas.add(mapToNota(entries));
                }
            }
        }

        return notas;
    }

    private String montarNotaKey(String alunoId, String alocacaoId) {
        return NOTA_KEY_PREFIX + alunoId + ":" + alocacaoId;
    }

    private String formatarNumero(Double valor) {
        return valor == null ? null : valor.toString();
    }

    private Double parseNumero(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = String.valueOf(valor);
        return texto.isBlank() ? null : Double.parseDouble(texto);
    }

    private LocalDateTime parseData(Object valor) {
        if (valor == null) {
            return null;
        }
        String texto = String.valueOf(valor);
        return texto.isBlank() ? null : LocalDateTime.parse(texto, FORMATTER);
    }

    private Nota mapToNota(Map<String, Object> entries) {
        return Nota.builder()
                .alunoId((String) entries.get("alunoId"))
                .alunoNome((String) entries.get("alunoNome"))
                .turmaId((String) entries.get("turmaId"))
                .turmaNome((String) entries.get("turmaNome"))
                .alocacaoId((String) entries.get("alocacaoId"))
                .materiaId((String) entries.get("materiaId"))
                .materiaNome((String) entries.get("materiaNome"))
                .professorId((String) entries.get("professorId"))
                .professorNome((String) entries.get("professorNome"))
                .a1(parseNumero(entries.get("a1")))
                .a2(parseNumero(entries.get("a2")))
                .mediaFinal(parseNumero(entries.get("mediaFinal")))
                .dataLancamento(parseData(entries.get("dataLancamento")))
                .build();
    }
}
