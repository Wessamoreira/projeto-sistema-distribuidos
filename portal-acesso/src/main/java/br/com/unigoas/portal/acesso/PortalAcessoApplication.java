package br.com.unigoas.portal.acesso;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação Spring Boot do Portal de Acesso.
 * Porta: 8083
 * Funcionalidades: autenticação e redirecionamento por perfil.
 */
@SpringBootApplication(scanBasePackages = {"br.com.unigoas.portal"})
public class PortalAcessoApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalAcessoApplication.class, args);
    }
}
