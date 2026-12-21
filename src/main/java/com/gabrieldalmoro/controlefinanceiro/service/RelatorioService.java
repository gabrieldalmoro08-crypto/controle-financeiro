package com.gabrieldalmoro.controlefinanceiro.service;

import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseRelatorioCompletoDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseConsumoMetaDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseTotalCategoriaDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseResumoPeriodoDTO;
import com.gabrieldalmoro.controlefinanceiro.exception.RecursoNaoEncontradoException;
import com.gabrieldalmoro.controlefinanceiro.exception.RegraDeNegocioException;
import com.gabrieldalmoro.controlefinanceiro.model.Meta;
import com.gabrieldalmoro.controlefinanceiro.model.Usuario;
import com.gabrieldalmoro.controlefinanceiro.model.enums.NivelConsumo;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusTransacao;
import com.gabrieldalmoro.controlefinanceiro.model.enums.StatusUsuario;
import com.gabrieldalmoro.controlefinanceiro.model.enums.TipoCategoria;
import com.gabrieldalmoro.controlefinanceiro.repository.MetaRepository;
import com.gabrieldalmoro.controlefinanceiro.repository.TransacaoRepository;
import com.gabrieldalmoro.controlefinanceiro.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
public class RelatorioService {

    private static final BigDecimal LIMIAR_ATENCAO = new BigDecimal("0.80");
    private final MetaRepository metaRepository;
    private final TransacaoRepository transacaoRepository;
    private final UsuarioRepository usuarioRepository;

    public RelatorioService(MetaRepository metaRepository, TransacaoRepository transacaoRepository, UsuarioRepository usuarioRepository) {
        this.metaRepository = metaRepository;
        this.transacaoRepository = transacaoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ResponseConsumoMetaDTO consultarConsumo(Long usuarioId, Long metaId){

        buscarUsuarioAtivo(usuarioId);

        Meta meta = metaRepository.findByIdAndUsuarioId(metaId, usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Meta", metaId));

        BigDecimal gasto = transacaoRepository.somaPorCategoria(usuarioId, meta.getCategoria().getId(), StatusTransacao.ATIVA, meta.getDataInicio(), meta.getDataFim());

        return montarConsumo(meta, gasto);
    }

    public ResponseResumoPeriodoDTO saldoNoPeriodo(Long usuarioId, LocalDate inicio, LocalDate fim){

        buscarUsuarioAtivo(usuarioId);

        if(fim.isBefore(inicio)){
            throw new RegraDeNegocioException("A data final não pode ser anterior à data inicial");
        }

        BigDecimal receita = transacaoRepository.resumoPeriodo(usuarioId, StatusTransacao.ATIVA, TipoCategoria.RECEITA, inicio, fim);

        BigDecimal despesa = transacaoRepository.resumoPeriodo(usuarioId, StatusTransacao.ATIVA, TipoCategoria.DESPESA, inicio, fim);

        BigDecimal saldo = receita.subtract(despesa);


        return new ResponseResumoPeriodoDTO(inicio, fim, receita, despesa, saldo);
    }

    public ResponseRelatorioCompletoDTO resumoPorTipo(Long usuarioId, TipoCategoria tipo, LocalDate inicio, LocalDate fim){

        buscarUsuarioAtivo(usuarioId);

        if(fim.isBefore(inicio)){
            throw new RegraDeNegocioException("A data final não pode ser anterior à data inicial");
        }

        List<ResponseTotalCategoriaDTO> lista = transacaoRepository.totalPorCategoria(usuarioId, StatusTransacao.ATIVA, tipo, inicio, fim);

        BigDecimal total = transacaoRepository.resumoPeriodo(usuarioId, StatusTransacao.ATIVA, tipo, inicio, fim);

        return new ResponseRelatorioCompletoDTO(lista, total);
    }


    private NivelConsumo calcularNivel(BigDecimal gasto, BigDecimal limite){

        BigDecimal corte = limite.multiply(LIMIAR_ATENCAO);

        if(gasto.compareTo(limite) > 0){
            return NivelConsumo.ESTOURADA;
        }

        if(gasto.compareTo(corte) >= 0){
            return NivelConsumo.ATENCAO;
        }

        return NivelConsumo.DENTRO_DO_LIMITE;
    }

    private ResponseConsumoMetaDTO montarConsumo(Meta meta, BigDecimal gasto){

        BigDecimal limite = meta.getValorLimite();

        BigDecimal restante = limite.subtract(gasto);

        BigDecimal percentual = gasto.multiply(new BigDecimal("100"))
                .divide(limite, 2, RoundingMode.HALF_UP);

        NivelConsumo nivel = calcularNivel(gasto, limite);

        return new ResponseConsumoMetaDTO(meta.getId(), limite, gasto, restante, percentual, nivel);
    }

    private Usuario buscarUsuarioAtivo(Long usuarioId){

        Usuario us = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", usuarioId));

        if (us.getStatus() != StatusUsuario.ATIVO){
            throw new RegraDeNegocioException("Este usuário não está ativo");
        }

        return us;
    }
}
