package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.SolicitacaoRepasseRequestDto;
import io.github.jotagevm.librarymanagement.dto.SolicitacaoRepasseResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.*;
import io.github.jotagevm.librarymanagement.model.*;
import io.github.jotagevm.librarymanagement.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class SolicitacaoRepasseService {
    private final SolicitacaoRepasseRepository solicitacaoRepasseRepository;
    private final SolicitacaoRecallRepository solicitacaoRecallRepository;
    private final SolicitacaoDevolucaoRepository solicitacaoDevolucaoRepository;
    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmprestimoService emprestimoService;
    private final ConexaoService conexaoService;

    public SolicitacaoRepasseService(SolicitacaoRepasseRepository solicitacaoRepasseRepository,
            SolicitacaoRecallRepository solicitacaoRecallRepository,
            SolicitacaoDevolucaoRepository solicitacaoDevolucaoRepository, EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository, UsuarioRepository usuarioRepository,
            EmprestimoService emprestimoService, ConexaoService conexaoService) {
        this.solicitacaoRepasseRepository = solicitacaoRepasseRepository;
        this.solicitacaoRecallRepository = solicitacaoRecallRepository;
        this.solicitacaoDevolucaoRepository = solicitacaoDevolucaoRepository;
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.emprestimoService = emprestimoService;
        this.conexaoService = conexaoService;
    }

    private Usuario resolverUsuarioAutenticado(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário autenticado não encontrado: " + email));
    }

    /** Quem deveria aprovar um repasse: detentorAnterior do elo, ou o dono original se for o primeiro elo. */
    private Usuario aprovadorEsperado(Emprestimo emprestimoAtivo) {
        return emprestimoAtivo.getDetentorAnterior() != null
                ? emprestimoAtivo.getDetentorAnterior()
                : emprestimoAtivo.getLivro().getDonoOriginal();
    }

    private void validarSemRecallPendente(Livro livro) {
        if (solicitacaoRecallRepository.findByLivroIdAndStatus(livro.getId(), StatusSolicitacaoRecall.PENDENTE)
                .isPresent()) {
            throw new RecallVencidoPendenteException(
                    "Livro de ID " + livro.getId() + " tem solicitação de recall pendente, repasse bloqueado");
        }
    }

    public SolicitacaoRepasseResponseDto criar(SolicitacaoRepasseRequestDto dto, String emailAutenticado) {
        Emprestimo emprestimoAtivo = emprestimoRepository.findById(dto.getEmprestimoAtivoId())
                .orElseThrow(() -> new EmprestimoNaoEncontradoException(
                        "Empréstimo de ID " + dto.getEmprestimoAtivoId() + " não encontrado"));

        if (emprestimoAtivo.getStatus() != StatusEmprestimo.ATIVO) {
            throw new EmprestimoFinalizadoException(
                    "Empréstimo de ID " + emprestimoAtivo.getId() + " não está ativo");
        }

        Usuario solicitante = resolverUsuarioAutenticado(emailAutenticado);
        if (!emprestimoAtivo.getDetentorAtual().getId().equals(solicitante.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o detentor atual do livro pode solicitar o repasse dele");
        }

        validarSemRecallPendente(emprestimoAtivo.getLivro());

        if (solicitacaoDevolucaoRepository
                .findByLivroIdAndStatus(emprestimoAtivo.getLivro().getId(), StatusSolicitacaoDevolucao.PENDENTE)
                .isPresent()) {
            throw new SolicitacaoConflitanteException(
                    "Já existe uma solicitação de devolução pendente pra esse livro; escolha um dos dois caminhos");
        }

        Usuario novoDetentor = usuarioRepository.findById(dto.getNovoDetentorId())
                .orElseThrow(() -> new UsuarioNaoEncontradoException(
                        "Usuário de ID " + dto.getNovoDetentorId() + " não encontrado"));

        if (emprestimoService.temRecallVencidoPendente(novoDetentor)) {
            throw new RecallVencidoPendenteException(
                    "Usuário de ID " + novoDetentor.getId() + " tem recall vencido pendente contra ele");
        }

        SolicitacaoRepasse solicitacao = new SolicitacaoRepasse();
        solicitacao.setEmprestimoAtivo(emprestimoAtivo);
        solicitacao.setSolicitante(solicitante);
        solicitacao.setNovoDetentor(novoDetentor);
        solicitacao.setStatus(StatusSolicitacaoRepasse.PENDENTE);

        return converterDto(solicitacaoRepasseRepository.save(solicitacao));
    }

    @Transactional
    public SolicitacaoRepasseResponseDto aprovar(Long id, String emailAutenticado) {
        SolicitacaoRepasse solicitacao = buscarPendente(id);
        Emprestimo emprestimoAtivo = solicitacao.getEmprestimoAtivo();

        Usuario aprovador = resolverUsuarioAutenticado(emailAutenticado);
        if (!aprovadorEsperado(emprestimoAtivo).getId().equals(aprovador.getId())) {
            throw new OperacaoNaoAutorizadaException(
                    "Só quem emprestou o livro pro solicitante pode aprovar esse repasse");
        }

        Livro livro = emprestimoAtivo.getLivro();
        validarSemRecallPendente(livro);

        Usuario novoDetentor = solicitacao.getNovoDetentor();
        if (emprestimoService.temRecallVencidoPendente(novoDetentor)) {
            throw new RecallVencidoPendenteException(
                    "Usuário de ID " + novoDetentor.getId() + " tem recall vencido pendente contra ele");
        }

        emprestimoAtivo.setStatus(StatusEmprestimo.FINALIZADO_REPASSADO);
        emprestimoAtivo.setDataFimReal(LocalDate.now());
        emprestimoRepository.save(emprestimoAtivo);

        Emprestimo novoElo = new Emprestimo();
        novoElo.setLivro(livro);
        novoElo.setDetentorAnterior(solicitacao.getSolicitante());
        novoElo.setDetentorAtual(novoDetentor);
        novoElo.setDataInicio(LocalDate.now());
        novoElo.setStatus(StatusEmprestimo.ATIVO);
        emprestimoRepository.save(novoElo);

        livro.setContadorCirculacao(livro.getContadorCirculacao() + 1);
        livroRepository.save(livro);

        conexaoService.upsertConexao(solicitacao.getSolicitante(), novoDetentor);

        solicitacao.setStatus(StatusSolicitacaoRepasse.APROVADA);
        return converterDto(solicitacaoRepasseRepository.save(solicitacao));
    }

    public SolicitacaoRepasseResponseDto rejeitar(Long id, String emailAutenticado) {
        SolicitacaoRepasse solicitacao = buscarPendente(id);

        Usuario aprovador = resolverUsuarioAutenticado(emailAutenticado);
        if (!aprovadorEsperado(solicitacao.getEmprestimoAtivo()).getId().equals(aprovador.getId())) {
            throw new OperacaoNaoAutorizadaException(
                    "Só quem emprestou o livro pro solicitante pode rejeitar esse repasse");
        }

        // Livro simplesmente continua com o detentor atual, nada mais acontece.
        solicitacao.setStatus(StatusSolicitacaoRepasse.REJEITADA);
        return converterDto(solicitacaoRepasseRepository.save(solicitacao));
    }

    private SolicitacaoRepasse buscarPendente(Long id) {
        SolicitacaoRepasse solicitacao = solicitacaoRepasseRepository.findById(id)
                .orElseThrow(() -> new SolicitacaoRepasseNaoEncontradaException(
                        "Solicitação de repasse de ID " + id + " não encontrada"));
        if (solicitacao.getStatus() != StatusSolicitacaoRepasse.PENDENTE) {
            throw new SolicitacaoJaProcessadaException(
                    "Solicitação de repasse de ID " + id + " já foi processada (" + solicitacao.getStatus() + ")");
        }
        return solicitacao;
    }

    private SolicitacaoRepasseResponseDto converterDto(SolicitacaoRepasse solicitacao) {
        SolicitacaoRepasseResponseDto dto = new SolicitacaoRepasseResponseDto();
        dto.setId(solicitacao.getId());
        dto.setEmprestimoAtivoId(solicitacao.getEmprestimoAtivo().getId());
        dto.setSolicitante(converterUsuarioDto(solicitacao.getSolicitante()));
        dto.setNovoDetentor(converterUsuarioDto(solicitacao.getNovoDetentor()));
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
