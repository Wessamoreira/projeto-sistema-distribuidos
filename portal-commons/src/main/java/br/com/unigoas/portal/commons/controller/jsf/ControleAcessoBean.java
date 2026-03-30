package br.com.unigoas.portal.commons.controller.jsf;

import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.SessaoPortal;
import br.com.unigoas.portal.commons.model.Usuario;
import br.com.unigoas.portal.commons.service.SessaoPortalService;
import br.com.unigoas.portal.commons.service.UsuarioService;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.io.IOException;
import java.io.Serializable;

/**
 * Controla a autenticação local de cada portal usando um token compartilhado no Redis.
 */
@Component("controleAcessoBean")
@SessionScope
@Getter
@Slf4j
public class ControleAcessoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private final SessaoPortalService sessaoPortalService;
    private final UsuarioService usuarioService;

    @Value("${portal.redirecionamento.acesso:http://localhost:8083/acesso.xhtml}")
    private String destinoAcesso;

    private String tokenSessao;
    private Usuario usuarioLogado;

    public ControleAcessoBean(SessaoPortalService sessaoPortalService, UsuarioService usuarioService) {
        this.sessaoPortalService = sessaoPortalService;
        this.usuarioService = usuarioService;
    }

    public void garantirAdministrador() {
        garantirAcesso(PerfilUsuario.ADMIN);
    }

    public void garantirProfessor() {
        garantirAcesso(PerfilUsuario.PROFESSOR);
    }

    public void garantirAluno() {
        garantirAcesso(PerfilUsuario.ALUNO);
    }

    public void logout() {
        encerrarSessaoLocal();
        ContextoRequisicao contextoRequisicao = obterContextoRequisicao();
        redirecionarParaLogin(contextoRequisicao != null ? contextoRequisicao.response() : null);
    }

    public boolean isAutenticado() {
        return usuarioLogado != null;
    }

    public String getLoginUsuario() {
        return usuarioLogado != null ? usuarioLogado.getLogin() : "";
    }

    public String getPerfilUsuario() {
        return usuarioLogado != null && usuarioLogado.getPerfil() != null
                ? usuarioLogado.getPerfil().name()
                : "";
    }

    private void garantirAcesso(PerfilUsuario perfilEsperado) {
        ContextoRequisicao contextoRequisicao = obterContextoRequisicao();
        if (contextoRequisicao == null || contextoRequisicao.response() == null || contextoRequisicao.response().isCommitted()) {
            return;
        }

        Usuario usuario = resolverUsuarioAutenticado(contextoRequisicao.request());
        if (usuario == null) {
            redirecionarParaLogin(contextoRequisicao.response());
            return;
        }

        if (usuario.getPerfil() != perfilEsperado) {
            log.warn("Acesso negado ao perfil {} com usuário {}", perfilEsperado, usuario.getLogin());
            encerrarSessaoLocal();
            redirecionarParaLogin(contextoRequisicao.response());
        }
    }

    private Usuario resolverUsuarioAutenticado(HttpServletRequest request) {
        String tokenRecebido = request != null ? request.getParameter("token") : null;
        if (tokenRecebido != null && !tokenRecebido.isBlank()) {
            return restaurarUsuarioPorToken(tokenRecebido);
        }

        if (tokenSessao != null && !tokenSessao.isBlank()) {
            return restaurarUsuarioPorToken(tokenSessao);
        }

        limparEstadoLocal();
        return null;
    }

    private Usuario restaurarUsuarioPorToken(String token) {
        SessaoPortal sessao = sessaoPortalService.buscarPorToken(token);
        if (sessao == null) {
            limparEstadoLocal();
            return null;
        }

        Usuario usuario = usuarioService.buscarPorId(sessao.getUsuarioId());
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())) {
            sessaoPortalService.invalidarSessao(token);
            limparEstadoLocal();
            return null;
        }

        tokenSessao = token;
        usuarioLogado = usuario;
        sessaoPortalService.renovarSessao(token);
        return usuario;
    }

    private void encerrarSessaoLocal() {
        if (tokenSessao != null && !tokenSessao.isBlank()) {
            sessaoPortalService.invalidarSessao(tokenSessao);
        }

        ContextoRequisicao contextoRequisicao = obterContextoRequisicao();
        if (contextoRequisicao != null && contextoRequisicao.request() != null) {
            try {
                HttpSession sessaoHttp = contextoRequisicao.request().getSession(false);
                if (sessaoHttp != null) {
                    sessaoHttp.invalidate();
                }
            } catch (IllegalStateException ignored) {
                log.debug("Sessão HTTP já estava invalidada");
            }
        }

        limparEstadoLocal();
    }

    private void limparEstadoLocal() {
        tokenSessao = null;
        usuarioLogado = null;
    }

    private void redirecionarParaLogin(HttpServletResponse response) {
        FacesContext facesContext = FacesContext.getCurrentInstance();
        if (facesContext != null) {
            ExternalContext externalContext = facesContext.getExternalContext();
            if (externalContext != null && !externalContext.isResponseCommitted()) {
                try {
                    externalContext.redirect(destinoAcesso);
                    facesContext.responseComplete();
                } catch (IOException e) {
                    log.error("Não foi possível redirecionar para o portal de acesso", e);
                }
            }
            return;
        }

        if (response == null || response.isCommitted()) {
            return;
        }

        try {
            response.sendRedirect(destinoAcesso);
        } catch (IOException e) {
            log.error("Não foi possível redirecionar para o portal de acesso", e);
        }
    }

    private ContextoRequisicao obterContextoRequisicao() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributosServlet)) {
            return null;
        }

        return new ContextoRequisicao(atributosServlet.getRequest(), atributosServlet.getResponse());
    }

    private record ContextoRequisicao(HttpServletRequest request, HttpServletResponse response) {
    }
}
