package com.gabrieldalmoro.controlefinanceiro.service;

import com.gabrieldalmoro.controlefinanceiro.dto.request.RequestTransacaoDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseTransacaoDTO;
import com.gabrieldalmoro.controlefinanceiro.exception.RecursoNaoEncontradoException;
import com.gabrieldalmoro.controlefinanceiro.exception.RegraDeNegocioException;
import com.gabrieldalmoro.controlefinanceiro.model.Categoria;
import com.gabrieldalmoro.controlefinanceiro.model.Transacao;
import com.gabrieldalmoro.controlefinanceiro.model.Usuario;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusCategoria;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusTransacao;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusUsuario;
import com.gabrieldalmoro.controlefinanceiro.repository.CategoriaRepository;
import com.gabrieldalmoro.controlefinanceiro.repository.TransacaoRepository;
import com.gabrieldalmoro.controlefinanceiro.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;

    public TransacaoService(TransacaoRepository transacaoRepository, UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository) {
        this.transacaoRepository = transacaoRepository;
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public ResponseTransacaoDTO cadastrar(Long usuarioId, RequestTransacaoDTO req){

        Usuario us = buscarUsuarioAtivo(usuarioId);

        Categoria cat = categoriaRepository.findByIdAndUsuarioId(req.categoria_id(), usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", req.categoria_id()));

        if (cat.getStatus() != StatusCategoria.ATIVA){
            throw new RegraDeNegocioException("A categoria não está ativa");
        }

        Transacao t = new Transacao();
        t.setDescricao(req.descricao().trim());
        t.setValor(req.valor());
        t.setData(req.data());
        t.setStatus(StatusTransacao.ATIVA);
        t.setUsuario(us);
        t.setCategoria(cat);

        transacaoRepository.save(t);

        return paraResponse(t);
    }

    public ResponseTransacaoDTO atualizar(Long usuarioId, Long transacaoId, RequestTransacaoDTO req){

        buscarUsuarioAtivo(usuarioId);

        Transacao t = transacaoRepository.findByUsuarioIdAndId(usuarioId, transacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação", transacaoId));

        if (t.getStatus() != StatusTransacao.ATIVA){
            throw new RegraDeNegocioException("Só é possível editar uma transação ativa");
        }

        if (!t.getCategoria().getId().equals(req.categoria_id())){
            Categoria nova = categoriaRepository.findByIdAndUsuarioId(req.categoria_id(), usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", req.categoria_id()));

            if (nova.getStatus() != StatusCategoria.ATIVA){
                throw new RegraDeNegocioException("A categoria não está ativa");
            }

            t.setCategoria(nova);
        }

        t.setDescricao(req.descricao().trim());
        t.setValor(req.valor());
        t.setData(req.data());

        transacaoRepository.save(t);

        return paraResponse(t);
    }

    public void inativar(Long usuarioId, Long transacaoId){

        buscarUsuarioAtivo(usuarioId);

        Transacao t = transacaoRepository.findByUsuarioIdAndId(usuarioId, transacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação", transacaoId));

        if (t.getStatus() != StatusTransacao.ATIVA){
            throw new RegraDeNegocioException("A transação já está cancelada");
        }

        t.setStatus(StatusTransacao.CANCELADA);

        transacaoRepository.save(t);
    }

    public List<ResponseTransacaoDTO> listar(Long usuarioId){

        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        return transacaoRepository.findByUsuarioId(usuarioId).stream().map(this::paraResponse).toList();
    }

    public ResponseTransacaoDTO listarPorId(Long usuarioId, Long transacaoId){

        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        Transacao t = transacaoRepository.findByUsuarioIdAndId(usuarioId, transacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Transação", transacaoId));

        return paraResponse(t);
    }

    private Usuario buscarUsuarioAtivo(Long usuarioId){

        Usuario us = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        if (us.getStatus() != StatusUsuario.ATIVO){
            throw new RegraDeNegocioException("Este usuário não está ativo");
        }

        return us;
    }

    private ResponseTransacaoDTO paraResponse(Transacao transacao){
        return new ResponseTransacaoDTO(
                transacao.getId(),
                transacao.getDescricao(),
                transacao.getValor(),
                transacao.getData(),
                transacao.getStatus(),
                transacao.getCategoria().getId(),
                transacao.getCategoria().getDescricao(),
                transacao.getCategoria().getTipo()
        );
    }
}