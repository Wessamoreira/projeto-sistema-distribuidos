package br.com.unigoas.portal.professor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação Spring Boot do Portal do Professor.
 * Porta: 8080
 * Funcionalidades: Cadastro de alunos e lançamento de notas.
 */
@SpringBootApplication(scanBasePackages = {"br.com.unigoas.portal"})
public class PortalProfessorApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalProfessorApplication.class, args);
    }
}
