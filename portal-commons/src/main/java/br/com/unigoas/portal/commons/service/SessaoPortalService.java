package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.SessaoPortal;
import br.com.unigoas.portal.commons.model.Usuario;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Controla sessões autenticadas dos portais usando o Redis como armazenamento compartilhado.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SessaoPortalService {

    private static final String PREFIXO_SESSAO = "sessao:portal:";

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${portal.sessao.duracao-minutos:30}")
    private long duracaoSessaoMinutos;

    public String criarSessao(Usuario usuario) {
        String token = UUID.randomUUID().toString();

        SessaoPortal sessao = SessaoPortal.builder()
                .token(token)
                .usuarioId(usuario.getId())
                .login(usuario.getLogin())
                .perfil(usuario.getPerfil())
                .entidadeId(usuario.getEntidadeId())
                .criadaEm(LocalDateTime.now())
                .build();

        redisTemplate.opsForValue().set(chave(token), sessao, Duration.ofMinutes(duracaoSessaoMinutos));
        log.info("Sessão criada para o usuário {} com duração de {} minutos", usuario.getLogin(), duracaoSessaoMinutos);
        return token;
    }

    public SessaoPortal buscarPorToken(String token) {
        if (token == null || token.isBlank()) {
            return null;
        }

        Object valor = redisTemplate.opsForValue().get(chave(token));
        if (valor == null) {
            return null;
        }

        if (valor instanceof SessaoPortal sessao) {
            return sessao;
        }

        return objectMapper.convertValue(valor, SessaoPortal.class);
    }

    public void renovarSessao(String token) {
        if (token == null || token.isBlank()) {
            return;
        }

        redisTemplate.expire(chave(token), Duration.ofMinutes(duracaoSessaoMinutos));
    }

    public void invalidarSessao(String token) {
        if (token == null || token.isBlank()) {
            return;
        }

        redisTemplate.delete(chave(token));
        log.info("Sessão invalidada - Token: {}", token);
    }

    private String chave(String token) {
        return PREFIXO_SESSAO + token;
    }
}
