package br.com.unigoas.portal.commons.repository;

import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.Usuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Repository para operações de Usuario no Redis.
 * Mantém um índice secundário por login para facilitar autenticação.
 */
@Repository
@RequiredArgsConstructor
@Slf4j
public class UsuarioRepository {

    private static final String KEY_PREFIX = "usuario:";
    private static final String LOGIN_INDEX_PREFIX = "usuario:login:";

    private final RedisTemplate<String, Object> redisTemplate;
    private HashOperations<String, String, Object> hashOps;
    private ValueOperations<String, Object> valueOps;

    @PostConstruct
    private void init() {
        hashOps = redisTemplate.opsForHash();
        valueOps = redisTemplate.opsForValue();
    }

    /**
     * Salva um usuário no Redis e atualiza o índice de login.
     */
    public Usuario save(Usuario usuario) {
        String key = KEY_PREFIX + usuario.getId();
        String loginKey = LOGIN_INDEX_PREFIX + usuario.getLogin();

        hashOps.put(key, "id", usuario.getId());
        hashOps.put(key, "login", usuario.getLogin());
        hashOps.put(key, "senha", usuario.getSenha());
        hashOps.put(key, "perfil", usuario.getPerfil() != null ? usuario.getPerfil().name() : null);
        hashOps.put(key, "entidadeId", usuario.getEntidadeId());
        hashOps.put(key, "ativo", String.valueOf(Boolean.TRUE.equals(usuario.getAtivo())));

        valueOps.set(loginKey, usuario.getId());

        log.info("Usuário salvo no Redis (MASTER) - Key: {}, Login: {}", key, usuario.getLogin());
        return usuario;
    }

    /**
     * Busca um usuário pelo ID.
     */
    public Usuario findById(String id) {
        String key = KEY_PREFIX + id;
        Map<String, Object> entries = hashOps.entries(key);

        if (entries.isEmpty()) {
            log.info("Usuário não encontrado (REPLICA) - Key: {}", key);
            return null;
        }

        Usuario usuario = mapToUsuario(entries);
        log.info("Usuário encontrado (REPLICA) - Key: {}, Login: {}", key, usuario.getLogin());
        return usuario;
    }

    /**
     * Busca um usuário pelo login usando índice secundário.
     */
    public Usuario findByLogin(String login) {
        Object id = valueOps.get(LOGIN_INDEX_PREFIX + login);
        if (id == null) {
            log.info("Usuário não encontrado por login (REPLICA) - Login: {}", login);
            return null;
        }

        return findById(String.valueOf(id));
    }

    /**
     * Retorna todos os usuários cadastrados.
     */
    public List<Usuario> findAll() {
        Set<String> keys = redisTemplate.keys(KEY_PREFIX + "*");
        List<Usuario> usuarios = new ArrayList<>();

        if (keys != null) {
            for (String key : keys) {
                if (key.startsWith(LOGIN_INDEX_PREFIX)) {
                    continue;
                }

                Map<String, Object> entries = hashOps.entries(key);
                if (!entries.isEmpty()) {
                    usuarios.add(mapToUsuario(entries));
                }
            }
        }

        log.info("Listando todos os usuários (REPLICA) - Total: {}", usuarios.size());
        return usuarios;
    }

    /**
     * Remove um usuário pelo ID.
     */
    public void deleteById(String id) {
        Usuario usuario = findById(id);
        if (usuario != null && usuario.getLogin() != null) {
            redisTemplate.delete(LOGIN_INDEX_PREFIX + usuario.getLogin());
        }

        redisTemplate.delete(KEY_PREFIX + id);
        log.info("Usuário removido do Redis (MASTER) - ID: {}", id);
    }

    /**
     * Verifica se um usuário existe pelo ID.
     */
    public boolean existsById(String id) {
        Boolean exists = redisTemplate.hasKey(KEY_PREFIX + id);
        return exists != null && exists;
    }

    /**
     * Verifica se um login já está em uso.
     */
    public boolean existsByLogin(String login) {
        Boolean exists = redisTemplate.hasKey(LOGIN_INDEX_PREFIX + login);
        return exists != null && exists;
    }

    private Usuario mapToUsuario(Map<String, Object> entries) {
        String perfil = (String) entries.get("perfil");

        return Usuario.builder()
                .id((String) entries.get("id"))
                .login((String) entries.get("login"))
                .senha((String) entries.get("senha"))
                .perfil(perfil != null && !perfil.isBlank() ? PerfilUsuario.valueOf(perfil) : null)
                .entidadeId((String) entries.get("entidadeId"))
                .ativo(Boolean.parseBoolean((String) entries.getOrDefault("ativo", "true")))
                .build();
    }
}
