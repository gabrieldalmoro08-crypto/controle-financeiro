package com.gabrieldalmoro.controlefinanceiro.controller;


import com.gabrieldalmoro.controlefinanceiro.dto.request.RequestMetaDTO;
import com.gabrieldalmoro.controlefinanceiro.dto.response.ResponseMetaDTO;
import com.gabrieldalmoro.controlefinanceiro.service.MetaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/usuarios/{usuarioId}/metas")
public class MetaController {

    private final MetaService metaService;

    public MetaController(MetaService metaService) {
        this.metaService = metaService;
    }

    @PostMapping
    public ResponseEntity<ResponseMetaDTO> cadastrar(@PathVariable Long usuarioId, @Valid @RequestBody RequestMetaDTO req){
        ResponseMetaDTO meta = metaService.cadastrar(usuarioId, req);

        return ResponseEntity.status(HttpStatus.CREATED).body(meta);
    }

    @PutMapping("/{metaId}")
    public ResponseEntity<ResponseMetaDTO> atualizar(@PathVariable Long usuarioId, @PathVariable Long metaId, @Valid @RequestBody RequestMetaDTO req){
        ResponseMetaDTO meta = metaService.atualizar(usuarioId, metaId, req);

        return ResponseEntity.ok(meta);
    }

    @PatchMapping("/{metaId}/encerrar")
    public ResponseEntity<Void> encerrar(@PathVariable Long usuarioId, @PathVariable Long metaId){
        metaService.encerrar(usuarioId, metaId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<ResponseMetaDTO>> listar(@PathVariable Long usuarioId){
        List<ResponseMetaDTO> lista = metaService.listar(usuarioId);

        return ResponseEntity.ok(lista);
    }

    @GetMapping("/{metaId}")
    public ResponseEntity<ResponseMetaDTO> buscarPorId(@PathVariable Long usuarioId, @PathVariable Long metaId){
        ResponseMetaDTO meta = metaService.buscarPorId(usuarioId, metaId);

        return ResponseEntity.ok(meta);
    }
}
