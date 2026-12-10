package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.EmprestimoRequestDto;
import io.github.jotagevm.librarymanagement.dto.EmprestimoResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.*;
import io.github.jotagevm.librarymanagement.model.*;
import io.github.jotagevm.librarymanagement.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmprestimoService {
    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final SolicitacaoRecallRepository solicitacaoRecallRepository;
    private final ConexaoService conexaoService;
    private final LivroService livroService;

    public EmprestimoService(EmprestimoRepository emprestimoRepository, LivroRepository livroRepository,
            UsuarioRepository usuarioRepository, SolicitacaoRecallRepository solicitacaoRecallRepository,
            ConexaoService conexaoService, LivroService livroService) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.solicitacaoRecallRepository = solicitacaoRecallRepository;
        this.conexaoService = conexaoService;
        this.livroService = livroService;
    }

    /**
     * Existe SolicitacaoRecall PENDENTE e vencida pro livro cujo elo ATIVO tem {@code usuario}
     * como detentor atual. Todo service que cria Emprestimo novo deve checar isso pro usuário
     * que vai se tornar o novo detentor.
     */
    public boolean temRecallVencidoPendente(Usuario usuario) {
        return !solicitacaoRecallRepository
                .findRecallsVencidosPendentesContraUsuario(usuario.getId(), LocalDateTime.now())
                .isEmpty();
    }

    EmprestimoResponseDto converterDto(Emprestimo emprestimo) {
        EmprestimoResponseDto dto = new EmprestimoResponseDto();
        dto.setId(emprestimo.getId());
        dto.setDataInicio(emprestimo.getDataInicio());
        dto.setPrazoDevolucao(emprestimo.getPrazoDevolucao());
        dto.setDataFimReal(emprestimo.getDataFimReal());
        dto.setStatus(emprestimo.getStatus());
        dto.setAtrasado(emprestimo.getStatus() == StatusEmprestimo.ATIVO
                && emprestimo.getPrazoDevolucao() != null
                && emprestimo.getPrazoDevolucao().isBefore(LocalDate.now()));

        dto.setLivro(livroService.converterDto(emprestimo.getLivro()));
        dto.setDetentorAtual(converterUsuarioDto(emprestimo.getDetentorAtual()));
        if (emprestimo.getDetentorAnterior() != null) {
            dto.setDetentorAnterior(converterUsuarioDto(emprestimo.getDetentorAnterior()));
        }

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

    public List<EmprestimoResponseDto> listarTodos() {
        return emprestimoRepository.findAll().stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public EmprestimoResponseDto buscarPorId(Long id) {
        return converterDto(buscarEntidadePorId(id));
    }

    private Emprestimo buscarEntidadePorId(Long id) {
        return emprestimoRepository.findById(id)
                .orElseThrow(() -> new EmprestimoNaoEncontradoException("Empréstimo de ID " + id + " não encontrado"));
    }

    public List<EmprestimoResponseDto> listarCorrenteDoLivro(Long livroId) {
        return emprestimoRepository.findByLivroIdOrderByDataInicioAsc(livroId).stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public List<EmprestimoResponseDto> listarPorStatus(StatusEmprestimo status) {
        return emprestimoRepository.findByStatus(status).stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    /**
     * Cria o primeiro elo da corrente de um livro: o dono original empresta direto pra alguém.
     * Repasses adiante na corrente passam por SolicitacaoRepasse, não por aqui.
     */
    @Transactional
    public EmprestimoResponseDto criarEmprestimoInicial(EmprestimoRequestDto dto, String emailAutenticado) {
        Livro livro = livroRepository.findById(dto.getLivroId())
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + dto.getLivroId() + " não encontrado"));

        Usuario solicitanteAutenticado = usuarioRepository.findByEmail(emailAutenticado)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário autenticado não encontrado: " + emailAutenticado));

        if (!livro.getDonoOriginal().getId().equals(solicitanteAutenticado.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original do livro pode criar o primeiro empréstimo dele");
        }

        if (livro.getStatus() != StatusLivro.DISPONIVEL) {
            throw new LivroIndisponivelException("Livro de ID " + livro.getId() + " não está disponível para empréstimo");
        }

        Usuario novoDetentor = usuarioRepository.findById(dto.getNovoDetentorId())
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário de ID " + dto.getNovoDetentorId() + " não encontrado"));

        if (temRecallVencidoPendente(novoDetentor)) {
            throw new RecallVencidoPendenteException(
                    "Usuário de ID " + novoDetentor.getId() + " tem recall vencido pendente contra ele");
        }

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setDetentorAnterior(null);
        emprestimo.setDetentorAtual(novoDetentor);
        emprestimo.setDataInicio(LocalDate.now());
        emprestimo.setPrazoDevolucao(dto.getPrazoDevolucao());
        emprestimo.setStatus(StatusEmprestimo.ATIVO);
        Emprestimo emprestimoSalvo = emprestimoRepository.save(emprestimo);

        livro.setStatus(StatusLivro.EMPRESTADO);
        livro.setContadorCirculacao(livro.getContadorCirculacao() + 1);
        livroRepository.save(livro);

        conexaoService.upsertConexao(livro.getDonoOriginal(), novoDetentor);

        return converterDto(emprestimoSalvo);
    }
}
