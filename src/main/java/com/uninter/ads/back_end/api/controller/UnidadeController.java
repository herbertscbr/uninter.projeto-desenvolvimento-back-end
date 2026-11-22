package com.uninter.ads.back_end.api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.uninter.ads.back_end.api.dto.ProdutoRequestDTO;
import com.uninter.ads.back_end.api.dto.ProdutoResponseDTO;
import com.uninter.ads.back_end.api.dto.UnidadeRequestDTO;
import com.uninter.ads.back_end.api.dto.UnidadeResponseDTO;
import com.uninter.ads.back_end.application.service.UnidadeService;
import com.uninter.ads.back_end.domain.entity.Unidade;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


@RestController
@Tag(name = "UnidadeController", description = "Endpoints para gerenciamento de Unidades")
@RequestMapping(value={ "/unidades"/*, "/produtos/"*/ })
public class UnidadeController {
	
	@Autowired
	private UnidadeService service;
	

	@PostMapping
    public ResponseEntity<UnidadeResponseDTO> create(@Valid @RequestBody UnidadeRequestDTO dtoRequest) {
        
        
        //  a abordagem "clean code" pode ser feito assim, usando o método toEntity() do DTO:
        Unidade entidade = dtoRequest.toEntity();//

        Unidade itemCriado = service.create(entidade);

        // Converte a Entidade salva para o DTO de resposta
        UnidadeResponseDTO dtoResponse = new UnidadeResponseDTO(
                itemCriado.getId(), itemCriado.getNome(), itemCriado.getEndereco()
        );

        // Boa prática REST: retornar 201 Created com a URI do recurso criado
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(itemCriado.getId()).toUri();

        return ResponseEntity.created(uri).body(dtoResponse);
    }


	@PutMapping("/{id}")
    public ResponseEntity<UnidadeResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UnidadeRequestDTO dtoRequest) {
        
        Unidade entidade = dtoRequest.toEntity();

		// O Service vai buscar o produto real no banco, atualizar e salvar
		Unidade updated = service.update(id, entidade);

        // Converte para DTO de resposta
        UnidadeResponseDTO response = new UnidadeResponseDTO(
                updated.getId(), updated.getNome(), updated.getEndereco()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping // com DTO
    public List<UnidadeResponseDTO> findAll() {
      List<Unidade> unidades = service.findAll();
    
      return unidades.stream() // Converte a lista de Entidades para lista de DTOs
          .map(u -> new UnidadeResponseDTO(u.getId(), u.getNome(), u.getEndereco()))
          .toList();
    }
	

    @GetMapping("/{id}") // com DTO
    public ResponseEntity<UnidadeResponseDTO> findById(@PathVariable Long id) {
        return service.findById(id)
          .map(u -> ResponseEntity.ok(new UnidadeResponseDTO(u.getId(), u.getNome(), u.getEndereco())))
          .orElse(ResponseEntity.notFound().build());
    }
	
	
    @DeleteMapping("/{id}") 
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); //seguindo padrão rest Retorna "204 No Content".
    }

    /*@DeleteMapping(path = { "/{id}" })
	public ResponseEntity<?> delete(@PathVariable Long id) {
		service.delete(id);	// Se der erro, lança exception
		//return ResponseEntity.ok().build(); // build -> sem corpo
		return ResponseEntity.ok(Map.of("message", "Unidade deletada com sucesso"));
	}*/
	

	
	
}

