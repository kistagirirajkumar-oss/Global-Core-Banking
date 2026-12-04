package com.tap.gcbwmp.dto;

import com.tap.gcbwmp.entity.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public final class ApiDtos {
 private ApiDtos(){}
 public record RegisterRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=190) String email,@NotBlank @Pattern(regexp="^[+0-9() -]{8,24}$") String mobileNumber,@NotBlank @Pattern(regexp="^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{10,72}$") String password,@NotBlank @Size(max=255) String address,@NotNull @Past LocalDate dateOfBirth){}
 public record LoginRequest(@NotBlank @Email String email,@NotBlank String password){}
 public record ProfileUpdate(@NotBlank @Size(max=120) String fullName,@NotBlank @Pattern(regexp="^[+0-9() -]{8,24}$") String mobileNumber,@NotBlank @Size(max=255) String address){}
 public record UserView(Long id,String fullName,String email,String mobileNumber,String address,LocalDate dateOfBirth,boolean active,List<String> roles){public static UserView from(User u){return new UserView(u.getId(),u.getFullName(),u.getEmail(),u.getMobileNumber(),u.getAddress(),u.getDateOfBirth(),u.isActive(),u.getRoles().stream().map(Role::getName).sorted().toList());}}
 public record AccountRequest(@NotNull Account.Type type){}
 public record StatusUpdate(@NotNull Account.Status status){}
 public record AccountView(Long id,String accountNumber,Account.Type type,BigDecimal balance,Account.Status status,Instant createdAt,Long customerId,String customerName){public static AccountView from(Account a){return new AccountView(a.getId(),a.getAccountNumber(),a.getType(),a.getBalance(),a.getStatus(),a.getCreatedAt(),a.getCustomer().getId(),a.getCustomer().getFullName());}}
 public record TransferRequest(@NotNull Long sourceAccountId,@NotBlank String destinationAccountNumber,@NotNull @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) BigDecimal amount,@Size(max=255) String description){}
 public record TransferView(String referenceNumber,Long sourceAccountId,String sourceAccountNumber,Long destinationAccountId,String destinationAccountNumber,BigDecimal amount,BankTransaction.Status status,String description,Instant createdAt){public static TransferView from(BankTransaction t){return new TransferView(t.getReferenceNumber(),t.getSourceAccount().getId(),t.getSourceAccount().getAccountNumber(),t.getDestinationAccount().getId(),t.getDestinationAccount().getAccountNumber(),t.getAmount(),t.getStatus(),t.getDescription(),t.getCreatedAt());}}
 public record CustomerDashboard(UserView customer,long totalAccounts,BigDecimal totalAvailableBalance,List<AccountView> accounts,List<TransferView> recentTransactions){}
 public record BankerDashboard(long totalCustomers,long totalAccounts,long totalTransactions,BigDecimal totalTransactionVolume,long activeAccounts,long inactiveAccounts){}
 public record ErrorResponse(Instant timestamp,int status,String error,String message,String path){}
}
