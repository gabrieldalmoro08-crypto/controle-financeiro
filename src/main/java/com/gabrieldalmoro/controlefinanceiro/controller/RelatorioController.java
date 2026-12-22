package com.gabrieldalmoro.controlefinanceiro.controller;

import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseRelatorioCompletoDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseConsumoMetaDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseResumoPeriodoDTO;
import com.gabrieldalmoro.controlefinanceiro.model.enums.TipoCategoria;
import com.gabrieldalmoro.controlefinanceiro.service.RelatorioService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/usuarios/{usuarioId}/relatorios")
public class RelatorioController {

    private final RelatorioService relatorioService;

    public RelatorioController(RelatorioService relatorioService) {
        this.relatorioService = relatorioService;
    }

    @GetMapping("/meta/{metaId}")
    public ResponseEntity<ResponseConsumoMetaDTO> consumoDaMeta(@PathVariable Long usuarioId, @PathVariable Long metaId){
        ResponseConsumoMetaDTO resp = relatorioService.consultarConsumo(usuarioId, metaId);

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/resumo")
    public ResponseEntity<ResponseResumoPeriodoDTO> saldoNoPeriodo(@PathVariable Long usuarioId, @RequestParam LocalDate inicio, @RequestParam LocalDate fim){
        ResponseResumoPeriodoDTO resp = relatorioService.saldoNoPeriodo(usuarioId, inicio, fim);

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/por-categoria")
    public ResponseEntity<ResponseRelatorioCompletoDTO> resumoPorTipo(@PathVariable Long usuarioId, @RequestParam TipoCategoria tipo, @RequestParam LocalDate inicio, @RequestParam LocalDate fim){
        ResponseRelatorioCompletoDTO resp = relatorioService.resumoPorTipo(usuarioId, tipo, inicio, fim);

        return ResponseEntity.ok(resp);
    }
}
