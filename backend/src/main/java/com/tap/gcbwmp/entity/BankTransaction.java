package com.tap.gcbwmp.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity @Table(name="transactions", indexes={@Index(name="ix_tx_source_date",columnList="source_account_id,created_at"),@Index(name="ix_tx_destination_date",columnList="destination_account_id,created_at")})
public class BankTransaction {
    public enum Type { TRANSFER }
    public enum Status { PENDING, COMPLETED, FAILED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="reference_number",nullable=false,unique=true,length=40) private String referenceNumber;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="source_account_id",nullable=false) private Account sourceAccount;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="destination_account_id",nullable=false) private Account destinationAccount;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Type type=Type.TRANSFER;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.COMPLETED;
    @Column(length=255) private String description;
    @Column(name="idempotency_key",nullable=false,unique=true,length=80) private String idempotencyKey;
    @Column(name="request_fingerprint",nullable=false,length=64) private String requestFingerprint;
    @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt=Instant.now();
    protected BankTransaction() {}
    public BankTransaction(String ref,Account source,Account destination,BigDecimal amount,String description,String key,String fingerprint){this.referenceNumber=ref;this.sourceAccount=source;this.destinationAccount=destination;this.amount=amount;this.description=description;this.idempotencyKey=key;this.requestFingerprint=fingerprint;}
    public Long getId(){return id;} public String getReferenceNumber(){return referenceNumber;} public Account getSourceAccount(){return sourceAccount;} public Account getDestinationAccount(){return destinationAccount;} public BigDecimal getAmount(){return amount;} public Type getType(){return type;} public Status getStatus(){return status;} public String getDescription(){return description;} public Instant getCreatedAt(){return createdAt;} public String getRequestFingerprint(){return requestFingerprint;}
}
