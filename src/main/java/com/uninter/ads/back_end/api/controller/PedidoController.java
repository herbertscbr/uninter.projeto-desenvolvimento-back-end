package com.uninter.ads.back_end.api.controller;

import com.uninter.ads.back_end.api.dto.PedidoRequestDTO;
import com.uninter.ads.back_end.api.dto.PedidoResponseDTO;
import com.uninter.ads.back_end.api.dto.ProdutoResponseDTO;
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
    private PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<?> criarPedido(@Valid @RequestBody PedidoRequestDTO dto) {
        // Chama o Service que orquestra tudo (busca, calcula, chama mock e salva)
        Pedido pedido = pedidoService.criarPedido(dto);
        
        // Monta o DTO de resposta para não expor a entidade inteira
        PedidoResponseDTO response = new PedidoResponseDTO(
                pedido.getId(),
                pedido.getStatus().name(),
                pedido.getCanalPedido().name(),
                pedido.getValorTotal()
        );

        return ResponseEntity.status(201).body(response);
    }
    
    // Outros endpoints (findAll, findById, etc)  pode ser colocar usando o pedidoService genérico

    // GET /pedidos?canalPedido=TOTEM
    @GetMapping
    public List<PedidoResponseDTO> findAll(@RequestParam(required = false) CanalPedidoEnum canalPedido) {
        // O Service resolve a lógica do nulo
        List<Pedido> pedidos = pedidoService.findAll(canalPedido);
        
        // Converte para DTO
        return  pedidos.stream()
                .map(p -> new PedidoResponseDTO(
                        p.getId(), 
                        p.getStatus().name(), 
                        p.getCanalPedido().name(), 
                        p.getValorTotal()
                )).toList();
                
        
    }

    /*@GetMapping(path = { "/{id}" })
	public ResponseEntity<?> findById(@PathVariable Long id) {
		return pedidoService.findById(id).map(record -> ResponseEntity.ok().body(record))
				.orElse(ResponseEntity.notFound().build());// build -> sem corpo
	}*/
}
