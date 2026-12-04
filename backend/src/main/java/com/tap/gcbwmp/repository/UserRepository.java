package com.tap.gcbwmp.repository;
import com.tap.gcbwmp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface UserRepository extends JpaRepository<User,Long> {
 Optional<User> findByEmailIgnoreCase(String email); boolean existsByEmailIgnoreCase(String email); boolean existsByMobileNumber(String mobile);
 @org.springframework.data.jpa.repository.Query("select distinct u from User u join u.roles r where r.name='ROLE_CUSTOMER'") java.util.List<User> findCustomers();
 @org.springframework.data.jpa.repository.Query("select count(distinct u.id) from User u join u.roles r where r.name='ROLE_CUSTOMER' and u.active=true") long countActiveCustomers();
}
