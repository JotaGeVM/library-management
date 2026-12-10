package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.SolicitacaoDevolucaoRequestDto;
import io.github.jotagevm.librarymanagement.dto.SolicitacaoDevolucaoResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.*;
import io.github.jotagevm.librarymanagement.model.*;
import io.github.jotagevm.librarymanagement.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Devolução voluntária: o detentor atual pede pra devolver, mas só vale depois do dono original
 * aceitar — evita que alguém force uma devolução falsa/trollagem que quebre o ciclo sem o dono
 * querer.
 */
@Service
public class SolicitacaoDevolucaoService {
    private final SolicitacaoDevolucaoRepository solicitacaoDevolucaoRepository;
    private final SolicitacaoRecallRepository solicitacaoRecallRepository;
    private final SolicitacaoRepasseRepository solicitacaoRepasseRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final LivroService livroService;

    public SolicitacaoDevolucaoService(SolicitacaoDevolucaoRepository solicitacaoDevolucaoRepository,
            SolicitacaoRecallRepository solicitacaoRecallRepository,
            SolicitacaoRepasseRepository solicitacaoRepasseRepository, EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository, UsuarioRepository usuarioRepository, LivroService livroService) {
        this.solicitacaoDevolucaoRepository = solicitacaoDevolucaoRepository;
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
     * Cria o pedido de devolução. Se já existe uma SolicitacaoRecall PENDENTE pro mesmo livro, o
     * dono já estava pedindo de volta — considera atendida na hora, sem precisar de um segundo
     * aceite (atalho decidido na implementação, documentado no relatório da tarefa).
     */
    @Transactional
    public SolicitacaoDevolucaoResponseDto criar(SolicitacaoDevolucaoRequestDto dto, String emailAutenticado) {
        Livro livro = livroRepository.findById(dto.getLivroId())
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + dto.getLivroId() + " não encontrado"));

        Usuario detentorAtual = resolverUsuarioAutenticado(emailAutenticado);

        Emprestimo emprestimoAtivo = emprestimoRepository.findByLivroIdAndStatus(livro.getId(), StatusEmprestimo.ATIVO)
                .orElseThrow(() -> new LivroIndisponivelException(
                        "Livro de ID " + livro.getId() + " não tem elo ativo, não há o que devolver"));

        if (!emprestimoAtivo.getDetentorAtual().getId().equals(detentorAtual.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o detentor atual do livro pode pedir pra devolvê-lo");
        }

        if (solicitacaoRepasseRepository
                .findByEmprestimoAtivoIdAndStatus(emprestimoAtivo.getId(), StatusSolicitacaoRepasse.PENDENTE)
                .isPresent()) {
            throw new SolicitacaoConflitanteException(
                    "Já existe uma solicitação de repasse pendente pra esse livro; escolha um dos dois caminhos");
        }

        if (solicitacaoDevolucaoRepository
                .findByLivroIdAndStatus(livro.getId(), StatusSolicitacaoDevolucao.PENDENTE).isPresent()) {
            throw new SolicitacaoConflitanteException(
                    "Já existe uma solicitação de devolução pendente pra esse livro");
        }

        SolicitacaoDevolucao solicitacao = new SolicitacaoDevolucao();
        solicitacao.setLivro(livro);
        solicitacao.setDetentorAtual(detentorAtual);

        var recallPendente = solicitacaoRecallRepository.findByLivroIdAndStatus(livro.getId(),
                StatusSolicitacaoRecall.PENDENTE);
        if (recallPendente.isPresent()) {
            // Atalho: o dono já estava pedindo o livro de volta, não precisa de um segundo aceite.
            SolicitacaoRecall recall = recallPendente.get();
            recall.setStatus(StatusSolicitacaoRecall.ATENDIDA);
            solicitacaoRecallRepository.save(recall);

            livroService.encerrarCorrenteEDevolverAoDono(livro);
            solicitacao.setStatus(StatusSolicitacaoDevolucao.ATENDIDA);
        } else {
            solicitacao.setStatus(StatusSolicitacaoDevolucao.PENDENTE);
        }

        return converterDto(solicitacaoDevolucaoRepository.save(solicitacao));
    }

    @Transactional
    public SolicitacaoDevolucaoResponseDto atender(Long id, String emailAutenticado) {
        SolicitacaoDevolucao solicitacao = buscarPendente(id);

        Usuario usuarioAutenticado = resolverUsuarioAutenticado(emailAutenticado);
        if (!solicitacao.getLivro().getDonoOriginal().getId().equals(usuarioAutenticado.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original pode aceitar a devolução do próprio livro");
        }

        livroService.encerrarCorrenteEDevolverAoDono(solicitacao.getLivro());

        solicitacao.setStatus(StatusSolicitacaoDevolucao.ATENDIDA);
        return converterDto(solicitacaoDevolucaoRepository.save(solicitacao));
    }

    /** Livro continua emprestado com o mesmo detentor, nada muda. */
    public SolicitacaoDevolucaoResponseDto recusar(Long id, String emailAutenticado) {
        SolicitacaoDevolucao solicitacao = buscarPendente(id);

        Usuario usuarioAutenticado = resolverUsuarioAutenticado(emailAutenticado);
        if (!solicitacao.getLivro().getDonoOriginal().getId().equals(usuarioAutenticado.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original pode recusar a devolução do próprio livro");
        }

        solicitacao.setStatus(StatusSolicitacaoDevolucao.RECUSADA);
        return converterDto(solicitacaoDevolucaoRepository.save(solicitacao));
    }

    private SolicitacaoDevolucao buscarPendente(Long id) {
        SolicitacaoDevolucao solicitacao = solicitacaoDevolucaoRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoDevolucaoNaoEncontradaException(
                        "Solicitação de devolução de ID " + id + " não encontrada"));
        if (solicitacao.getStatus() != StatusSolicitacaoDevolucao.PENDENTE) {
            throw new SolicitacaoJaProcessadaException(
                    "Solicitação de devolução de ID " + id + " já foi processada (" + solicitacao.getStatus() + ")");
        }
        return solicitacao;
    }

    private SolicitacaoDevolucaoResponseDto converterDto(SolicitacaoDevolucao solicitacao) {
        SolicitacaoDevolucaoResponseDto dto = new SolicitacaoDevolucaoResponseDto();
        dto.setId(solicitacao.getId());
        dto.setLivro(livroService.converterDto(solicitacao.getLivro()));
        dto.setDetentorAtual(converterUsuarioDto(solicitacao.getDetentorAtual()));
        dto.setStatus(solicitacao.getStatus());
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
