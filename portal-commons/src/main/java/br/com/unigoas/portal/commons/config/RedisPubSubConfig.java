package br.com.unigoas.portal.commons.config;

import br.com.unigoas.portal.commons.listener.NotaPublicadaListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

/**
 * Configuração do Redis Pub/Sub para notificações em tempo real.
 * Registra o listener para o canal de notas publicadas.
 */
@Configuration
@RequiredArgsConstructor
@Slf4j
public class RedisPubSubConfig {

    public static final String CANAL_NOTAS_PUBLICADAS = "canal:notas-publicadas";

    private final NotaPublicadaListener notaPublicadaListener;

    /**
     * Tópico (canal) onde as notas publicadas são enviadas.
     */
    @Bean
    public ChannelTopic topicNotasPublicadas() {
        log.info("Canal Pub/Sub configurado: {}", CANAL_NOTAS_PUBLICADAS);
        return new ChannelTopic(CANAL_NOTAS_PUBLICADAS);
    }

    /**
     * Adapter que encapsula o listener de notas.
     */
    @Bean
    public MessageListenerAdapter listenerAdapter() {
        return new MessageListenerAdapter(notaPublicadaListener, "onMessage");
    }

    /**
     * Container que gerencia os listeners do Redis Pub/Sub.
     * Registra o listener no canal de notas publicadas.
     */
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory,
            MessageListenerAdapter listenerAdapter,
            ChannelTopic topicNotasPublicadas) {

        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(listenerAdapter, topicNotasPublicadas);

        log.info("RedisMessageListenerContainer configurado para o canal: {}", CANAL_NOTAS_PUBLICADAS);

        return container;
    }
}
