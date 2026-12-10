package io.github.jotagevm.librarymanagement.service;

import io.github.jotagevm.librarymanagement.dto.LivroRequestDto;
import io.github.jotagevm.librarymanagement.dto.LivroResponseDto;
import io.github.jotagevm.librarymanagement.dto.UsuarioResponseDto;
import io.github.jotagevm.librarymanagement.exception.LivroNaoEncontradoException;
import io.github.jotagevm.librarymanagement.exception.OperacaoNaoAutorizadaException;
import io.github.jotagevm.librarymanagement.exception.UsuarioNaoEncontradoException;
import io.github.jotagevm.librarymanagement.model.Emprestimo;
import io.github.jotagevm.librarymanagement.model.Livro;
import io.github.jotagevm.librarymanagement.model.StatusEmprestimo;
import io.github.jotagevm.librarymanagement.model.StatusLivro;
import io.github.jotagevm.librarymanagement.model.Usuario;
import io.github.jotagevm.librarymanagement.repository.EmprestimoRepository;
import io.github.jotagevm.librarymanagement.repository.LivroRepository;
import io.github.jotagevm.librarymanagement.repository.UsuarioRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LivroService {
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LivroService(LivroRepository livroRepository, UsuarioRepository usuarioRepository,
            EmprestimoRepository emprestimoRepository) {
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    /**
     * Fecha, numa única transação, todos os Emprestimo ATIVO da corrente do livro como
     * FINALIZADO_DEVOLVIDO, zera o contadorCirculacao e volta Livro.status pra DISPONIVEL.
     * Compartilhado por SolicitacaoRecallService.atender e SolicitacaoDevolucaoService.atender —
     * o efeito final de "o livro volta pro dono" é o mesmo nos dois fluxos.
     */
    @Transactional
    public void encerrarCorrenteEDevolverAoDono(Livro livro) {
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
    }

    Usuario resolverUsuarioAutenticado(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsuarioNaoEncontradoException("Usuário autenticado não encontrado: " + email));
    }

    LivroResponseDto converterDto(Livro livro) {
        LivroResponseDto dto = new LivroResponseDto();
        dto.setId(livro.getId());
        dto.setTitulo(livro.getTitulo());
        dto.setAutor(livro.getAutor());
        dto.setIsbn(livro.getIsbn());
        dto.setAnoPublicacao(livro.getAnoPublicacao());
        dto.setGenero(livro.getGenero());
        dto.setStatus(livro.getStatus());
        dto.setContadorCirculacao(livro.getContadorCirculacao());

        UsuarioResponseDto donoDto = new UsuarioResponseDto();
        donoDto.setId(livro.getDonoOriginal().getId());
        donoDto.setNome(livro.getDonoOriginal().getNome());
        donoDto.setEmail(livro.getDonoOriginal().getEmail());
        donoDto.setTelefone(livro.getDonoOriginal().getTelefone());
        donoDto.setTipoConta(livro.getDonoOriginal().getTipoConta());
        dto.setDonoOriginal(donoDto);

        return dto;
    }

    private void preencherCampos(Livro livro, LivroRequestDto dto) {
        livro.setTitulo(dto.getTitulo());
        livro.setAutor(dto.getAutor());
        livro.setIsbn(dto.getIsbn());
        livro.setAnoPublicacao(dto.getAnoPublicacao());
        livro.setGenero(dto.getGenero());
    }

    private Livro buscarEntidadePorId(Long id) {
        return livroRepository.findById(id)
                .orElseThrow(() -> new LivroNaoEncontradoException("Livro de ID " + id + " não encontrado"));
    }

    private void autorizarDonoOriginal(Livro livro, Usuario usuario) {
        if (!livro.getDonoOriginal().getId().equals(usuario.getId())) {
            throw new OperacaoNaoAutorizadaException("Só o dono original do livro pode realizar essa operação");
        }
    }

    public LivroResponseDto cadastrar(LivroRequestDto dto, String emailAutenticado) {
        Usuario donoOriginal = resolverUsuarioAutenticado(emailAutenticado);
        Livro livro = new Livro();
        preencherCampos(livro, dto);
        livro.setDonoOriginal(donoOriginal);
        livro.setStatus(StatusLivro.DISPONIVEL);
        livro.setContadorCirculacao(0);
        return converterDto(livroRepository.save(livro));
    }

    public List<LivroResponseDto> cadastrarLote(List<LivroRequestDto> livrosDto, String emailAutenticado) {
        Usuario donoOriginal = resolverUsuarioAutenticado(emailAutenticado);
        List<Livro> livros = livrosDto.stream().map(dto -> {
            Livro livro = new Livro();
            preencherCampos(livro, dto);
            livro.setDonoOriginal(donoOriginal);
            livro.setStatus(StatusLivro.DISPONIVEL);
            livro.setContadorCirculacao(0);
            return livro;
        }).collect(Collectors.toList());

        return livroRepository.saveAll(livros).stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public List<LivroResponseDto> listarTodos() {
        return livroRepository.findAll().stream()
                .map(this::converterDto)
                .collect(Collectors.toList());
    }

    public LivroResponseDto buscarPorId(Long id) {
        return converterDto(buscarEntidadePorId(id));
    }

    public LivroResponseDto atualizar(Long id, LivroRequestDto dto, String emailAutenticado) {
        Livro livro = buscarEntidadePorId(id);
        autorizarDonoOriginal(livro, resolverUsuarioAutenticado(emailAutenticado));
        preencherCampos(livro, dto);
        return converterDto(livroRepository.save(livro));
    }

    public void deletar(Long id, String emailAutenticado) {
        Livro livro = buscarEntidadePorId(id);
        autorizarDonoOriginal(livro, resolverUsuarioAutenticado(emailAutenticado));
        livroRepository.deleteById(id);
    }
}
