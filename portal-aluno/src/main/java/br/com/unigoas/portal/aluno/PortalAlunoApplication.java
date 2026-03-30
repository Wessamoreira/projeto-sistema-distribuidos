package br.com.unigoas.portal.aluno;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação Spring Boot do Portal do Aluno.
 * Porta: 8081
 * Funcionalidades: Consulta de boletim.
 */
@SpringBootApplication(scanBasePackages = {"br.com.unigoas.portal"})
public class PortalAlunoApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalAlunoApplication.class, args);
    }
}
