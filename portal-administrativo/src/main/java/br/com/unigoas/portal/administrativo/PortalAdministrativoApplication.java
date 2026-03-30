package br.com.unigoas.portal.administrativo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação Spring Boot do Portal Administrativo.
 * Porta: 8082
 * Funcionalidades: cadastro de alunos, professores e acessos.
 */
@SpringBootApplication(scanBasePackages = {"br.com.unigoas.portal"})
public class PortalAdministrativoApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalAdministrativoApplication.class, args);
    }
}
