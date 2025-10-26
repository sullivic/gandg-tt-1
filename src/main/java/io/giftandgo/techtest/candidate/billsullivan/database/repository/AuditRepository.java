package io.giftandgo.techtest.candidate.billsullivan.database.repository;

import io.giftandgo.techtest.candidate.billsullivan.database.entities.AuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AuditRepository extends JpaRepository<AuditEntity, UUID> {
}