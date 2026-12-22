package com.gabrieldalmoro.controlefinanceiro.service;

import com.gabrieldalmoro.controlefinanceiro.dto.request.RequestAtualizarCategoriaDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.request.RequestCategoriaDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseCategoriaDTO;
import com.gabrieldalmoro.controlefinanceiro.exception.RecursoNaoEncontradoException;
import com.gabrieldalmoro.controlefinanceiro.exception.RegraDeNegocioException;
import com.gabrieldalmoro.controlefinanceiro.model.Categoria;
import com.gabrieldalmoro.controlefinanceiro.model.Usuario;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusCategoria;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusUsuario;
import com.gabrieldalmoro.controlefinanceiro.repository.CategoriaRepository;
import com.gabrieldalmoro.controlefinanceiro.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepository) {
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ResponseCategoriaDTO cadastrar(Long usuarioId, RequestCategoriaDTO req){

        Usuario usuario = buscarUsuarioAtivo(usuarioId, "Só um usuário ativo pode criar categorias");

        String desc = req.descricao().trim();

        if(categoriaRepository.existsByDescricaoIgnoreCaseAndUsuarioId(desc, usuarioId)){
            throw new RegraDeNegocioException("Você já possui uma categoria com a descrição: " + desc);
        }

        Categoria categoria = new Categoria();
        categoria.setDescricao(desc);
        categoria.setStatus(StatusCategoria.ATIVA);
        categoria.setTipo(req.tipo());
        categoria.setUsuario(usuario);

        Categoria salva = categoriaRepository.save(categoria);

        return paraResponse(salva);
    }

    public ResponseCategoriaDTO atualizar(Long usuarioId, Long categoriaId, RequestAtualizarCategoriaDTO req){

        buscarUsuarioAtivo(usuarioId, "Só um usuário ativo pode atualizar categorias");

        Categoria categoria = buscarCategoriaDoUsuario(usuarioId, categoriaId);

        String desc = req.descricao().trim();

        if(categoriaRepository.existsByDescricaoIgnoreCaseAndUsuarioIdAndIdNot(desc, usuarioId, categoriaId)){
            throw new RegraDeNegocioException("Você já possui uma categoria com a descrição: " + desc);
        }

        categoria.setDescricao(desc);

        Categoria salva = categoriaRepository.save(categoria);

        return paraResponse(salva);
    }

    public void inativar(Long usuarioId, Long categoriaId){

        buscarUsuarioAtivo(usuarioId, "Só um usuário ativo pode inativar categorias");

        Categoria cat = buscarCategoriaDoUsuario(usuarioId, categoriaId);

        if(cat.getStatus() != StatusCategoria.ATIVA){
            throw new RegraDeNegocioException("Só é possível inativar uma categoria ativa");
        }

        cat.setStatus(StatusCategoria.INATIVA);

        categoriaRepository.save(cat);
    }

    public void reativar(Long usuarioId, Long categoriaId){

        buscarUsuarioAtivo(usuarioId, "Só um usuário ativo pode reativar categorias");

        Categoria cat = buscarCategoriaDoUsuario(usuarioId, categoriaId);

        if(cat.getStatus() != StatusCategoria.INATIVA){
            throw new RegraDeNegocioException("Só é possível reativar uma categoria inativa");
        }

        cat.setStatus(StatusCategoria.ATIVA);

        categoriaRepository.save(cat);
    }

    public List<ResponseCategoriaDTO> listar(Long usuarioId){

        usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        return categoriaRepository.findByUsuarioId(usuarioId).stream().map(this::paraResponse).toList();
    }

    public ResponseCategoriaDTO buscarPorId(Long usuarioId, Long categoriaId){

        Categoria cat = buscarCategoriaDoUsuario(usuarioId, categoriaId);

        return paraResponse(cat);
    }

    private Usuario buscarUsuarioAtivo(Long usuarioId, String mensagemSeInativo){

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        if(usuario.getStatus() != StatusUsuario.ATIVO){
            throw new RegraDeNegocioException(mensagemSeInativo);
        }

        return usuario;
    }

    private Categoria buscarCategoriaDoUsuario(Long usuarioId, Long categoriaId){

        return categoriaRepository.findByIdAndUsuarioId(categoriaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", categoriaId));
    }

    private ResponseCategoriaDTO paraResponse(Categoria categoria){
        return new ResponseCategoriaDTO(
                categoria.getId(),
                categoria.getDescricao(),
                categoria.getTipo(),
                categoria.getStatus()
        );
    }
}