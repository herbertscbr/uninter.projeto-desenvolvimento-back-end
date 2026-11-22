package com.uninter.ads.back_end.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import com.uninter.ads.back_end.domain.entity.Unidade;
 

/**
 * UnidadeService
 * 
 * Serviço/Business para gerenciamento de Unidades.
 */
@Service
public class UnidadeService extends GenericService<Unidade, Long> {
	

	/**
	 * Construtor UnidadeService
	 * @param repository
	 */
	@Autowired
	public UnidadeService(JpaRepository<Unidade, Long> repository) {
		super(repository);
	}

    
	/**
	 * create
	 * 
	 * @param item
	 * @return
	 */
	public Unidade create(Unidade item) {		
		return repository.save(item);
    }


	/**
	 * update
	 * 
     * Atualiza uma unidade existente com base no ID fornecido.
     * @param id
     * @param unidade
     * @return
     */
	public Unidade update(Long id, Unidade itemAtualizado) {
		Unidade itemFind = findById(id) //USANDO MÉTODO DO PAI GenericService.
	            .orElseThrow(() -> new RuntimeException("Unidade não encontrada"));
	        
	    itemFind.setNome(itemAtualizado.getNome());
		itemFind.setEndereco(itemAtualizado.getEndereco());

    	return repository.save(itemFind); // ou create(itemFind)
	}

}
