package br.com.unigoas.portal.commons.listener;

import br.com.unigoas.portal.commons.model.Nota;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

/**
 * Listener que recebe notificações de notas publicadas via Redis Pub/Sub.
 */
@Component
@Slf4j
public class NotaPublicadaListener implements MessageListener {

    private final ObjectMapper objectMapper;

    public NotaPublicadaListener() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String canal = new String(message.getChannel());
        String corpo = new String(message.getBody());

        log.info("========================================");
        log.info("NOTIFICAÇÃO RECEBIDA VIA PUB/SUB");
        log.info("Canal: {}", canal);

        try {
            Nota nota = objectMapper.readValue(corpo, Nota.class);
            log.info("Aluno: {}", nota.getAlunoNome());
            log.info("Matéria: {}", nota.getMateriaNome());
            log.info("Professor: {}", nota.getProfessorNome());
            log.info("A1: {}", nota.getA1());
            log.info("A2: {}", nota.getA2());
            log.info("Média final: {}", nota.getMediaFinal());
            log.info("Data: {}", nota.getDataLancamento());
        } catch (Exception e) {
            log.error("Erro ao processar mensagem: {}", e.getMessage(), e);
            log.info("Mensagem raw: {}", corpo);
        }

        log.info("========================================");
    }
}
