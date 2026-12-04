package com.tap.gcbwmp.repository;
import com.tap.gcbwmp.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.math.BigDecimal;
public interface TransactionRepository extends JpaRepository<BankTransaction,Long> {
 Optional<BankTransaction> findByReferenceNumber(String ref); Optional<BankTransaction> findByIdempotencyKey(String key);
 List<BankTransaction> findTop10BySourceAccountCustomerIdOrDestinationAccountCustomerIdOrderByCreatedAtDesc(Long sourceOwner,Long destinationOwner);
 List<BankTransaction> findTop100BySourceAccountCustomerIdOrDestinationAccountCustomerIdOrderByCreatedAtDesc(Long sourceOwner,Long destinationOwner);
 List<BankTransaction> findTop100ByOrderByCreatedAtDesc();
 long countByStatus(BankTransaction.Status status);
 @org.springframework.data.jpa.repository.Query("select coalesce(sum(t.amount),0) from BankTransaction t where t.status=:status") BigDecimal totalVolume(@org.springframework.data.repository.query.Param("status") BankTransaction.Status status);
}
