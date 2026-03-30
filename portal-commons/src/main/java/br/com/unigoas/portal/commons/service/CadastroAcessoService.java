package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.PerfilUsuario;
import br.com.unigoas.portal.commons.model.Professor;
import br.com.unigoas.portal.commons.model.Usuario;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Service responsável por coordenar o cadastro de acesso
 * e a vinculação do usuário com a entidade de negócio.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CadastroAcessoService {

    private final UsuarioService usuarioService;
    private final AlunoService alunoService;
    private final ProfessorService professorService;

    /**
     * Cadastra um usuário e, quando necessário, vincula ao aluno ou professor selecionado.
     */
    public Usuario cadastrarUsuarioComVinculo(Usuario usuario) {
        log.info("Iniciando cadastro de acesso - Login: {}, Perfil: {}", usuario.getLogin(), usuario.getPerfil());

        validarEntidadeVinculada(usuario);

        Usuario usuarioSalvo = usuarioService.cadastrar(usuario);

        if (usuarioSalvo.getPerfil() == PerfilUsuario.ALUNO) {
            vincularAluno(usuarioSalvo.getEntidadeId(), usuarioSalvo.getId());
        } else if (usuarioSalvo.getPerfil() == PerfilUsuario.PROFESSOR) {
            vincularProfessor(usuarioSalvo.getEntidadeId(), usuarioSalvo.getId());
        }

        log.info("Cadastro de acesso concluído com sucesso - Usuário ID: {}", usuarioSalvo.getId());
        return usuarioSalvo;
    }

    /**
     * Remove um acesso e desfaz o vínculo com aluno ou professor, permitindo novo cadastro depois.
     */
    public void removerUsuarioComVinculo(String usuarioId) {
        Usuario usuario = usuarioService.buscarPorId(usuarioId);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuário não encontrado para remoção");
        }

        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            throw new IllegalArgumentException("O acesso administrativo não pode ser removido por esta tela");
        }

        if (usuario.getPerfil() == PerfilUsuario.ALUNO) {
            desvincularAluno(usuario.getEntidadeId());
        } else if (usuario.getPerfil() == PerfilUsuario.PROFESSOR) {
            desvincularProfessor(usuario.getEntidadeId());
        }

        usuarioService.remover(usuarioId);
        log.info("Acesso removido com sucesso - Usuário ID: {}", usuarioId);
    }

    private void validarEntidadeVinculada(Usuario usuario) {
        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            usuario.setEntidadeId(null);
            return;
        }

        if (usuario.getEntidadeId() == null || usuario.getEntidadeId().isBlank()) {
            throw new IllegalArgumentException("Selecione a entidade vinculada para este perfil");
        }

        if (usuario.getPerfil() == PerfilUsuario.ALUNO) {
            Aluno aluno = alunoService.buscarPorId(usuario.getEntidadeId());
            if (aluno == null) {
                throw new IllegalArgumentException("Aluno não encontrado para vincular o acesso");
            }

            if (aluno.getUsuarioId() != null && !aluno.getUsuarioId().isBlank()) {
                throw new IllegalArgumentException("Este aluno já possui um usuário vinculado");
            }
        }

        if (usuario.getPerfil() == PerfilUsuario.PROFESSOR) {
            Professor professor = professorService.buscarPorId(usuario.getEntidadeId());
            if (professor == null) {
                throw new IllegalArgumentException("Professor não encontrado para vincular o acesso");
            }

            if (professor.getUsuarioId() != null && !professor.getUsuarioId().isBlank()) {
                throw new IllegalArgumentException("Este professor já possui um usuário vinculado");
            }
        }
    }

    private void vincularAluno(String alunoId, String usuarioId) {
        Aluno aluno = alunoService.buscarPorId(alunoId);
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado para concluir a vinculação");
        }

        aluno.setUsuarioId(usuarioId);
        alunoService.atualizar(aluno);
        log.info("Usuário vinculado ao aluno - Aluno ID: {}, Usuário ID: {}", alunoId, usuarioId);
    }

    private void vincularProfessor(String professorId, String usuarioId) {
        Professor professor = professorService.buscarPorId(professorId);
        if (professor == null) {
            throw new IllegalArgumentException("Professor não encontrado para concluir a vinculação");
        }

        professor.setUsuarioId(usuarioId);
        professorService.atualizar(professor);
        log.info("Usuário vinculado ao professor - Professor ID: {}, Usuário ID: {}", professorId, usuarioId);
    }

    private void desvincularAluno(String alunoId) {
        if (alunoId == null || alunoId.isBlank()) {
            return;
        }

        Aluno aluno = alunoService.buscarPorId(alunoId);
        if (aluno == null) {
            return;
        }

        aluno.setUsuarioId(null);
        alunoService.atualizar(aluno);
        log.info("Vínculo removido do aluno - Aluno ID: {}", alunoId);
    }

    private void desvincularProfessor(String professorId) {
        if (professorId == null || professorId.isBlank()) {
            return;
        }

        Professor professor = professorService.buscarPorId(professorId);
        if (professor == null) {
            return;
        }

        professor.setUsuarioId(null);
        professorService.atualizar(professor);
        log.info("Vínculo removido do professor - Professor ID: {}", professorId);
    }
}
