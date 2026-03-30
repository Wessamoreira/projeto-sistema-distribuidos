package br.com.unigoas.portal.commons.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.lettuce.core.ReadFrom;
import io.lettuce.core.internal.HostAndPort;
import io.lettuce.core.resource.ClientResources;
import io.lettuce.core.resource.DefaultClientResources;
import io.lettuce.core.resource.MappingSocketAddressResolver;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisSentinelConfiguration;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.util.Map;

/**
 * Configuração do Redis com suporte a Sentinel (produção) e Standalone (desenvolvimento).
 * Utiliza Lettuce como cliente Redis com preferência pelo master para manter
 * leituras críticas consistentes logo após cadastros e autenticação.
 */
@Configuration
@Slf4j
public class RedisConfig {

    private static final Map<String, Integer> PORTAS_REDIS_DOCKER_PARA_HOST = Map.of(
            "172.20.0.10", 6379,
            "172.20.0.11", 6380,
            "172.20.0.12", 6381
    );

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.sentinel.master:}")
    private String sentinelMaster;

    @Value("${spring.data.redis.sentinel.nodes:}")
    private String sentinelNodes;

    @Value("${portal.redis.mapear-enderecos-docker:false}")
    private boolean mapearEnderecosDocker;

    /**
     * Configuração para ambiente de desenvolvimento (Redis standalone).
     */
    @Bean
    @Profile("dev")
    public LettuceConnectionFactory redisConnectionFactoryDev() {
        log.info("Configurando Redis em modo STANDALONE - Host: {}, Porta: {}", redisHost, redisPort);

        RedisStandaloneConfiguration standaloneConfig = new RedisStandaloneConfiguration();
        standaloneConfig.setHostName(redisHost);
        standaloneConfig.setPort(redisPort);

        return new LettuceConnectionFactory(standaloneConfig);
    }

    /**
     * Configuração para ambiente de produção (Redis com Sentinel).
     * Usa preferência pelo master para evitar atrasos visíveis após escrita.
     */
    @Bean
    @Profile("prod")
    public LettuceConnectionFactory redisConnectionFactoryProd() {
        log.info("Configurando Redis em modo SENTINEL - Master: {}, Nodes: {}", sentinelMaster, sentinelNodes);

        // Configuração do Sentinel
        RedisSentinelConfiguration sentinelConfig = new RedisSentinelConfiguration();
        sentinelConfig.setMaster(sentinelMaster);

        // Adiciona os nós do Sentinel
        if (sentinelNodes != null && !sentinelNodes.isEmpty()) {
            String[] nodes = sentinelNodes.split(",");
            for (String node : nodes) {
                String[] hostPort = node.trim().split(":");
                if (hostPort.length == 2) {
                    sentinelConfig.sentinel(hostPort[0], Integer.parseInt(hostPort[1]));
                    log.info("Sentinel node adicionado: {}:{}", hostPort[0], hostPort[1]);
                }
            }
        }

        // Para login e cadastros, priorizamos leituras consistentes logo após a escrita.
        LettuceClientConfiguration clientConfig = LettuceClientConfiguration.builder()
                .clientResources(redisClientResourcesProd())
                .readFrom(ReadFrom.MASTER_PREFERRED)
                .build();

        log.info("Lettuce configurado com ReadFrom.MASTER_PREFERRED - leituras priorizam o master para reduzir atrasos");

        return new LettuceConnectionFactory(sentinelConfig, clientConfig);
    }

    /**
     * Quando os portais rodam fora do Docker, o Sentinel devolve IPs internos
     * do cluster. Este bean traduz esses IPs para as portas publicadas no host.
     */
    @Bean(destroyMethod = "shutdown")
    @Profile("prod")
    public ClientResources redisClientResourcesProd() {
        if (!mapearEnderecosDocker) {
            log.info("Mapeamento de enderecos Docker desabilitado para o Redis em modo prod");
            return DefaultClientResources.create();
        }

        log.info("Mapeamento de enderecos Docker habilitado: nos Redis internos serao acessados via localhost");

        return DefaultClientResources.builder()
                .socketAddressResolver(MappingSocketAddressResolver.create(this::mapearEnderecoDockerParaHost))
                .build();
    }

    /**
     * Template Redis configurado com serialização JSON.
     * Keys são serializadas como String, Values como JSON.
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // Serialização das keys como String
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        // Serialização dos values como JSON
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer(objectMapper);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();

        log.info("RedisTemplate configurado - Keys: String, Values: JSON");

        return template;
    }

    private HostAndPort mapearEnderecoDockerParaHost(HostAndPort hostAndPort) {
        Integer portaPublicada = PORTAS_REDIS_DOCKER_PARA_HOST.get(hostAndPort.getHostText());

        if (portaPublicada == null) {
            return hostAndPort;
        }

        if (hostAndPort.getPort() == portaPublicada && "localhost".equals(hostAndPort.getHostText())) {
            return hostAndPort;
        }

        log.info("Mapeando Redis {}:{} para localhost:{}",
                hostAndPort.getHostText(), hostAndPort.getPort(), portaPublicada);

        return HostAndPort.of("localhost", portaPublicada);
    }
}
