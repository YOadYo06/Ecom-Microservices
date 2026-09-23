package com.yoadyo.ecommerce.audit.service;

import com.yoadyo.ecommerce.audit.dto.AuditEventDTO;
import com.yoadyo.ecommerce.audit.mapper.AuditMapper;
import com.yoadyo.ecommerce.audit.repository.AuditRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
@RequiredArgsConstructor
@Service
public class AuditService {

    private final AuditRepository auditRepository;
    private final AuditMapper auditMapper;


    public void processAuditEvent(AuditEventDTO auditEventDTO){
        auditRepository.save(auditMapper.toEntity(auditEventDTO));
    }
}
