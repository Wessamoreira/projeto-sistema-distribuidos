package br.com.unigoas.portal.commons.service;

import br.com.unigoas.portal.commons.model.AlocacaoTurma;
import br.com.unigoas.portal.commons.model.Aluno;
import br.com.unigoas.portal.commons.model.Nota;
import br.com.unigoas.portal.commons.repository.NotaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/**
 * Service responsável pelas regras de negócio de Nota.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NotaService {

    private final NotaRepository notaRepository;
    private final NotificacaoService notificacaoService;
    private final AlunoService alunoService;
    private final AlocacaoTurmaService alocacaoTurmaService;

    public Nota lancar(Nota nota) {
        log.info("Iniciando lançamento de nota - AlunoId: {}, AlocacaoId: {}", nota.getAlunoId(), nota.getAlocacaoId());

        if (nota.getAlunoId() == null || nota.getAlunoId().isBlank()) {
            throw new IllegalArgumentException("Selecione o aluno para lançar a nota");
        }
        if (nota.getAlocacaoId() == null || nota.getAlocacaoId().isBlank()) {
            throw new IllegalArgumentException("Selecione a turma/disciplina para lançar a nota");
        }

        Aluno aluno = alunoService.buscarPorId(nota.getAlunoId());
        if (aluno == null) {
            throw new IllegalArgumentException("Aluno não encontrado");
        }

        AlocacaoTurma alocacao = alocacaoTurmaService.buscarPorId(nota.getAlocacaoId());
        if (alocacao == null) {
            throw new IllegalArgumentException("Alocação acadêmica não encontrada");
        }

        if (!alunoService.pertenceATurma(aluno, alocacao.getTurmaId())) {
            throw new IllegalArgumentException("O aluno não pertence à turma selecionada");
        }

        Nota notaExistente = notaRepository.findByAlunoIdAndAlocacaoId(nota.getAlunoId(), nota.getAlocacaoId());
        Double a1Final = nota.getA1() != null ? nota.getA1() : notaExistente != null ? notaExistente.getA1() : null;
        Double a2Final = nota.getA2() != null ? nota.getA2() : notaExistente != null ? notaExistente.getA2() : null;

        if (a1Final == null && a2Final == null) {
            throw new IllegalArgumentException("Informe ao menos A1 ou A2");
        }

        validarFaixa(a1Final, "A1");
        validarFaixa(a2Final, "A2");

        nota.setAlunoNome(aluno.getNome());
        nota.setTurmaId(alocacao.getTurmaId());
        nota.setTurmaNome(alocacao.getTurmaNome());
        nota.setMateriaId(alocacao.getMateriaId());
        nota.setMateriaNome(alocacao.getMateriaNome());
        nota.setProfessorId(alocacao.getProfessorId());
        nota.setProfessorNome(alocacao.getProfessorNome());
        nota.setA1(a1Final);
        nota.setA2(a2Final);
        nota.setMediaFinal(calcularMediaFinal(a1Final, a2Final));
        nota.setDataLancamento(LocalDateTime.now());

        Nota notaSalva = notaRepository.save(nota);
        log.info("Nota lançada com sucesso - Aluno: {}, Matéria: {}, Média: {}",
                notaSalva.getAlunoNome(), notaSalva.getMateriaNome(), notaSalva.getMediaFinal());

        notificacaoService.publicarNotaLancada(notaSalva);
        return notaSalva;
    }

    public Nota buscarPorAlunoEAlocacao(String alunoId, String alocacaoId) {
        return notaRepository.findByAlunoIdAndAlocacaoId(alunoId, alocacaoId);
    }

    public Nota buscarPorAlunoEDisciplina(String alunoId, String disciplina) {
        return consultarBoletim(alunoId).stream()
                .filter(nota -> nota.getMateriaNome() != null)
                .filter(nota -> nota.getMateriaNome().equalsIgnoreCase(disciplina))
                .findFirst()
                .orElse(null);
    }

    public List<Nota> consultarBoletim(String alunoId) {
        log.info("Consultando boletim do aluno - AlunoId: {}", alunoId);
        return notaRepository.findAllByAlunoId(alunoId).stream()
                .sorted(Comparator.comparing(Nota::getMateriaNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Nota> consultarPorAlocacao(String alocacaoId) {
        return notaRepository.findAllByAlocacaoId(alocacaoId).stream()
                .sorted(Comparator.comparing(Nota::getAlunoNome, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Nota atualizar(Nota nota) {
        return lancar(nota);
    }

    public void remover(String alunoId, String alocacaoId) {
        log.info("Removendo nota - AlunoId: {}, AlocacaoId: {}", alunoId, alocacaoId);
        notaRepository.delete(alunoId, alocacaoId);
    }

    private void validarFaixa(Double valor, String etapa) {
        if (valor == null) {
            return;
        }
        if (valor < 0 || valor > 10) {
            throw new IllegalArgumentException("A nota " + etapa + " deve estar entre 0 e 10");
        }
    }

    private Double calcularMediaFinal(Double a1, Double a2) {
        if (a1 == null || a2 == null) {
            return null;
        }

        return arredondar((a1 + a2) / 2.0);
    }

    private Double arredondar(Double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
