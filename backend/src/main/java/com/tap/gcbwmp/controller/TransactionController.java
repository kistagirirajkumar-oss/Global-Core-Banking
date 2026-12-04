package com.tap.gcbwmp.controller;
import com.tap.gcbwmp.dto.ApiDtos.TransferView;import com.tap.gcbwmp.service.TransactionService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1/transactions") public class TransactionController {
 private final TransactionService service;public TransactionController(TransactionService s){service=s;}
 @GetMapping public List<TransferView> list(Authentication a){return service.list(a.getName(),banker(a),false);}
 @GetMapping("/recent") public List<TransferView> recent(Authentication a){return service.list(a.getName(),banker(a),true);}
 @GetMapping("/{id}") public TransferView get(Authentication a,@PathVariable Long id){return service.get(id,a.getName(),banker(a));}
 private boolean banker(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_BANKER"));}
}
