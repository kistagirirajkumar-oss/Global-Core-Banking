package com.tap.gcbwmp.service;

import com.tap.gcbwmp.dto.ApiDtos.RegisterRequest;
import com.tap.gcbwmp.entity.Role;
import com.tap.gcbwmp.entity.User;
import com.tap.gcbwmp.exception.BankingException;
import com.tap.gcbwmp.repository.RoleRepository;
import com.tap.gcbwmp.repository.UserRepository;
import com.tap.gcbwmp.security.JwtService;
import org.junit.jupiter.api.Test;import org.junit.jupiter.api.extension.ExtendWith;import org.mockito.*;import org.mockito.junit.jupiter.MockitoExtension;import org.springframework.security.authentication.AuthenticationManager;import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;import java.util.*;
import static org.junit.jupiter.api.Assertions.*;import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) class AuthServiceTest {
 @Mock UserRepository users;@Mock RoleRepository roles;@Mock PasswordEncoder encoder;@Mock AuthenticationManager manager;@Mock JwtService jwt;@InjectMocks AuthService service;
 @Test void registersCustomerWithHashedPassword(){RegisterRequest r=new RegisterRequest("A Customer","a@example.test","+15551234567","StrongPass123!","Somewhere",LocalDate.of(1990,1,1));when(users.existsByEmailIgnoreCase(r.email())).thenReturn(false);when(users.existsByMobileNumber(r.mobileNumber())).thenReturn(false);when(roles.findByName("ROLE_CUSTOMER")).thenReturn(Optional.of(new Role("ROLE_CUSTOMER")));when(encoder.encode(r.password())).thenReturn("bcrypt-hash");when(users.save(any(User.class))).thenAnswer(i->i.getArgument(0));var result=service.register(r);assertEquals(r.email(),result.email());verify(users).save(argThat(u->u.getPassword().equals("bcrypt-hash")));}
 @Test void duplicateEmailIsRejected(){RegisterRequest r=new RegisterRequest("A Customer","a@example.test","+15551234567","StrongPass123!","Somewhere",LocalDate.of(1990,1,1));when(users.existsByEmailIgnoreCase(r.email())).thenReturn(true);assertThrows(BankingException.class,()->service.register(r));verify(users,never()).save(any());}
}
