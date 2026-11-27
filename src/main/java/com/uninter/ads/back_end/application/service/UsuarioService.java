package com.uninter.ads.back_end.application.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.uninter.ads.back_end.domain.entity.Usuario;
import com.uninter.ads.back_end.domain.enums.LogAuditoriaEnum;
 

/**
 * UsuarioService
 * 
 * Serviço/Business para gerenciamento de Usuários.
 */
@Service
public class UsuarioService extends GenericService<Usuario, Long> {
	
	@Autowired
    private PasswordEncoder passwordEncoder;

	@Autowired 
	private LogAuditoriaService logAuditoriaService;


	/**
	 * Construtor UsuarioService
	 * @param repository
	 */
	@Autowired
	public UsuarioService(JpaRepository<Usuario, Long> repository) {
		super(repository);
	}

    
	/**
	 * create
	 * ficou diferente dos outros casos de uso. Há este IF para a data de consentimento.
	 * 
	 * @param item
	 * @return
	 */
	public Usuario create(Usuario item) {
		// Criptografa a senha antes de salvar
        item.setSenha(passwordEncoder.encode(item.getSenha()));
        
        // Registra a data de consentimento se ele aceitou
        if (Boolean.TRUE.equals(item.getConsentimentoLgpd())) {
            item.setDataConsentimento(LocalDateTime.now());
        }
		return repository.save(item);
    }


	/**
	 * update
	 * 
     * Atualiza um Usuario existente com base no ID fornecido.
     * @param id
     * @param Usuario
     * @return
     */
	public Usuario update(Long id, Usuario itemAtualizado) {
		Usuario itemFind = findById(id) //USANDO MÉTODO DO PAI GenericService.
	            .orElseThrow(() -> new RuntimeException("Usuario não encontrada"));
	        
	    itemFind.setNome(itemAtualizado.getNome());
		itemFind.setEmail(itemAtualizado.getEmail());
		itemFind.setPerfil(itemAtualizado.getPerfil());
    	return repository.save(itemFind); // ou create(itemFind)
	}


	
	public Usuario resgatarPontos(Long id, Integer quantidade) {
		Usuario usuario = findById(id).orElseThrow(() -> new RuntimeException("Usuário não encontrado"));
		
		if (usuario.getPontos() < quantidade) {
			throw new RuntimeException("Saldo insuficiente");
		}
		
		usuario.setPontos(usuario.getPontos() - quantidade);
		
		// 1. Salva primeiro
    	Usuario usuarioSalvo = repository.save(usuario); 
    
   	 	// 2. Registra a auditoria depois (com o e-mail do objeto salvo)
    	logAuditoriaService.registrar(LogAuditoriaEnum.RESGATE_PONTOS, "Cliente " + usuarioSalvo.getEmail() + " resgatou " + quantidade + " pontos.");
		
    	return usuarioSalvo;
	}

}
