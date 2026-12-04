package com.tap.gcbwmp.service;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.entity.*;import com.tap.gcbwmp.exception.BankingException;import com.tap.gcbwmp.repository.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.security.SecureRandom;import java.util.*;
@Service @Transactional(readOnly=true) public class AccountService {
 private final AccountRepository accounts;private final UserRepository users;private final SecureRandom random=new SecureRandom();
 public AccountService(AccountRepository a,UserRepository u){accounts=a;users=u;}
 @Transactional public AccountView create(String email,AccountRequest req){User owner=users.findByEmailIgnoreCase(email).orElseThrow(()->BankingException.notFound("Customer not found"));String number;do{number="GCB"+String.format("%017d",Math.abs(random.nextLong()%100000000000000000L));}while(accounts.findByAccountNumber(number).isPresent());return AccountView.from(accounts.save(new Account(number,owner,req.type())));}
 public List<AccountView> list(String email,boolean banker){if(banker)return accounts.findAll().stream().map(AccountView::from).toList();User u=users.findByEmailIgnoreCase(email).orElseThrow(()->BankingException.notFound("Customer not found"));return accounts.findByCustomerIdOrderByCreatedAtDesc(u.getId()).stream().map(AccountView::from).toList();}
 public AccountView get(Long id,String email,boolean banker){Account a=accounts.findById(id).orElseThrow(()->BankingException.notFound("Account not found"));ensureOwner(a,email,banker);return AccountView.from(a);}
 @Transactional public AccountView status(Long id,Account.Status status){Account a=accounts.findById(id).orElseThrow(()->BankingException.notFound("Account not found"));a.setStatus(status);return AccountView.from(a);}
 public static void ensureOwner(Account a,String email,boolean banker){if(!banker&&!a.getCustomer().getEmail().equalsIgnoreCase(email))throw BankingException.forbidden("You cannot access this account");}
}
