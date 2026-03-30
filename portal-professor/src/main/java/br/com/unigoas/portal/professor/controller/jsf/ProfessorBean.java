package br.com.unigoas.portal.professor.controller.jsf;

import br.com.unigoas.portal.commons.controller.jsf.ControleAcessoBean;
import br.com.unigoas.portal.commons.model.AlocacaoTurma;
import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.Nota;
import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.Professor;
import br.com.unigoas.portal.commons.service.AlocacaoTurmaService;
import br.com.unigoas.portal.commons.service.AlunoService;
import br.com.unigoas.portal.commons.service.NotaService;
import br.com.unigoas.portal.commons.service.ProfessorService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Managed Bean JSF para a tela do Professor.
 */
@Component("professorBean")
@Scope(value = "view", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
@Slf4j
public class ProfessorBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private transient AlunoService alunoService;

    @Autowired
    private transient NotaService notaService;

    @Autowired
    private transient ProfessorService professorService;

    @Autowired
    private transient AlocacaoTurmaService alocacaoTurmaService;

    @Autowired
    private transient ControleAcessoBean controleAcessoBean;

    private List<AlocacaoTurma> alocacoesProfessor;
    private String alocacaoIdSelecionada;
    private AlocacaoTurma alocacaoSelecionada;
    private List<LancamentoAluno> lancamentos;

    @PostConstruct
    public void init() {
        alocacoesProfessor = new ArrayList<>();
        lancamentos = new ArrayList<>();
        carregarContextoProfessor();
    }

    public void prepararProfessorAutenticado() {
        carregarContextoProfessor();
    }

    public void abrirAlocacao(String alocacaoId) {
        alocacaoIdSelecionada = alocacaoId;
        carregarLancamentos();
    }

    public void salvarNotas(LancamentoAluno lancamento) {
        salvarLancamento(lancamento, true, true, "Notas");
    }

    public void salvarA1(LancamentoAluno lancamento) {
        salvarLancamento(lancamento, true, false, "A1");
    }

    public void salvarA2(LancamentoAluno lancamento) {
        salvarLancamento(lancamento, false, true, "A2");
    }

    private void salvarLancamento(LancamentoAluno lancamento, boolean incluirA1, boolean incluirA2, String descricao) {
        if (lancamento == null || alocacaoSelecionada == null) {
            addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Selecione uma turma/disciplina para lançar as notas.");
            return;
        }

        try {
            log.info("Preparando salvamento {} - Aluno: {}, A1 recebida: {}, A2 recebida: {}",
                    descricao, lancamento.getAlunoId(), lancamento.getA1(), lancamento.getA2());

            Nota nota = Nota.builder()
                    .alunoId(lancamento.getAlunoId())
                    .alocacaoId(alocacaoSelecionada.getId())
                    .a1(incluirA1 ? lancamento.getA1() : null)
                    .a2(incluirA2 ? lancamento.getA2() : null)
                    .build();

            Nota notaSalva = notaService.lancar(nota);
            lancamento.setA1(notaSalva.getA1());
            lancamento.setA2(notaSalva.getA2());
            lancamento.setMediaFinal(notaSalva.getMediaFinal());
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", descricao + " salva(s) para " + lancamento.getAlunoNome() + ".");
            carregarLancamentos();
        } catch (Exception e) {
            log.error("Erro ao salvar {} do aluno {}: {}", descricao, lancamento.getAlunoId(), e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", e.getMessage());
        }
    }

    public boolean isProfessorAutenticado() {
        return controleAcessoBean.isAutenticado()
                && controleAcessoBean.getUsuarioLogado() != null
                && controleAcessoBean.getUsuarioLogado().getPerfil() == PerfilUsuario.PROFESSOR;
    }

    public String getDescricaoProfessorAutenticado() {
        if (!isProfessorAutenticado()) {
            return "";
        }

        Professor professor = professorService.buscarPorId(controleAcessoBean.getUsuarioLogado().getEntidadeId());
        return professor != null
                ? professor.getNome() + " - " + professor.getAreaAtuacao()
                : controleAcessoBean.getLoginUsuario();
    }

    public String getDescricaoAlocacaoSelecionada() {
        if (alocacaoSelecionada == null) {
            return "";
        }

        return alocacaoSelecionada.getMateriaNome() + " - "
                + alocacaoSelecionada.getTurmaNome() + " - "
                + alocacaoSelecionada.getDiaSemana().getDescricao();
    }

    private void carregarContextoProfessor() {
        carregarAlocacoesProfessor();

        if ((alocacaoIdSelecionada == null || alocacaoIdSelecionada.isBlank()) && !alocacoesProfessor.isEmpty()) {
            alocacaoIdSelecionada = alocacoesProfessor.get(0).getId();
        }

        carregarLancamentos();
    }

    private void carregarAlocacoesProfessor() {
        if (!isProfessorAutenticado()) {
            alocacoesProfessor = new ArrayList<>();
            return;
        }

        String professorId = controleAcessoBean.getUsuarioLogado().getEntidadeId();
        alocacoesProfessor = alocacaoTurmaService.listarPorProfessor(professorId).stream()
                .sorted(Comparator.comparing((AlocacaoTurma alocacao) -> alocacao.getDiaSemana().ordinal())
                        .thenComparing(AlocacaoTurma::getTurmaNome, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(AlocacaoTurma::getMateriaNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void carregarLancamentos() {
        lancamentos = new ArrayList<>();
        alocacaoSelecionada = null;

        if (alocacaoIdSelecionada == null || alocacaoIdSelecionada.isBlank()) {
            return;
        }

        alocacaoSelecionada = alocacaoTurmaService.buscarPorId(alocacaoIdSelecionada);
        if (alocacaoSelecionada == null) {
            return;
        }

        List<Aluno> alunosDaTurma = alunoService.listarPorTurma(alocacaoSelecionada.getTurmaId());
        Map<String, Nota> notasExistentes = notaService.consultarPorAlocacao(alocacaoIdSelecionada).stream()
                .collect(Collectors.toMap(Nota::getAlunoId, Function.identity(), (atual, ignorar) -> atual));

        lancamentos = alunosDaTurma.stream()
                .map(aluno -> {
                    Nota nota = notasExistentes.get(aluno.getId());
                    return new LancamentoAluno(
                            aluno.getId(),
                            aluno.getNome(),
                            aluno.getMatricula(),
                            nota != null ? nota.getA1() : null,
                            nota != null ? nota.getA2() : null,
                            nota != null ? nota.getMediaFinal() : null
                    );
                })
                .sorted(Comparator.comparing(LancamentoAluno::getAlunoNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    @Getter
    @Setter
    public static class LancamentoAluno implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String alunoId;
        private final String alunoNome;
        private final String matricula;
        private Double a1;
        private Double a2;
        private Double mediaFinal;

        public LancamentoAluno(String alunoId, String alunoNome, String matricula, Double a1, Double a2, Double mediaFinal) {
            this.alunoId = alunoId;
            this.alunoNome = alunoNome;
            this.matricula = matricula;
            this.a1 = a1;
            this.a2 = a2;
            this.mediaFinal = mediaFinal;
        }
    }
}
