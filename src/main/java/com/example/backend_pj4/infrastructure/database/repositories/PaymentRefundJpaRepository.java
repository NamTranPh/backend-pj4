package com.example.backend_pj4.infrastructure.database.repositories;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import com.example.backend_pj4.infrastructure.database.entities.PaymentRefundJpaEntity;
import com.example.backend_pj4.common.constants.enums.RefundStatus;
import com.example.backend_pj4.domain.model.RefundStatisticsSnapshot;

public interface PaymentRefundJpaRepository extends 
        JpaRepository<PaymentRefundJpaEntity, String>,
        JpaSpecificationExecutor<PaymentRefundJpaEntity> {

    @Override
    @EntityGraph(attributePaths = "user")
    Page<PaymentRefundJpaEntity> findAll(Specification<PaymentRefundJpaEntity> spec, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM PaymentRefundJpaEntity r WHERE r.id = :id")
    Optional<PaymentRefundJpaEntity> findByIdForUpdate(@Param("id") String id);

    @EntityGraph(attributePaths = "user")
    List<PaymentRefundJpaEntity> findByPaymentOrder_IdOrderByCreatedAtDesc(String paymentOrderId);

    @Query("SELECT new com.example.backend_pj4.domain.model.RefundStatisticsSnapshot(" +
            "COUNT(r), " +
            "COALESCE(SUM(CASE WHEN r.status = :completed THEN r.amount ELSE 0 END), 0), " +
            "COALESCE(SUM(CASE WHEN r.status = :completed THEN 1L ELSE 0L END), 0L), " +
            "COALESCE(SUM(CASE WHEN r.status = :requested THEN 1L ELSE 0L END), 0L), " +
            "COALESCE(SUM(CASE WHEN r.status = :rejected THEN 1L ELSE 0L END), 0L)) " +
            "FROM PaymentRefundJpaEntity r " +
            "WHERE (:fromDate IS NULL OR r.requestedAt >= :fromDate) " +
            "AND (:toDate IS NULL OR r.requestedAt <= :toDate)")
    RefundStatisticsSnapshot getStatistics(
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            @Param("completed") RefundStatus completed,
            @Param("requested") RefundStatus requested,
            @Param("rejected") RefundStatus rejected);
}
