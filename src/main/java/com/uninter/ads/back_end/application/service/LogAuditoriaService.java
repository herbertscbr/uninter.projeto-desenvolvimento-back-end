package com.uninter.ads.back_end.application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.uninter.ads.back_end.domain.entity.LogAuditoria;
import com.uninter.ads.back_end.domain.enums.LogAuditoriaEnum;
import com.uninter.ads.back_end.infrastructure.repository.LogAuditoriaRepository;


/**
 * LogAuditoriaService
 * não estende GenericService, pois não precisa de operações CRUD completas, apenas registrar logs.
 * 
 */
@Service
public class LogAuditoriaService { // Não estende GenericService. Proposital

    @Autowired
    private LogAuditoriaRepository repository;

    public void registrar(LogAuditoriaEnum acao, String detalhes) {
        repository.save(new LogAuditoria(acao, detalhes));
    }
}
