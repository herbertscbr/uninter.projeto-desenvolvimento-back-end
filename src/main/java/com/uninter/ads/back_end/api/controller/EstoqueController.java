package com.uninter.ads.back_end.api.controller;


import com.uninter.ads.back_end.api.dto.MovimentacaoEstoqueRequestDTO;
import com.uninter.ads.back_end.api.dto.MovimentacaoEstoqueResponseDTO;
import com.uninter.ads.back_end.application.service.EstoqueService;
import com.uninter.ads.back_end.domain.entity.Estoque;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Tag(name = "EstoqueController", description = "Endpoints para movimentação de estoque")
@RequestMapping("/estoques")
public class EstoqueController {

    @Autowired
    private EstoqueService service;

    @PostMapping("/movimentar")
    public ResponseEntity<MovimentacaoEstoqueResponseDTO> movimentar(@Valid @RequestBody MovimentacaoEstoqueRequestDTO dto) {
        
        // Chama o service que faz a lógica de somar ou subtrair
        Estoque estoqueAtualizado = service.movimentarEstoque(
                dto.produtoId(), 
                dto.unidadeId(), 
                dto.quantidade(), 
                dto.tipo()
        );

        return ResponseEntity.ok(MovimentacaoEstoqueResponseDTO.fromEntity(estoqueAtualizado)); // padronizado com uso de um DTO de response
        /*
        abordagem sem usar o  DTO:
        return ResponseEntity.ok(Map.of(
                "mensagem", "Estoque movimentado com sucesso!",
                "quantidadeAtual", estoqueAtualizado.getQuantidade()
        ));*/
    }
}