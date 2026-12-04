package com.tap.gcbwmp.controller;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.service.AccountService;import jakarta.validation.Valid;import org.springframework.security.core.*;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1/accounts") public class AccountController {
 private final AccountService service;public AccountController(AccountService s){service=s;}
 @PostMapping public AccountView create(Authentication a,@Valid @RequestBody AccountRequest r){return service.create(a.getName(),r);}
 @GetMapping public List<AccountView> list(Authentication a){return service.list(a.getName(),banker(a));}
 @GetMapping("/{id}") public AccountView get(Authentication a,@PathVariable Long id){return service.get(id,a.getName(),banker(a));}
 @GetMapping("/{id}/balance") public java.util.Map<String,Object> balance(Authentication a,@PathVariable Long id){var account=service.get(id,a.getName(),banker(a));return java.util.Map.of("accountId",account.id(),"accountNumber",account.accountNumber(),"balance",account.balance());}
 @PutMapping("/{id}/status") public AccountView status(@PathVariable Long id,@Valid @RequestBody StatusUpdate r){return service.status(id,r.status());}
 private boolean banker(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_BANKER"));}
}
