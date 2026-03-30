package br.com.unigoas.portal.administrativo.controller.jsf;

import br.com.unigoas.portal.commons.model.AlocacaoTurma;
import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.DiaSemanaAula;
import br.com.unigoas.portal.commons.model.Materia;
import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.Professor;
import br.com.unigoas.portal.commons.model.Turma;
import br.com.unigoas.portal.commons.model.Usuario;
import br.com.unigoas.portal.commons.service.AlocacaoTurmaService;
import br.com.unigoas.portal.commons.service.AlunoService;
import br.com.unigoas.portal.commons.service.CadastroAcessoService;
import br.com.unigoas.portal.commons.service.MateriaService;
import br.com.unigoas.portal.commons.service.ProfessorService;
import br.com.unigoas.portal.commons.service.TurmaService;
import br.com.unigoas.portal.commons.service.UsuarioService;
import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Managed Bean JSF para a área administrativa.
 */
@Component("administrativoBean")
@RequestScope
@Getter
@Setter
@Slf4j
public class AdministrativoBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @Autowired
    private transient AlunoService alunoService;

    @Autowired
    private transient ProfessorService professorService;

    @Autowired
    private transient UsuarioService usuarioService;

    @Autowired
    private transient CadastroAcessoService cadastroAcessoService;

    @Autowired
    private transient TurmaService turmaService;

    @Autowired
    private transient MateriaService materiaService;

    @Autowired
    private transient AlocacaoTurmaService alocacaoTurmaService;

    private String nomeAluno;
    private String matriculaAluno;
    private String emailAluno;
    private List<String> turmaIdsAluno = new ArrayList<>();

    private String nomeProfessor;
    private String emailProfessor;
    private String areaAtuacaoProfessor;

    private String nomeMateria;
    private String codigoMateria;
    private String descricaoMateria;
    private Integer cargaHorariaMateria;

    private String nomeTurma;
    private String cursoTurma;
    private String periodoTurma;

    private String loginUsuario;
    private String senhaUsuario;
    private PerfilUsuario perfilUsuario;
    private String entidadeVinculadaId;
    private String usuarioIdParaRemocao;

    private String turmaIdAlocacao;
    private String materiaIdAlocacao;
    private String professorIdAlocacao;
    private DiaSemanaAula diaSemanaAlocacao;

    private List<Aluno> alunos;
    private List<Professor> professores;
    private List<Usuario> usuarios;
    private List<Turma> turmas;
    private List<Materia> materias;
    private List<AlocacaoTurma> alocacoes;
    private List<ResumoAcesso> resumosAcesso;

    @PostConstruct
    public void init() {
        carregarDados();
    }

    public void carregarDados() {
        alunos = alunoService.listarTodos();
        professores = professorService.listarTodos();
        usuarios = usuarioService.listarTodos().stream()
                .sorted(Comparator.comparing(Usuario::getLogin, String.CASE_INSENSITIVE_ORDER))
                .toList();
        turmas = turmaService.listarTodos().stream()
                .sorted(Comparator.comparing(Turma::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
        materias = materiaService.listarTodos().stream()
                .sorted(Comparator.comparing(Materia::getNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
        alocacoes = alocacaoTurmaService.listarTodos();
        resumosAcesso = montarResumosAcesso(usuarios);
    }

    public void cadastrarAluno() {
        try {
            if (turmaIdsAluno == null || turmaIdsAluno.isEmpty()) {
                throw new IllegalArgumentException("Selecione ao menos uma turma para o aluno");
            }

            Aluno aluno = Aluno.builder()
                    .nome(nomeAluno)
                    .matricula(matriculaAluno)
                    .email(emailAluno)
                    .turmaIds(new ArrayList<>(turmaIdsAluno))
                    .build();

            alunoService.cadastrar(aluno);
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Aluno cadastrado com sucesso!");
            limparFormularioAluno();
            carregarDados();
        } catch (Exception e) {
            log.error("Erro ao cadastrar aluno no portal administrativo: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar aluno: " + e.getMessage());
        }
    }

    public void cadastrarProfessor() {
        try {
            Professor professor = Professor.builder()
                    .nome(nomeProfessor)
                    .email(emailProfessor)
                    .areaAtuacao(areaAtuacaoProfessor)
                    .build();

            professorService.cadastrar(professor);
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Professor cadastrado com sucesso!");
            limparFormularioProfessor();
            carregarDados();
        } catch (Exception e) {
            log.error("Erro ao cadastrar professor: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar professor: " + e.getMessage());
        }
    }

    public void cadastrarMateria() {
        try {
            Materia materia = Materia.builder()
                    .nome(nomeMateria)
                    .codigo(codigoMateria)
                    .descricao(descricaoMateria)
                    .cargaHoraria(cargaHorariaMateria)
                    .build();

            materiaService.cadastrar(materia);
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Matéria cadastrada com sucesso!");
            limparFormularioMateria();
            carregarDados();
        } catch (Exception e) {
            log.error("Erro ao cadastrar matéria: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar matéria: " + e.getMessage());
        }
    }

    public void cadastrarTurma() {
        try {
            Turma turma = Turma.builder()
                    .nome(nomeTurma)
                    .curso(cursoTurma)
                    .periodo(periodoTurma)
                    .build();

            turmaService.cadastrar(turma);
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Turma cadastrada com sucesso!");
            limparFormularioTurma();
            carregarDados();
        } catch (Exception e) {
            log.error("Erro ao cadastrar turma: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar turma: " + e.getMessage());
        }
    }

    public void cadastrarAlocacao() {
        try {
            AlocacaoTurma alocacao = AlocacaoTurma.builder()
                    .turmaId(turmaIdAlocacao)
                    .materiaId(materiaIdAlocacao)
                    .professorId(professorIdAlocacao)
                    .diaSemana(diaSemanaAlocacao)
                    .build();

            alocacaoTurmaService.cadastrar(alocacao);
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Alocação cadastrada com sucesso!");
            limparFormularioAlocacao();
            carregarDados();
        } catch (Exception e) {
            log.error("Erro ao cadastrar alocação: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar alocação: " + e.getMessage());
        }
    }

    public void cadastrarAcesso() {
        try {
            resolverEntidadeVinculadaSubmetida();

            Usuario usuario = Usuario.builder()
                    .login(loginUsuario)
                    .senha(senhaUsuario)
                    .perfil(perfilUsuario)
                    .entidadeId(entidadeVinculadaId)
                    .ativo(Boolean.TRUE)
                    .build();

            cadastroAcessoService.cadastrarUsuarioComVinculo(usuario);
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Acesso cadastrado com sucesso!");
            limparFormularioAcesso();
            carregarDados();
        } catch (Exception e) {
            log.error("Erro ao cadastrar acesso: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao cadastrar acesso: " + e.getMessage());
        }
    }

    private void resolverEntidadeVinculadaSubmetida() {
        if (entidadeVinculadaId != null && !entidadeVinculadaId.isBlank()) {
            return;
        }

        if (perfilUsuario == null) {
            return;
        }

        Map<String, String> parametros = FacesContext.getCurrentInstance()
                .getExternalContext()
                .getRequestParameterMap();

        if (perfilUsuario == PerfilUsuario.ALUNO) {
            entidadeVinculadaId = limparValorSubmetido(parametros.get("formAdministrativoAcessos:alunoVinculado_input"));
        } else if (perfilUsuario == PerfilUsuario.PROFESSOR) {
            entidadeVinculadaId = limparValorSubmetido(parametros.get("formAdministrativoAcessos:professorVinculado_input"));
        }
    }

    private String limparValorSubmetido(String valor) {
        if (valor == null) {
            return null;
        }

        String valorLimpo = valor.trim();
        return valorLimpo.isEmpty() ? null : valorLimpo;
    }

    public void criarAdministradorPadrao() {
        final String loginAdministrador = "admin";

        try {
            Usuario administradorExistente = usuarioService.buscarPorLogin(loginAdministrador);
            if (administradorExistente != null) {
                addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "O administrador padrão já está cadastrado.");
                return;
            }

            Usuario administrador = Usuario.builder()
                    .login(loginAdministrador)
                    .senha("admin123")
                    .perfil(PerfilUsuario.ADMIN)
                    .ativo(Boolean.TRUE)
                    .build();

            usuarioService.cadastrar(administrador);
            carregarDados();
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Administrador padrão criado com login admin.");
        } catch (Exception e) {
            log.error("Erro ao criar administrador padrão: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao criar administrador padrão: " + e.getMessage());
        }
    }

    public void removerAcesso(String usuarioId) {
        try {
            cadastroAcessoService.removerUsuarioComVinculo(usuarioId);
            carregarDados();
            addMessage(FacesMessage.SEVERITY_INFO, "Sucesso", "Acesso removido com sucesso!");
        } catch (Exception e) {
            log.error("Erro ao remover acesso: {}", e.getMessage(), e);
            addMessage(FacesMessage.SEVERITY_ERROR, "Erro", "Erro ao remover acesso: " + e.getMessage());
        }
    }

    public void removerAcessoSelecionado() {
        if (usuarioIdParaRemocao == null || usuarioIdParaRemocao.isBlank()) {
            addMessage(FacesMessage.SEVERITY_WARN, "Atenção", "Selecione um acesso para remover.");
            return;
        }

        removerAcesso(usuarioIdParaRemocao);
        usuarioIdParaRemocao = null;
    }

    public void aoAlterarPerfil() {
        entidadeVinculadaId = null;
    }

    public List<PerfilUsuario> getPerfisDisponiveis() {
        return Arrays.asList(PerfilUsuario.values());
    }

    public List<DiaSemanaAula> getDiasSemanaDisponiveis() {
        return Arrays.asList(DiaSemanaAula.values());
    }

    public boolean isPerfilAlunoSelecionado() {
        return perfilUsuario == PerfilUsuario.ALUNO;
    }

    public boolean isPerfilProfessorSelecionado() {
        return perfilUsuario == PerfilUsuario.PROFESSOR;
    }

    public boolean isPerfilComEntidadeVinculada() {
        return isPerfilAlunoSelecionado() || isPerfilProfessorSelecionado();
    }

    public List<Aluno> getAlunosDisponiveisParaAcesso() {
        if (alunos == null) {
            return List.of();
        }

        return alunos.stream()
                .filter(Objects::nonNull)
                .filter(aluno -> aluno.getUsuarioId() == null || aluno.getUsuarioId().isBlank())
                .toList();
    }

    public List<Professor> getProfessoresDisponiveisParaAcesso() {
        if (professores == null) {
            return List.of();
        }

        return professores.stream()
                .filter(Objects::nonNull)
                .filter(professor -> professor.getUsuarioId() == null || professor.getUsuarioId().isBlank())
                .toList();
    }

    public List<Usuario> getAcessosRemoviveis() {
        if (usuarios == null) {
            return List.of();
        }

        return usuarios.stream()
                .filter(Objects::nonNull)
                .filter(usuario -> usuario.getPerfil() != PerfilUsuario.ADMIN)
                .toList();
    }

    public String getDescricaoEntidadeVinculada(Usuario usuario) {
        if (usuario == null || usuario.getPerfil() == null) {
            return "Sem vínculo";
        }

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return "Acesso administrativo";
        }

        if (usuario.getEntidadeId() == null || usuario.getEntidadeId().isBlank()) {
            return "Sem vínculo";
        }

        if (usuario.getPerfil() == PerfilUsuario.ALUNO) {
            Aluno aluno = alunoService.buscarPorId(usuario.getEntidadeId());
            return aluno != null ? aluno.getNome() + " - " + aluno.getMatricula() : "Aluno não encontrado";
        }

        if (usuario.getPerfil() == PerfilUsuario.PROFESSOR) {
            Professor professor = professorService.buscarPorId(usuario.getEntidadeId());
            return professor != null ? professor.getNome() : "Professor não encontrado";
        }

        return "Sem vínculo";
    }

    public String descricaoEntidadeVinculada(Usuario usuario) {
        return getDescricaoEntidadeVinculada(usuario);
    }

    public String getDescricaoUsuarioVinculado(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            return "Sem vínculo";
        }

        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        return usuario != null ? usuario.getLogin() : "Usuário não encontrado";
    }

    public String descricaoUsuarioVinculado(String usuarioId) {
        return getDescricaoUsuarioVinculado(usuarioId);
    }

    public String getDescricaoTurmaAluno(Aluno aluno) {
        if (aluno == null) {
            return "Sem turmas vinculadas";
        }

        List<String> turmasAluno = alunoService.obterTurmaNomes(aluno);
        if (turmasAluno.isEmpty()) {
            return "Sem turmas vinculadas";
        }

        return String.join(", ", turmasAluno);
    }

    public String descricaoTurmaAluno(Aluno aluno) {
        return getDescricaoTurmaAluno(aluno);
    }

    private List<ResumoAcesso> montarResumosAcesso(List<Usuario> usuariosCadastrados) {
        List<ResumoAcesso> resumos = new ArrayList<>();

        if (usuariosCadastrados == null) {
            return resumos;
        }

        for (Usuario usuario : usuariosCadastrados) {
            resumos.add(new ResumoAcesso(
                    usuario.getLogin(),
                    usuario.getId(),
                    usuario.getPerfil() != null ? usuario.getPerfil().name() : "Sem perfil",
                    getDescricaoEntidadeVinculada(usuario),
                    Boolean.TRUE.equals(usuario.getAtivo()) ? "Ativo" : "Inativo"
            ));
        }

        return resumos;
    }

    private void limparFormularioAluno() {
        nomeAluno = null;
        matriculaAluno = null;
        emailAluno = null;
        turmaIdsAluno = new ArrayList<>();
    }

    private void limparFormularioProfessor() {
        nomeProfessor = null;
        emailProfessor = null;
        areaAtuacaoProfessor = null;
    }

    private void limparFormularioMateria() {
        nomeMateria = null;
        codigoMateria = null;
        descricaoMateria = null;
        cargaHorariaMateria = null;
    }

    private void limparFormularioTurma() {
        nomeTurma = null;
        cursoTurma = null;
        periodoTurma = null;
    }

    private void limparFormularioAlocacao() {
        turmaIdAlocacao = null;
        materiaIdAlocacao = null;
        professorIdAlocacao = null;
        diaSemanaAlocacao = null;
    }

    private void limparFormularioAcesso() {
        loginUsuario = null;
        senhaUsuario = null;
        perfilUsuario = null;
        entidadeVinculadaId = null;
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, summary, detail));
    }

    @Getter
    public static class ResumoAcesso implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String login;
        private final String usuarioId;
        private final String perfil;
        private final String vinculo;
        private final String situacao;

        private ResumoAcesso(String login, String usuarioId, String perfil, String vinculo, String situacao) {
            this.login = login;
            this.usuarioId = usuarioId;
            this.perfil = perfil;
            this.vinculo = vinculo;
            this.situacao = situacao;
        }
    }
}
