package com.tap.gcbwmp.service;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.repository.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.math.BigDecimal;
@Service @Transactional(readOnly=true) public class DashboardService {
 private final UserRepository users;private final AccountRepository accounts;private final TransactionRepository txs;private final CustomerService customers;private final TransactionService transactions;
 public DashboardService(UserRepository u,AccountRepository a,TransactionRepository t,CustomerService c,TransactionService x){users=u;accounts=a;txs=t;customers=c;transactions=x;}
 public CustomerDashboard customer(String email){UserView u=customers.me(email);var as=accounts.findByCustomerIdOrderByCreatedAtDesc(u.id()).stream().map(AccountView::from).toList();BigDecimal balance=accounts.sumActiveBalance(u.id(),com.tap.gcbwmp.entity.Account.Status.ACTIVE);return new CustomerDashboard(u,as.size(),balance==null?BigDecimal.ZERO:balance,as,transactions.list(email,false,true));}
 public BankerDashboard banker(){return new BankerDashboard(users.countActiveCustomers(),accounts.count(),txs.count(),txs.totalVolume(com.tap.gcbwmp.entity.BankTransaction.Status.COMPLETED),accounts.countByStatus(com.tap.gcbwmp.entity.Account.Status.ACTIVE),accounts.countByStatus(com.tap.gcbwmp.entity.Account.Status.INACTIVE));}
}
