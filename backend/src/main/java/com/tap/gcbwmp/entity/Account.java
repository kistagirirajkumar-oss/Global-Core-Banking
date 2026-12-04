package com.tap.gcbwmp.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name="accounts", indexes=@Index(name="ix_accounts_owner",columnList="customer_id"))
public class Account {
    public enum Type { SAVINGS, CURRENT }
    public enum Status { ACTIVE, INACTIVE }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="account_number",nullable=false,unique=true,length=24) private String accountNumber;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id",nullable=false) private User customer;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Type type;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal balance=BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.ACTIVE;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
    @Version private long version;
    protected Account() {}
    public Account(String number,User customer,Type type){this.accountNumber=number;this.customer=customer;this.type=type;}
    public Long getId(){return id;} public String getAccountNumber(){return accountNumber;} public User getCustomer(){return customer;} public Type getType(){return type;} public BigDecimal getBalance(){return balance;} public Status getStatus(){return status;} public Instant getCreatedAt(){return createdAt;} public long getVersion(){return version;}
    public void debit(BigDecimal amount){balance=balance.subtract(amount);} public void credit(BigDecimal amount){balance=balance.add(amount);} public void setStatus(Status status){this.status=status;}
}
