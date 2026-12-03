package com.gabrieldalmoro.controlefinanceiro.controller;

import com.gabrieldalmoro.controlefinanceiro.dto.request.RequestTransacaoDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseTransacaoDTO;
import com.gabrieldalmoro.controlefinanceiro.service.TransacaoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios/{usuarioId}/transacoes")
public class TransacaoController {

    private final TransacaoService transacaoService;

    public TransacaoController(TransacaoService transacaoService) {
        this.transacaoService = transacaoService;
    }

    @PostMapping
    public ResponseEntity<ResponseTransacaoDTO> cadastrar(@PathVariable Long usuarioId, @Valid @RequestBody RequestTransacaoDTO req){

        ResponseTransacaoDTO r = transacaoService.cadastrar(usuarioId, req);

        return ResponseEntity.status(HttpStatus.CREATED).body(r);
    }

    @PutMapping("/{transacaoId}")
    public ResponseEntity<ResponseTransacaoDTO> atualizar(@PathVariable Long usuarioId, @PathVariable Long transacaoId, @Valid @RequestBody RequestTransacaoDTO req){

        ResponseTransacaoDTO r = transacaoService.atualizar(usuarioId, transacaoId, req);

        return ResponseEntity.ok(r);
    }

    @PatchMapping("/{transacaoId}/inativar")
    public ResponseEntity<Void> inativar(@PathVariable Long usuarioId, @PathVariable Long transacaoId){

        transacaoService.inativar(usuarioId, transacaoId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ResponseTransacaoDTO>> listar(@PathVariable Long usuarioId){

        List<ResponseTransacaoDTO> lista = transacaoService.listar(usuarioId);

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{transacaoId}")
    public ResponseEntity<ResponseTransacaoDTO> buscarPorId(@PathVariable Long usuarioId, @PathVariable Long transacaoId){

        ResponseTransacaoDTO r = transacaoService.listarPorId(usuarioId, transacaoId);

        return ResponseEntity.ok(r);
    }
}