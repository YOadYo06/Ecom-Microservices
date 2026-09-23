package com.yoadyo.ecommerce.audit.mapper;

import com.yoadyo.ecommerce.audit.dto.AuditEventDTO;
import com.yoadyo.ecommerce.audit.entity.AuditLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface  AuditMapper {
    @Mapping(target = "id", ignore = true)
    AuditLog toEntity(AuditEventDTO auditEventDTO);

    AuditEventDTO toDto(AuditLog auditLog);

}
