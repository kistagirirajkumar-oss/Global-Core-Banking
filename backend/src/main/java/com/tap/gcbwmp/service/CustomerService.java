package com.tap.gcbwmp.service;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.entity.User;import com.tap.gcbwmp.exception.BankingException;import com.tap.gcbwmp.repository.UserRepository;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.List;
@Service public class CustomerService {
 private final UserRepository users;public CustomerService(UserRepository users){this.users=users;}
 public UserView me(String email){return UserView.from(user(email));}
 @Transactional public UserView update(String email,ProfileUpdate req){User u=user(email);if(users.existsByMobileNumber(req.mobileNumber())&&!u.getMobileNumber().equals(req.mobileNumber()))throw BankingException.conflict("Mobile number is already registered");u.updateProfile(req.fullName().trim(),req.mobileNumber().trim(),req.address().trim());return UserView.from(u);}
 public List<UserView> all(){return users.findCustomers().stream().map(UserView::from).toList();}
 public UserView byId(Long id){return UserView.from(users.findById(id).orElseThrow(()->BankingException.notFound("Customer not found")));}
 private User user(String email){return users.findByEmailIgnoreCase(email).orElseThrow(()->BankingException.notFound("Customer not found"));}
}
