package com.tap.gcbwmp.service;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.entity.*;import com.tap.gcbwmp.exception.BankingException;import com.tap.gcbwmp.repository.*;import com.tap.gcbwmp.security.JwtService;
import org.springframework.security.authentication.*;import org.springframework.security.core.AuthenticationException;import org.springframework.security.crypto.password.PasswordEncoder;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service public class AuthService {
 private final UserRepository users;private final RoleRepository roles;private final PasswordEncoder encoder;private final AuthenticationManager auth;private final JwtService jwt;
 public AuthService(UserRepository u,RoleRepository r,PasswordEncoder p,AuthenticationManager a,JwtService j){users=u;roles=r;encoder=p;auth=a;jwt=j;}
 @Transactional public UserView register(RegisterRequest req){if(users.existsByEmailIgnoreCase(req.email()))throw BankingException.conflict("Email is already registered");if(users.existsByMobileNumber(req.mobileNumber()))throw BankingException.conflict("Mobile number is already registered");Role role=roles.findByName("ROLE_CUSTOMER").orElseThrow(()->BankingException.notFound("Customer role is not configured"));User u=new User(req.fullName().trim(),req.email().trim().toLowerCase(),req.mobileNumber().trim(),encoder.encode(req.password()),req.address().trim(),req.dateOfBirth());u.getRoles().add(role);return UserView.from(users.save(u));}
 public LoginResult login(LoginRequest req){try{auth.authenticate(new UsernamePasswordAuthenticationToken(req.email().toLowerCase(),req.password()));}catch(AuthenticationException e){throw new BankingException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid email or password");}User u=users.findByEmailIgnoreCase(req.email()).orElseThrow(()->BankingException.notFound("User not found"));return new LoginResult(jwt.issue(u.getEmail(),u.getRoles().stream().map(Role::getName).toList(),u.getTokenVersion()),jwt.expirySeconds(),UserView.from(u));}
 public record LoginResult(String token,long expiresIn,UserView user){}
 public UserView me(String email){return UserView.from(users.findByEmailIgnoreCase(email).orElseThrow(()->BankingException.notFound("User not found")));}
 @Transactional public void logout(String email){User user=users.findByEmailIgnoreCase(email).orElseThrow(()->BankingException.notFound("User not found"));user.invalidateTokens();}
}
