package com.uninter.ads.back_end.api.controller;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.uninter.ads.back_end.api.dto.UsuarioRequestDTO;
import com.uninter.ads.back_end.api.dto.UsuarioResponseDTO;
import com.uninter.ads.back_end.application.service.UsuarioService;
import com.uninter.ads.back_end.domain.entity.Usuario;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;


@RestController
@Tag(name = "UsuarioController", description = "Endpoints para gerenciamento de Usuários")
@RequestMapping(value={ "/usuarios" })
public class UsuarioController {
	
	@Autowired
	private UsuarioService service;
	

	@PostMapping
    public ResponseEntity<UsuarioResponseDTO> create(@Valid @RequestBody UsuarioRequestDTO dtoRequest) {
        
        
        //  a abordagem "clean code" pode ser feito assim, usando o método toEntity() do DTO:
        Usuario entidade = dtoRequest.toEntity();//

        Usuario itemCriado = service.create(entidade);

        // Converte a Entidade salva para o DTO de resposta
        UsuarioResponseDTO dtoResponse = UsuarioResponseDTO.fromEntity(itemCriado);

        // Boa prática REST: retornar 201 Created com a URI do recurso criado
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(itemCriado.getId()).toUri();

        return ResponseEntity.created(uri).body(dtoResponse);
    }


	@PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> update(@PathVariable Long id, @Valid @RequestBody UsuarioRequestDTO dtoRequest) {
        
        Usuario entidade = dtoRequest.toEntity();

		// O Service vai buscar o produto real no banco, atualizar e salvar
		Usuario updated = service.update(id, entidade);

        // Converte para DTO de resposta
        UsuarioResponseDTO response = UsuarioResponseDTO.fromEntity(updated);

        return ResponseEntity.ok(response);
    }

    @GetMapping // com DTO
    public List<UsuarioResponseDTO> findAll() {
      List<Usuario> usuarios = service.findAll();
    
      return usuarios.stream() // Converte a lista de Entidades para lista de DTOs
          .map(UsuarioResponseDTO::fromEntity)
          .toList();
    }
	

    @GetMapping("/{id}") // com DTO
    public ResponseEntity<UsuarioResponseDTO> findById(@PathVariable Long id) {
        return service.findById(id)
          .map(u -> ResponseEntity.ok(UsuarioResponseDTO.fromEntity(u)))
          .orElse(ResponseEntity.notFound().build());
    }
	
	
    @DeleteMapping("/{id}") 
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build(); //seguindo padrão rest Retorna "204 No Content".
    }

    // não foi criada DTO. Retornando ResponseEntity<?>
    @GetMapping("/{id}/pontos")
    public ResponseEntity<?> consultarPontos(@PathVariable Long id) {
        Usuario usuario = service.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
                
        return ResponseEntity.ok(Map.of(
                "cliente", usuario.getNome(),
                "pontos", usuario.getPontos(),
                "consentimentoLgpd", usuario.getConsentimentoLgpd()
        ));
    }

    // não foi criada DTO. Retornando ResponseEntity<?> 
    @PatchMapping("/{id}/pontos/resgatar")
    public ResponseEntity<?> resgatarPontos(@PathVariable Long id, @RequestParam Integer quantidade) {
        
        Usuario usuarioPontosAtualizados = service.resgatarPontos(id, quantidade);
        
        return ResponseEntity.ok(Map.of("mensagem", "Pontos resgatados com sucesso", "novoSaldo", usuarioPontosAtualizados.getPontos()));
    }
	
	
}


