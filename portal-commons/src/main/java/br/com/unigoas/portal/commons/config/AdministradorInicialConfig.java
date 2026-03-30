package br.com.unigoas.portal.commons.config;

import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.Usuario;
import br.com.unigoas.portal.commons.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Garante um acesso administrativo inicial para facilitar a demonstração do sistema.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AdministradorInicialConfig implements ApplicationRunner {

    private final UsuarioService usuarioService;

    @Value("${portal.admin-inicial.habilitado:true}")
    private boolean administradorInicialHabilitado;

    @Value("${portal.admin-inicial.login:admin}")
    private String loginAdministradorInicial;

    @Value("${portal.admin-inicial.senha:admin123}")
    private String senhaAdministradorInicial;

    @Override
    public void run(ApplicationArguments args) {
        if (!administradorInicialHabilitado) {
            log.info("Criação automática do administrador inicial desabilitada");
            return;
        }

        Usuario administradorExistente = usuarioService.buscarPorLogin(loginAdministradorInicial);
        if (administradorExistente != null) {
            log.info("Administrador inicial já disponível - Login: {}", administradorExistente.getLogin());
            return;
        }

        Usuario administradorInicial = Usuario.builder()
                .login(loginAdministradorInicial)
                .senha(senhaAdministradorInicial)
                .perfil(PerfilUsuario.ADMIN)
                .ativo(Boolean.TRUE)
                .build();

        usuarioService.cadastrar(administradorInicial);
        log.info("Administrador inicial criado com sucesso - Login: {}", loginAdministradorInicial);
    }
}
