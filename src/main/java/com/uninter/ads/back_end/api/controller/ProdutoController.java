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
import com.uninter.ads.back_end.application.service.ProdutoService;
import com.uninter.ads.back_end.domain.entity.Produto;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@Tag(name = "ProdutoController", description = "Endpoints para gerenciamento de Produtos")
@RequestMapping(value={ "/produtos"/*, "/produtos/"*/ })
public class ProdutoController {
	
	@Autowired
	private ProdutoService service;
	

	@PostMapping
    public ResponseEntity<ProdutoResponseDTO> create(@Valid @RequestBody ProdutoRequestDTO dtoRequest) {
        // Converte o DTO para Entidade manualmente
        /*Produto entidade = new Produto();
        entidade.setNome(dtoRequest.nome());
        entidade.setPreco(dtoRequest.preco());
        entidade.setDisponivel(dtoRequest.disponivel());*/
        
        // ou com a abordagem "clean code" pode ser feito assim, usando o método toEntity() do DTO:
        Produto entidade = dtoRequest.toEntity();//

        Produto itemCriado = service.create(entidade);

        // Converte a Entidade salva para o DTO de resposta
        /* ProdutoResponseDTO dtoResponse = new ProdutoResponseDTO(
                itemCriado.getId(), itemCriado.getNome(), itemCriado.getPreco(), itemCriado.getDisponivel()
        ); */
        // ou com a abordagem "clean code" pode ser feito assim, usando o construtor do DTO:
        ProdutoResponseDTO dtoResponse = ProdutoResponseDTO.fromEntity(itemCriado);

        // Boa prática REST: retornar 201 Created com a URI do recurso criado
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(itemCriado.getId()).toUri();

        return ResponseEntity.created(uri).body(dtoResponse);
    }


	@PutMapping("/{id}")
    public ResponseEntity<ProdutoResponseDTO> update(@PathVariable Long id, @Valid @RequestBody ProdutoRequestDTO dtoRequest) {
        // Converte DTO para Entidade
        /*Produto entidade = new Produto();
		entidade.setNome(dtoRequest.nome());
		entidade.setPreco(dtoRequest.preco());
		entidade.setDisponivel(dtoRequest.disponivel());*/
        Produto entidade = dtoRequest.toEntity();

		// O Service vai buscar o produto real no banco, atualizar e salvar
		Produto updated = service.update(id, entidade);

        // Converte para DTO de resposta
        /*ProdutoResponseDTO response = new ProdutoResponseDTO(
                updated.getId(), updated.getNome(), updated.getPreco(), updated.getDisponivel()
        );*/
        // ou com a abordagem "clean code" pode ser feito assim, usando o construtor do DTO:
        ProdutoResponseDTO response = ProdutoResponseDTO.fromEntity(updated);

        return ResponseEntity.ok(response);
    }	

    /**
     * findAll
     * se não houver produtos, a API deve retornar uma lista vazia ([]) com status 200 OK. Isso é o padrão REST
     * @return List<ProdutoResponseDTO>
     */
    @GetMapping // com DTO
    public List<ProdutoResponseDTO> findAll() {
      List<Produto> produtos = service.findAll();
    
      return produtos.stream() // Converte a lista de Entidades para lista de DTOs          
          //.map(p -> new ProdutoResponseDTO(p.getId(), p.getNome(), p.getPreco(), p.getDisponivel()))          
          // ou com a abordagem "clean code" pode ser feito assim, usando o construtor do DTO:
          .map(ProdutoResponseDTO::fromEntity)
          .toList();
    }	

    /**
     * findById
     * se não houver produto com o id informado, a API deve retornar status 404 Not Found. Isso é o padrão REST
     * @param id
     * @return
     */
    @GetMapping("/{id}") // com DTO
    public ResponseEntity<ProdutoResponseDTO> findById(@PathVariable Long id) {
        return service.findById(id)
          //.map(p -> ResponseEntity.ok(new ProdutoResponseDTO(p.getId(), p.getNome(), p.getPreco(), p.getDisponivel())))
          // ou com a abordagem "clean code" pode ser feito assim, usando o construtor do DTO:
          .map(p -> ResponseEntity.ok(ProdutoResponseDTO.fromEntity(p)))
          .orElse(ResponseEntity.notFound().build());
    }
	


    @DeleteMapping("/{id}") // padrão rest
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); // Retorna 204 No Content
    }


	/*@DeleteMapping(path = { "/{id}" }) // retornava 200 OK com mensagem de sucesso, mas o padrão REST é retornar 204 No Content
	public ResponseEntity<?> delete(@PathVariable Long id) {
		service.delete(id);	// Se der erro, lança exception
		//return ResponseEntity.ok().build(); // build -> sem corpo
		return ResponseEntity.ok(Map.of("message", "Produto deletado com sucesso"));
	}*/
    
	

    /*@GetMapping(path = { "/{id}" }) // findById sem DTO
	public ResponseEntity<?> findById(@PathVariable Long id) {
		return service.findById(id).map(record -> ResponseEntity.ok().body(record))
				.orElse(ResponseEntity.notFound().build());// build -> sem corpo
	}*/

    /*@GetMapping // findAll sem DTO
	public List<Produto> findAll() {
		return service.findAll(); //ou return repository.findAll();
	}*/
	
	
}


