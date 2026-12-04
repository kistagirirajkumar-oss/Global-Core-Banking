package com.tap.gcbwmp.service;

import com.tap.gcbwmp.dto.ApiDtos.TransferRequest;
import com.tap.gcbwmp.dto.ApiDtos.TransferView;
import com.tap.gcbwmp.entity.Account;
import com.tap.gcbwmp.entity.BankTransaction;
import com.tap.gcbwmp.entity.User;
import com.tap.gcbwmp.exception.BankingException;
import com.tap.gcbwmp.repository.AccountRepository;
import com.tap.gcbwmp.repository.TransactionRepository;
import com.tap.gcbwmp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
 @Mock AccountRepository accounts; @Mock TransactionRepository transactions; @Mock UserRepository users;
 @InjectMocks TransferService service;
 User sender,receiver; Account source,destination;
 @BeforeEach void setup(){sender=new User("Sender","sender@test.local","+15550000001","hash","address",LocalDate.of(1990,1,1));receiver=new User("Receiver","receiver@test.local","+15550000002","hash","address",LocalDate.of(1990,1,1));ReflectionTestUtils.setField(sender,"id",1L);ReflectionTestUtils.setField(receiver,"id",2L);source=new Account("GCB00000000000000001",sender,Account.Type.SAVINGS);destination=new Account("GCB00000000000000002",receiver,Account.Type.SAVINGS);ReflectionTestUtils.setField(source,"id",10L);ReflectionTestUtils.setField(destination,"id",20L);ReflectionTestUtils.setField(source,"balance",new BigDecimal("100.00"));ReflectionTestUtils.setField(destination,"balance",new BigDecimal("5.00"));}
 private void mockAccounts(){when(transactions.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());when(users.findByEmailIgnoreCase("sender@test.local")).thenReturn(Optional.of(sender));when(accounts.findById(10L)).thenReturn(Optional.of(source));when(accounts.findByAccountNumber(destination.getAccountNumber())).thenReturn(Optional.of(destination));when(accounts.lockAllByIds(anyCollection())).thenReturn(List.of(source,destination));}
 @Test void successfulTransferDebitsCreditsAndRecordsAtomically(){mockAccounts();when(transactions.save(any(BankTransaction.class))).thenAnswer(i->i.getArgument(0));TransferView out=service.transfer("sender@test.local","key-1",new TransferRequest(10L,destination.getAccountNumber(),new BigDecimal("25.50"),"test"));assertEquals(new BigDecimal("74.50"),source.getBalance());assertEquals(new BigDecimal("30.50"),destination.getBalance());assertEquals(BankTransaction.Status.COMPLETED,out.status());assertTrue(out.referenceNumber().startsWith("GCB-"));verify(transactions).save(any(BankTransaction.class));}
 @Test void insufficientBalanceDoesNotChangeEitherAccount(){mockAccounts();assertThrows(BankingException.class,()->service.transfer("sender@test.local","key-1",new TransferRequest(10L,destination.getAccountNumber(),new BigDecimal("101.00"),"test")));assertEquals(new BigDecimal("100.00"),source.getBalance());assertEquals(new BigDecimal("5.00"),destination.getBalance());verify(transactions,never()).save(any());}
 @Test void sameSourceAndDestinationIsRejected(){when(transactions.findByIdempotencyKey("key-1")).thenReturn(Optional.empty());when(users.findByEmailIgnoreCase("sender@test.local")).thenReturn(Optional.of(sender));when(accounts.findById(10L)).thenReturn(Optional.of(source));when(accounts.findByAccountNumber(source.getAccountNumber())).thenReturn(Optional.of(source));assertThrows(BankingException.class,()->service.transfer("sender@test.local","key-1",new TransferRequest(10L,source.getAccountNumber(),BigDecimal.ONE,"same")));verify(transactions,never()).save(any());}
}
