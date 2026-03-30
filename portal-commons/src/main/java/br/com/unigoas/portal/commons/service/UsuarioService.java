package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.Usuario;
import br.com.unigoas.portal.commons.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Service responsável pelas regras de negócio de Usuario.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /**
     * Cadastra um novo usuário no sistema.
     */
    public Usuario cadastrar(Usuario usuario) {
        log.info("Iniciando cadastro de usuário - Login: {}, Perfil: {}", usuario.getLogin(), usuario.getPerfil());

        String loginNormalizado = normalizarLogin(usuario.getLogin());
        usuario.setLogin(loginNormalizado);

        if (loginNormalizado == null || loginNormalizado.isBlank()) {
            throw new IllegalArgumentException("O login do usuário é obrigatório");
        }

        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new IllegalArgumentException("A senha do usuário é obrigatória");
        }

        if (usuario.getPerfil() == null) {
            throw new IllegalArgumentException("O perfil do usuário é obrigatório");
        }

        if (usuario.getId() == null || usuario.getId().isEmpty()) {
            usuario.setId(UUID.randomUUID().toString());
            log.info("ID gerado para o usuário: {}", usuario.getId());
        }

        if (usuario.getAtivo() == null) {
            usuario.setAtivo(Boolean.TRUE);
        }

        if (usuarioRepository.existsByLogin(loginNormalizado)) {
            throw new IllegalArgumentException("Já existe um usuário cadastrado com este login");
        }

        Usuario usuarioSalvo = usuarioRepository.save(usuario);
        log.info("Usuário cadastrado com sucesso - ID: {}", usuarioSalvo.getId());
        return usuarioSalvo;
    }

    /**
     * Busca um usuário pelo ID.
     */
    public Usuario buscarPorId(String id) {
        log.info("Buscando usuário por ID: {}", id);

        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            log.warn("Usuário não encontrado - ID: {}", id);
        }

        return usuario;
    }

    /**
     * Busca um usuário pelo login.
     */
    public Usuario buscarPorLogin(String login) {
        String loginNormalizado = normalizarLogin(login);
        log.info("Buscando usuário por login: {}", loginNormalizado);

        Usuario usuario = usuarioRepository.findByLogin(loginNormalizado);
        if (usuario == null) {
            log.warn("Usuário não encontrado - Login: {}", loginNormalizado);
        }

        return usuario;
    }

    /**
     * Lista todos os usuários cadastrados.
     */
    public List<Usuario> listarTodos() {
        log.info("Listando todos os usuários cadastrados");

        List<Usuario> usuarios = usuarioRepository.findAll();
        log.info("Total de usuários encontrados: {}", usuarios.size());
        return usuarios;
    }

    /**
     * Autentica um usuário por login e senha.
     */
    public Usuario autenticar(String login, String senha) {
        String loginNormalizado = normalizarLogin(login);
        log.info("Autenticando usuário - Login: {}", loginNormalizado);

        Usuario usuario = usuarioRepository.findByLogin(loginNormalizado);
        if (usuario == null) {
            log.warn("Falha na autenticação - Login não encontrado: {}", loginNormalizado);
            return null;
        }

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            log.warn("Falha na autenticação - Usuário inativo: {}", loginNormalizado);
            return null;
        }

        if (!String.valueOf(usuario.getSenha()).equals(senha)) {
            log.warn("Falha na autenticação - Senha inválida para login: {}", loginNormalizado);
            return null;
        }

        log.info("Usuário autenticado com sucesso - Login: {}", loginNormalizado);
        return usuario;
    }

    /**
     * Atualiza os dados de um usuário existente.
     */
    public Usuario atualizar(Usuario usuario) {
        log.info("Atualizando usuário - ID: {}", usuario.getId());

        if (!usuarioRepository.existsById(usuario.getId())) {
            log.warn("Usuário não encontrado para atualização - ID: {}", usuario.getId());
            return null;
        }

        usuario.setLogin(normalizarLogin(usuario.getLogin()));

        if (usuario.getLogin() == null || usuario.getLogin().isBlank()) {
            throw new IllegalArgumentException("O login do usuário é obrigatório");
        }

        if (usuario.getSenha() == null || usuario.getSenha().isBlank()) {
            throw new IllegalArgumentException("A senha do usuário é obrigatória");
        }

        if (usuario.getPerfil() == null) {
            throw new IllegalArgumentException("O perfil do usuário é obrigatório");
        }

        Usuario usuarioAtualizado = usuarioRepository.save(usuario);
        log.info("Usuário atualizado com sucesso - ID: {}", usuarioAtualizado.getId());
        return usuarioAtualizado;
    }

    /**
     * Remove um usuário pelo ID.
     */
    public void remover(String id) {
        log.info("Removendo usuário - ID: {}", id);
        usuarioRepository.deleteById(id);
        log.info("Usuário removido com sucesso - ID: {}", id);
    }

    private String normalizarLogin(String login) {
        return login == null ? null : login.trim().toLowerCase(Locale.ROOT);
    }
}
