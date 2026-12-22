    package com.gabrieldalmoro.controlefinanceiro.service;

    import com.gabrieldalmoro.controlefinanceiro.dto.request.RequestMetaDTO;
    import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseMetaDTO;
    import com.gabrieldalmoro.controlefinanceiro.exception.RecursoNaoEncontradoException;
    import com.gabrieldalmoro.controlefinanceiro.exception.RegraDeNegocioException;
    import com.gabrieldalmoro.controlefinanceiro.model.Categoria;
    import com.gabrieldalmoro.controlefinanceiro.model.Meta;
    import com.gabrieldalmoro.controlefinanceiro.model.Usuario;
    import com.gabrieldalmoro.controlefinanceiro.model.enums.SituacaoMeta;
    import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusCategoria;
    import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusMeta;
    import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusUsuario;
    import com.gabrieldalmoro.controlefinanceiro.model.enums.TipoCategoria;
    import com.gabrieldalmoro.controlefinanceiro.repository.CategoriaRepository;
    import com.gabrieldalmoro.controlefinanceiro.repository.MetaRepository;
    import com.gabrieldalmoro.controlefinanceiro.repository.UsuarioRepository;
    import org.springframework.stereotype.Service;

    import java.time.LocalDate;
    import java.util.List;

    @Service
    public class MetaService {

        private final MetaRepository metaRepository;
        private final UsuarioRepository usuarioRepository;
        private final CategoriaRepository categoriaRepository;

        public MetaService(MetaRepository metaRepository, UsuarioRepository usuarioRepository, CategoriaRepository categoriaRepository) {
            this.metaRepository = metaRepository;
            this.usuarioRepository = usuarioRepository;
            this.categoriaRepository = categoriaRepository;
        }

        public ResponseMetaDTO cadastrar(Long usuarioId, RequestMetaDTO req){

            Usuario usuario = buscarUsuarioAtivo(usuarioId);

            Categoria cat = categoriaRepository.findByIdAndUsuarioId(req.categoriaId(), usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", req.categoriaId()));

            if (cat.getStatus() != StatusCategoria.ATIVA){
                throw new RegraDeNegocioException("A categoria não está ativa");
            }

            if (cat.getTipo() != TipoCategoria.DESPESA){
                throw new RegraDeNegocioException("Só é possível criar meta para uma categoria de despesa");
            }

            LocalDate inicio = req.dataInicio().withDayOfMonth(1);

            if(inicio.isBefore(LocalDate.now().withDayOfMonth(1))){
                throw new RegraDeNegocioException("A data de início não pode ser de um mês anterior ao atual");
            }

            LocalDate fim = inicio.plusMonths(req.periodo().getMeses()).minusDays(1);

            if(metaRepository.existeSobreposicao(usuarioId, cat.getId(), StatusMeta.ATIVA, inicio, fim)){
                throw new RegraDeNegocioException("Já existe uma meta ativa para esta categoria neste período");
            }

            Meta nova = new Meta();
            nova.setDescricao(req.descricao().trim());
            nova.setPeriodo(req.periodo());
            nova.setValorLimite(req.valorLimite());
            nova.setDataInicio(inicio);
            nova.setDataFim(fim);
            nova.setStatus(StatusMeta.ATIVA);
            nova.setUsuario(usuario);
            nova.setCategoria(cat);

            Meta salva = metaRepository.save(nova);

            return paraResponse(salva);
        }

        public ResponseMetaDTO atualizar(Long usuarioId, Long metaId, RequestMetaDTO req){

            buscarUsuarioAtivo(usuarioId);

            Meta meta = metaRepository.findByIdAndUsuarioId(metaId, usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Meta", metaId));

            if(meta.getStatus() == StatusMeta.ENCERRADA){
                throw new RegraDeNegocioException("A meta não pode estar encerrada");
            }

            Categoria cat = meta.getCategoria();

            if (!cat.getId().equals(req.categoriaId())){

                Categoria nova = categoriaRepository.findByIdAndUsuarioId(req.categoriaId(), usuarioId)
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria", req.categoriaId()));

                if (nova.getStatus() != StatusCategoria.ATIVA){
                    throw new RegraDeNegocioException("A categoria não está ativa");
                }

                if (nova.getTipo() != TipoCategoria.DESPESA){
                    throw new RegraDeNegocioException("Só é possível ter meta em uma categoria de despesa");
                }

                cat = nova;
            }

            LocalDate inicio = req.dataInicio().withDayOfMonth(1);

            if(!inicio.equals(meta.getDataInicio()) && inicio.isBefore(LocalDate.now().withDayOfMonth(1))){
                throw new RegraDeNegocioException("A data de início não pode ser de um mês anterior ao atual");
            }

            LocalDate fim = inicio.plusMonths(req.periodo().getMeses()).minusDays(1);

            if(metaRepository.existeSobreposicaoIgnorando(usuarioId, cat.getId(), StatusMeta.ATIVA, inicio, fim, metaId)){
                throw new RegraDeNegocioException("Já existe uma meta ativa para esta categoria neste período");
            }

            meta.setDescricao(req.descricao().trim());
            meta.setPeriodo(req.periodo());
            meta.setValorLimite(req.valorLimite());
            meta.setDataInicio(inicio);
            meta.setDataFim(fim);
            meta.setCategoria(cat);

            Meta salva = metaRepository.save(meta);

            return paraResponse(salva);
        }

        public void encerrar(Long usuarioId, Long metaId){

            buscarUsuarioAtivo(usuarioId);

            Meta meta = metaRepository.findByIdAndUsuarioId(metaId, usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Meta", metaId));

            if(meta.getStatus() == StatusMeta.ENCERRADA){
                throw new RegraDeNegocioException("A meta já está encerrada");
            }

            meta.setStatus(StatusMeta.ENCERRADA);

            metaRepository.save(meta);
        }

        public List<ResponseMetaDTO> listar (Long usuarioId){

            buscarUsuarioAtivo(usuarioId);

            return metaRepository.findByUsuarioId(usuarioId).stream().map(this::paraResponse).toList();
        }

        public ResponseMetaDTO buscarPorId(Long usuarioId, Long metaId){

            buscarUsuarioAtivo(usuarioId);

            Meta meta = metaRepository.findByIdAndUsuarioId(metaId, usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Meta", metaId));

            return paraResponse(meta);
        }


        private Usuario buscarUsuarioAtivo(Long usuarioId){

            Usuario us = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

            if (us.getStatus() != StatusUsuario.ATIVO){
                throw new RegraDeNegocioException("Este usuário não está ativo");
            }

            return us;
        }

        private SituacaoMeta calcularSituacao(Meta meta){

            if (meta.getStatus() == StatusMeta.ENCERRADA){
                return SituacaoMeta.ENCERRADA;
            }

            LocalDate hoje = LocalDate.now();

            if (hoje.isBefore(meta.getDataInicio())){
                return SituacaoMeta.AGENDADA;
            }

            if (hoje.isAfter(meta.getDataFim())){
                return SituacaoMeta.EXPIRADA;
            }

            return SituacaoMeta.EM_ANDAMENTO;
        }

        private ResponseMetaDTO paraResponse(Meta meta){
            return new ResponseMetaDTO(
                    meta.getId(),
                    meta.getDescricao(),
                    meta.getPeriodo(),
                    meta.getValorLimite(),
                    meta.getDataInicio(),
                    meta.getDataFim(),
                    meta.getStatus(),
                    calcularSituacao(meta),
                    meta.getCategoria().getId(),
                    meta.getCategoria().getDescricao()
            );
        }
    }