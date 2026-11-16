package com.uninter.ads.back_end.infrastructure.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uninter.ads.back_end.domain.entity.Unidade;

@Repository
public interface UnidadeRepository extends JpaRepository<Unidade, Long>{

}
