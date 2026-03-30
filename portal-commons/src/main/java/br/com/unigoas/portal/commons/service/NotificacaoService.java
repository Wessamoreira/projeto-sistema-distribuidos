package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.config.RedisPubSubConfig;
import br.com.unigoas.portal.commons.model.Nota;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Service responsável por publicar notificações via Redis Pub/Sub.
 */
@Service
@Slf4j
public class NotificacaoService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public NotificacaoService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    public void publicarNotaLancada(Nota nota) {
        log.info("Publicando notificação de nota lançada - Aluno: {}, Matéria: {}, Média: {}",
                nota.getAlunoNome(), nota.getMateriaNome(), nota.getMediaFinal());

        try {
            String mensagem = objectMapper.writeValueAsString(nota);
            redisTemplate.convertAndSend(RedisPubSubConfig.CANAL_NOTAS_PUBLICADAS, mensagem);
            log.info("Notificação publicada com sucesso no canal: {}", RedisPubSubConfig.CANAL_NOTAS_PUBLICADAS);
        } catch (JsonProcessingException e) {
            log.error("Erro ao serializar nota para notificação: {}", e.getMessage(), e);
        }
    }
}
