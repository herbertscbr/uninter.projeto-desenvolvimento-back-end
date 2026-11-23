package com.uninter.ads.back_end.api.controller;

import com.uninter.ads.back_end.api.dto.PedidoRequestDTO;
import com.uninter.ads.back_end.api.dto.PedidoRequestDTOAtualizaStatus;
import com.uninter.ads.back_end.api.dto.PedidoResponseDTO;
import com.uninter.ads.back_end.application.service.PedidoService;
import com.uninter.ads.back_end.domain.entity.Pedido;
import com.uninter.ads.back_end.domain.enums.CanalPedidoEnum;
import jakarta.validation.Valid;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    @Autowired
    private PedidoService service;

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody PedidoRequestDTO dto) {
        // Chama o Service que orquestra tudo (busca, calcula, chama mock e salva)
        Pedido itemCriado = service.criarPedido(dto);
        
        // Monta o DTO de resposta para não expor a entidade inteira
        PedidoResponseDTO response = PedidoResponseDTO.fromEntity(itemCriado);

        return ResponseEntity.status(201).body(response);
    }
    

    // GET /pedidos?canalPedido=TOTEM (opcional)
    @GetMapping
    public List<PedidoResponseDTO> findAll(@RequestParam(required = false) CanalPedidoEnum canalPedido) {
        // O Service resolve a lógica do nulo
        List<Pedido> pedidos = service.findAll(canalPedido);
        
        // Converte para DTO
        return  pedidos.stream()
                .map(PedidoResponseDTO::fromEntity)
                .toList();
    }
	

    @GetMapping("/{id}") // com DTO
    public ResponseEntity<PedidoResponseDTO> findById(@PathVariable Long id) {
        return service.findById(id)
          .map(u -> ResponseEntity.ok( PedidoResponseDTO.fromEntity(u)) )
          .orElse(ResponseEntity.notFound().build());
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDTO> atualizarStatus(
            @PathVariable Long id, 
            @Valid @RequestBody PedidoRequestDTOAtualizaStatus dtoRequest) {
        
        
        Pedido pedidoAtualizado = service.atualizarStatus(id, dtoRequest.novoStatus());
        
        return ResponseEntity.ok(PedidoResponseDTO.fromEntity(pedidoAtualizado));
    }


    /*@DeleteMapping("/{id}") // não será implemetnado, pois não faz sentido deletar um pedido, mas sim atualizar o status para CANCELADO.
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); //seguindo padrão rest Retorna "204 No Content".
    }*/
}
