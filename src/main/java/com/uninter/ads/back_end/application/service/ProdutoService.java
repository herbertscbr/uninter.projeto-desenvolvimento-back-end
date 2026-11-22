package com.uninter.ads.back_end.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import com.uninter.ads.back_end.domain.entity.Produto;



/**
 * ProdutoService
 * 
 * Serviço para gerenciamento de produtos.
 */
@Service
public class ProdutoService extends GenericService<Produto, Long> {
	
	/**
	 * Construtor ProdutoService
	 * 
	 * @param repository
	 */
	@Autowired
	public ProdutoService(JpaRepository<Produto, Long> repository) {
		super(repository);// Passa o repository para o pai (GenericService) para que ele possa usar os métodos do JpaRepository
	}

    /**
     * Atualiza um produto existente com base no ID fornecido.
     * @param id
     * @param Produto
     * @return
     */
	public Produto update(Long id, Produto itemAtualizado) {
		Produto itemFind = findById(id) //USANDO MÉTODO DO PAI GenericService. Antes era repository.findById
	            .orElseThrow(() -> new RuntimeException("Produto não encontrado"));
	        
	    itemFind.setNome(itemAtualizado.getNome());
    	itemFind.setPreco(itemAtualizado.getPreco());
    	itemFind.setDisponivel(itemAtualizado.getDisponivel());
    	return repository.save(itemFind); // ou create(itemFind)
	}
	
	/**
	 * Cria um novo produto com base no Produto fornecido.
	 * @param Produto
	 * @return Produto
	 */
	public Produto create(Produto produto) {
		return repository.save(produto);
    }

 

	// ######################################################################
	//RETIRADOS: estão todos na classe abstrata "GenericService"
	/*public List<Produto> findAll() {
		return repository.findAll();
	}*
	
	/*public Optional<Produto> findById(Long id) {
		return repository.findById(id);
	}*/	
	
	/*public Produto create(Produto item) {
		return repository.save(item);
	}*/	
	
	/*public void delete( Long id) {
		if (!repository.existsById(id)) {
	        throw new RuntimeException("Produto não encontrado");
	    }
	    repository.deleteById(id);		
	}*/

}
