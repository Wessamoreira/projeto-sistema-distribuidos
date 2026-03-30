package br.com.unigoas.portal.acesso.controller.jsf;

import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.Usuario;
import br.com.unigoas.portal.commons.service.SessaoPortalService;
import br.com.unigoas.portal.commons.service.UsuarioService;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.Serializable;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Managed Bean JSF da tela de acesso.
 * Responsável por autenticar e redirecionar o usuário para o portal correto.
 */
@Component("autenticacaoBean")
@Scope(value = "view", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
@Slf4j
public class AutenticacaoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private transient UsuarioService usuarioService;

    @Autowired
    private transient SessaoPortalService sessaoPortalService;

    @Value("${portal.redirecionamento.administrativo:http://localhost:8082/administrativo.xhtml}")
    private String destinoAdministrativo;

    @Value("${portal.redirecionamento.professor:http://localhost:8080/professor.xhtml}")
    private String destinoProfessor;

    @Value("${portal.redirecionamento.aluno:http://localhost:8081/aluno.xhtml}")
    private String destinoAluno;

    private String login;
    private String senha;
    private Usuario usuarioAutenticado;

    /**
     * Realiza a autenticação do usuário e redireciona para o portal compatível com o perfil.
     */
    public void entrar() {
        log.info("Tentando autenticar usuário no portal de acesso - Login: {}", login);

        try {
            usuarioAutenticado = usuarioService.autenticar(login, senha);

            if (usuarioAutenticado == null) {
                addMessage(FacesMessage.SEVERITY_ERROR, "Acesso negado", "Login ou senha inválidos.");
                return;
            }

            String token = sessaoPortalService.criarSessao(usuarioAutenticado);
            String destino = montarDestino(usuarioAutenticado, token);
            log.info("Usuário autenticado com sucesso - Perfil: {}, Destino: {}",
                    usuarioAutenticado.getPerfil(), destino);

            FacesContext.getCurrentInstance().getExternalContext().redirect(destino);
            FacesContext.getCurrentInstance().responseComplete();

        } catch (IOException e) {
            log.error("Erro ao redirecionar usuário autenticado: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Não foi possível redirecionar o usuário.");
        } catch (Exception e) {
            log.error("Erro ao autenticar usuário no portal de acesso: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao autenticar: " + e.getMessage());
        }
    }

    /**
     * Retorna uma descrição amigável do perfil selecionado após autenticação.
     */
    public String getDescricaoPerfilAutenticado() {
        if (usuarioAutenticado == null || usuarioAutenticado.getPerfil() == null) {
            return "Nenhum perfil autenticado.";
        }

        return switch (usuarioAutenticado.getPerfil()) {
            case ADMIN -> "Acesso administrativo liberado.";
            case PROFESSOR -> "Acesso do professor liberado.";
            case ALUNO -> "Acesso do aluno liberado.";
        };
    }

    private String montarDestino(Usuario usuario, String token) {
        if (usuario.getPerfil() == null) {
            throw new IllegalArgumentException("O usuário autenticado não possui perfil configurado");
        }

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return adicionarParametro(destinoAdministrativo, "token", token);
        }

        if (usuario.getPerfil() == PerfilUsuario.PROFESSOR) {
            return adicionarParametro(destinoProfessor, "token", token);
        }

        if (usuario.getPerfil() == PerfilUsuario.ALUNO) {
            String destinoComToken = adicionarParametro(destinoAluno, "token", token);
            return adicionarParametro(destinoComToken, "alunoId", usuario.getEntidadeId());
        }

        throw new IllegalArgumentException("Perfil de usuário não suportado para redirecionamento");
    }

    private String adicionarParametro(String destinoBase, String nomeParametro, String valorParametro) {
        if (valorParametro == null || valorParametro.isBlank()) {
            throw new IllegalArgumentException("O perfil autenticado exige uma entidade vinculada");
        }

        String separador = destinoBase.contains("?") ? "&" : "?";
        return destinoBase + separador + nomeParametro + "="
                + URLEncoder.encode(valorParametro, StandardCharsets.UTF_8);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }
}
