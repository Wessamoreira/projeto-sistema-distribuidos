package br.com.unigoas.portal.aluno.controller.jsf;

import br.com.unigoas.portal.commons.controller.jsf.ControleAcessoBean;
import br.com.unigoas.portal.commons.model.AlocacaoTurma;
import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.Nota;
import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.service.AlocacaoTurmaService;
import br.com.unigoas.portal.commons.service.AlunoService;
import br.com.unigoas.portal.commons.service.NotaService;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Managed Bean JSF para a tela do Aluno.
 */
@Component("alunoBean")
@Scope(value = "view", proxyMode = ScopedProxyMode.TARGET_CLASS)
@Getter
@Setter
@Slf4j
public class AlunoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private transient AlunoService alunoService;

    @Autowired
    private transient NotaService notaService;

    @Autowired
    private transient AlocacaoTurmaService alocacaoTurmaService;

    @Autowired
    private transient ControleAcessoBean controleAcessoBean;

    private String alunoIdBusca;
    private Aluno alunoEncontrado;
    private List<ResumoMateriaAluno> materiasVinculadas;
    private String alocacaoIdSelecionada;
    private ResumoMateriaAluno materiaSelecionada;
    private Double mediaGeral;

    @PostConstruct
    public void init() {
        materiasVinculadas = new ArrayList<>();
        mediaGeral = 0.0;
        carregarAlunoPorParametro();
    }

    public void consultarBoletim() {
        carregarBoletim(true);
    }

    public void abrirMateria(String alocacaoId) {
        alocacaoIdSelecionada = alocacaoId;
        atualizarMateriaSelecionada();
    }

    public void prepararAlunoAutenticado() {
        if (!isAlunoAutenticado()) {
            return;
        }

        alunoIdBusca = controleAcessoBean.getUsuarioLogado().getEntidadeId();
        carregarBoletim(false);
    }

    public boolean isAlunoSelecionado() {
        return alunoEncontrado != null;
    }

    public boolean isAlunoAutenticado() {
        return controleAcessoBean.isAutenticado()
                && controleAcessoBean.getUsuarioLogado() != null
                && controleAcessoBean.getUsuarioLogado().getPerfil() == PerfilUsuario.ALUNO;
    }

    public String getDescricaoAlunoAutenticado() {
        if (!isAlunoAutenticado()) {
            return "";
        }

        Aluno aluno = alunoService.buscarPorId(controleAcessoBean.getUsuarioLogado().getEntidadeId());
        return aluno != null ? aluno.getNome() + " - " + aluno.getMatricula() : controleAcessoBean.getLoginUsuario();
    }

    public String getNomeTurmaAluno() {
        if (alunoEncontrado == null) {
            return "Sem turmas vinculadas";
        }

        List<String> turmasAluno = alunoService.obterTurmaNomes(alunoEncontrado);
        if (turmasAluno.isEmpty()) {
            return "Sem turmas vinculadas";
        }

        return String.join(", ", turmasAluno);
    }

    public String getSituacao(Double media) {
        if (media == null) {
            return "Aguardando lançamento";
        }
        return media >= 6.0 ? "Aprovado" : "Reprovado";
    }

    private void carregarBoletim(boolean exibirMensagens) {
        if (isAlunoAutenticado()) {
            alunoIdBusca = controleAcessoBean.getUsuarioLogado().getEntidadeId();
        }

        alunoEncontrado = null;
        materiasVinculadas = new ArrayList<>();
        materiaSelecionada = null;
        mediaGeral = 0.0;

        if (alunoIdBusca == null || alunoIdBusca.isBlank()) {
            if (exibirMensagens) {
                addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Nenhum aluno autenticado foi encontrado.");
            }
            return;
        }

        try {
            alunoEncontrado = alunoService.buscarPorId(alunoIdBusca);
            if (alunoEncontrado == null) {
                addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Aluno não encontrado.");
                return;
            }

            List<Nota> notas = notaService.consultarBoletim(alunoIdBusca);
            Map<String, Nota> notasPorAlocacao = notas.stream()
                    .collect(Collectors.toMap(Nota::getAlocacaoId, Function.identity(), (atual, ignorar) -> atual));

            List<String> turmaIds = alunoService.obterTurmaIds(alunoEncontrado);
            List<AlocacaoTurma> alocacoes = turmaIds.stream()
                    .flatMap(turmaId -> alocacaoTurmaService.listarPorTurma(turmaId).stream())
                    .collect(Collectors.toMap(
                            AlocacaoTurma::getId,
                            Function.identity(),
                            (atual, ignorar) -> atual,
                            LinkedHashMap::new
                    ))
                    .values()
                    .stream()
                    .sorted(Comparator.comparing((AlocacaoTurma alocacao) -> alocacao.getDiaSemana().ordinal())
                            .thenComparing(AlocacaoTurma::getTurmaNome, String.CASE_INSENSITIVE_ORDER)
                            .thenComparing(AlocacaoTurma::getMateriaNome, String.CASE_INSENSITIVE_ORDER))
                    .toList();

            materiasVinculadas = alocacoes.stream()
                    .map(alocacao -> {
                        Nota nota = notasPorAlocacao.get(alocacao.getId());
                        return new ResumoMateriaAluno(
                                alocacao.getId(),
                                alocacao.getDiaSemana().getDescricao(),
                                alocacao.getTurmaNome(),
                                alocacao.getMateriaNome(),
                                alocacao.getProfessorNome(),
                                nota != null ? nota.getA1() : null,
                                nota != null ? nota.getA2() : null,
                                nota != null ? nota.getMediaFinal() : null
                        );
                    })
                    .toList();

            mediaGeral = materiasVinculadas.stream()
                    .map(ResumoMateriaAluno::getMediaFinal)
                    .filter(java.util.Objects::nonNull)
                    .mapToDouble(Double::doubleValue)
                    .average()
                    .orElse(0.0);
            mediaGeral = Math.round(mediaGeral * 100.0) / 100.0;
            atualizarMateriaSelecionada();

            if (exibirMensagens) {
                addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Boletim carregado com sucesso.");
            }
        } catch (Exception e) {
            log.error("Erro ao consultar boletim: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao consultar boletim: " + e.getMessage());
        }
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    private void carregarAlunoPorParametro() {
        String alunoIdParametro = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap()
                .get("alunoId");

        if (alunoIdParametro == null || alunoIdParametro.isBlank()) {
            return;
        }

        alunoIdBusca = alunoIdParametro;
        carregarBoletim(false);
    }

    private void atualizarMateriaSelecionada() {
        if (materiasVinculadas == null || materiasVinculadas.isEmpty()) {
            materiaSelecionada = null;
            alocacaoIdSelecionada = null;
            return;
        }

        if (alocacaoIdSelecionada == null || alocacaoIdSelecionada.isBlank()) {
            materiaSelecionada = materiasVinculadas.get(0);
            alocacaoIdSelecionada = materiaSelecionada.getAlocacaoId();
            return;
        }

        materiaSelecionada = materiasVinculadas.stream()
                .filter(materia -> alocacaoIdSelecionada.equals(materia.getAlocacaoId()))
                .findFirst()
                .orElse(materiasVinculadas.get(0));

        alocacaoIdSelecionada = materiaSelecionada.getAlocacaoId();
    }

    @Getter
    public static class ResumoMateriaAluno implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String alocacaoId;
        private final String diaSemana;
        private final String turma;
        private final String materia;
        private final String professor;
        private final Double a1;
        private final Double a2;
        private final Double mediaFinal;

        public ResumoMateriaAluno(String alocacaoId, String diaSemana, String turma, String materia, String professor, Double a1, Double a2, Double mediaFinal) {
            this.alocacaoId = alocacaoId;
            this.diaSemana = diaSemana;
            this.turma = turma;
            this.materia = materia;
            this.professor = professor;
            this.a1 = a1;
            this.a2 = a2;
            this.mediaFinal = mediaFinal;
        }
    }
}
