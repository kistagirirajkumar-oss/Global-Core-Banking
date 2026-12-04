package com.tap.gcbwmp.controller;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.service.CustomerService;import jakarta.validation.Valid;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1/customers") public class CustomerController {
 private final CustomerService service;public CustomerController(CustomerService s){service=s;}
 @GetMapping("/me") public UserView me(Authentication a){return service.me(a.getName());}
 @PutMapping("/me") public UserView update(Authentication a,@Valid @RequestBody ProfileUpdate r){return service.update(a.getName(),r);}
 @GetMapping public List<UserView> all(){return service.all();}
 @GetMapping("/{id}") public UserView byId(@PathVariable Long id){return service.byId(id);}
}
