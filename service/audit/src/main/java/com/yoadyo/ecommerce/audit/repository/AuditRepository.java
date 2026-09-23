package com.yoadyo.ecommerce.audit.repository;

import com.yoadyo.ecommerce.audit.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditRepository extends JpaRepository<AuditLog, Long> {
}
