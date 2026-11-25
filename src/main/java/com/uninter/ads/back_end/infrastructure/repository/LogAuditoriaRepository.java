package com.uninter.ads.back_end.infrastructure.repository;

import org.springframework.stereotype.Repository;
import com.uninter.ads.back_end.domain.entity.LogAuditoria;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository
public interface LogAuditoriaRepository  extends JpaRepository<LogAuditoria, Long> {

}
