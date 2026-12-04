package com.tap.gcbwmp.repository;
import com.tap.gcbwmp.entity.Account;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
import java.math.BigDecimal;
public interface AccountRepository extends JpaRepository<Account,Long> {
 List<Account> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
 Optional<Account> findByAccountNumber(String number);
 long countByStatus(Account.Status status);
 @Query("select coalesce(sum(a.balance),0) from Account a where a.customer.id=:userId and a.status=:status") BigDecimal sumActiveBalance(@Param("userId") Long userId,@Param("status") Account.Status status);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from Account a where a.id=:id") Optional<Account> lockById(@Param("id") Long id);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select a from Account a where a.id in :ids order by a.id") List<Account> lockAllByIds(@Param("ids") Collection<Long> ids);
}
