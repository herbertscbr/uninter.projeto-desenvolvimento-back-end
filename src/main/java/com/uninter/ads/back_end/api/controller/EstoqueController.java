package com.uninter.ads.back_end.api.controller;


import com.uninter.ads.back_end.api.dto.CardapioResponseDTO;
import com.uninter.ads.back_end.api.dto.MovimentacaoEstoqueRequestDTO;
import com.uninter.ads.back_end.api.dto.MovimentacaoEstoqueResponseDTO;
import com.uninter.ads.back_end.api.dto.ProdutoResponseDTO;
import com.uninter.ads.back_end.application.service.EstoqueService;
import com.uninter.ads.back_end.domain.entity.Estoque;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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


   /**
    * se a lista estiver vazia, a API deve retornar uma lista vazia ([]) com status 200 OK. Isso é o padrão REST
    * @param unidadeId
    * @return
    */
    @GetMapping("/unidades/{unidadeId}/cardapio")
    public List<CardapioResponseDTO> buscarCardapio(@PathVariable Long unidadeId) {
        List<Estoque> estoques = service.buscarCardapioPorUnidade(unidadeId);
        
        // Converte a lista de Estoque para a lista de DTO do Cardápio
        return estoques.stream()
                /* .map(e -> new CardapioResponseDTO(
                        e.getUnidade().getId(),
                        e.getUnidade().getNome(),
                        e.getProduto().getId(),
                        e.getProduto().getNome(),
                        e.getProduto().getPreco(),
                        e.getQuantidade()
                ))*/
                // abordagem clean code:
                 .map(CardapioResponseDTO::fromEntity)
                //.map(e -> ResponseEntity.ok(CardapioResponseDTO.fromDto(e)))
                .toList();
            
    //return lista;//ResponseEntity.ok(response);
}
}