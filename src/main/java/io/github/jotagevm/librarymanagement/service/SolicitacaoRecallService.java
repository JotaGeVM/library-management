package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.SolicitacaoRecallRequestDto;
import io.github.jotagevm.librarymanagement.dto.SolicitacaoRecallResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.*;
import io.github.jotagevm.librarymanagement.model.*;
import io.github.jotagevm.librarymanagement.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class SolicitacaoRecallService {
    private final SolicitacaoRecallRepository solicitacaoRecallRepository;
    private final SolicitacaoRepasseRepository solicitacaoRepasseRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroService livroService;

    public SolicitacaoRecallService(SolicitacaoRecallRepository solicitacaoRecallRepository,
            SolicitacaoRepasseRepository solicitacaoRepasseRepository, EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository, UsuarioRepository usuarioRepository, LivroService livroService) {
        this.solicitacaoRecallRepository = solicitacaoRecallRepository;
        this.solicitacaoRepasseRepository = solicitacaoRepasseRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.livroService = livroService;
    }

    private Usuario resolverUsuarioAutenticado(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário autenticado não encontrado: " + email));
    }

    /**
     * Cria o recall e, na mesma transação, cancela (REJEITADA) qualquer SolicitacaoRepasse
     * PENDENTE daquele livro — recall tem prioridade sobre repasse.
     */
    @Transactional
    public SolicitacaoRecallResponseDto criar(SolicitacaoRecallRequestDto dto, String emailAutenticado) {
        Livro livro = livroRepository.findById(dto.getLivroId())
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + dto.getLivroId() + " não encontrado"));

        Usuario donoOriginal = resolverUsuarioAutenticado(emailAutenticado);
        if (!livro.getDonoOriginal().getId().equals(donoOriginal.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original do livro pode criar recall dele");
        }

        if (livro.getStatus() != StatusLivro.EMPRESTADO) {
            throw new LivroIndisponivelException(
                    "Livro de ID " + livro.getId() + " não está emprestado, não há o que recall-ar");
        }

        List<SolicitacaoRepasse> repassesPendentes = solicitacaoRepasseRepository
                .findByEmprestimoAtivo_Livro_IdAndStatus(livro.getId(), StatusSolicitacaoRepasse.PENDENTE);
        repassesPendentes.forEach(r -> r.setStatus(StatusSolicitacaoRepasse.REJEITADA));
        solicitacaoRepasseRepository.saveAll(repassesPendentes);

        SolicitacaoRecall recall = new SolicitacaoRecall();
        recall.setLivro(livro);
        recall.setDonoOriginal(donoOriginal);
        recall.setPrazoResposta(dto.getPrazoResposta());
        recall.setStatus(StatusSolicitacaoRecall.PENDENTE);
        recall = solicitacaoRecallRepository.save(recall);

        livro.setStatus(StatusLivro.RECALL_PENDENTE);
        livroRepository.save(livro);

        return converterDto(recall);
    }

    /**
     * Fecha, numa única transação, todos os Emprestimo ATIVO da corrente do livro como
     * FINALIZADO_DEVOLVIDO, zera o contadorCirculacao e volta Livro.status pra DISPONIVEL.
     * Devolução física é sempre direta pro dono, não passa elo por elo.
     */
    @Transactional
    public SolicitacaoRecallResponseDto atender(Long id, String emailAutenticado) {
        SolicitacaoRecall recall = buscarPendente(id);

        Usuario usuarioAutenticado = resolverUsuarioAutenticado(emailAutenticado);
        if (!recall.getDonoOriginal().getId().equals(usuarioAutenticado.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original pode marcar o próprio recall como atendido");
        }

        Livro livro = recall.getLivro();
        List<Emprestimo> emprestimosAtivos = emprestimoRepository.findByLivroId(livro.getId()).stream()
                .filter(e -> e.getStatus() == StatusEmprestimo.ATIVO)
                .toList();
        emprestimosAtivos.forEach(e -> {
            e.setStatus(StatusEmprestimo.FINALIZADO_DEVOLVIDO);
            e.setDataFimReal(LocalDate.now());
        });
        emprestimoRepository.saveAll(emprestimosAtivos);

        livro.setContadorCirculacao(0);
        livro.setStatus(StatusLivro.DISPONIVEL);
        livroRepository.save(livro);

        recall.setStatus(StatusSolicitacaoRecall.ATENDIDA);
        return converterDto(solicitacaoRecallRepository.save(recall));
    }

    /** Dono original cancela o próprio recall; livro volta a ficar EMPRESTADO com quem já estava. */
    @Transactional
    public SolicitacaoRecallResponseDto recusar(Long id, String emailAutenticado) {
        SolicitacaoRecall recall = buscarPendente(id);

        Usuario usuarioAutenticado = resolverUsuarioAutenticado(emailAutenticado);
        if (!recall.getDonoOriginal().getId().equals(usuarioAutenticado.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original pode recusar o próprio recall");
        }

        recall.setStatus(StatusSolicitacaoRecall.RECUSADA);
        Livro livro = recall.getLivro();
        livro.setStatus(StatusLivro.EMPRESTADO);
        livroRepository.save(livro);

        return converterDto(solicitacaoRecallRepository.save(recall));
    }

    private SolicitacaoRecall buscarPendente(Long id) {
        SolicitacaoRecall recall = solicitacaoRecallRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoRecallNaoEncontradaException(
                        "Solicitação de recall de ID " + id + " não encontrada"));
        if (recall.getStatus() != StatusSolicitacaoRecall.PENDENTE) {
            throw new SolicitacaoJaProcessadaException(
                    "Solicitação de recall de ID " + id + " já foi processada (" + recall.getStatus() + ")");
        }
        return recall;
    }

    private SolicitacaoRecallResponseDto converterDto(SolicitacaoRecall recall) {
        SolicitacaoRecallResponseDto dto = new SolicitacaoRecallResponseDto();
        dto.setId(recall.getId());
        dto.setLivro(livroService.converterDto(recall.getLivro()));
        dto.setDonoOriginal(converterUsuarioDto(recall.getDonoOriginal()));
        dto.setPrazoResposta(recall.getPrazoResposta());
        dto.setStatus(recall.getStatus());
        return dto;
    }

    private UsuarioResponseDto converterUsuarioDto(Usuario usuario) {
        UsuarioResponseDto dto = new UsuarioResponseDto();
        dto.setId(usuario.getId());
        dto.setNome(usuario.getNome());
        dto.setEmail(usuario.getEmail());
        dto.setTelefone(usuario.getTelefone());
        dto.setTipoConta(usuario.getTipoConta());
        return dto;
    }
}
