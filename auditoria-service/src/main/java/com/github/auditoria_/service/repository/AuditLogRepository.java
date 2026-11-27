package com.github.auditoria_.service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.github.auditoria_.service.model.AuditLog;

@Repository 
public interface AuditLogRepository extends JpaRepository<AuditLog,Long>{

}
