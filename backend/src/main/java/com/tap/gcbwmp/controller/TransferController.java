package com.tap.gcbwmp.controller;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.service.TransferService;import jakarta.validation.Valid;import org.springframework.http.*;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1") public class TransferController {
 private final TransferService service;public TransferController(TransferService s){service=s;}
 @PostMapping("/transfers") public ResponseEntity<TransferView> transfer(Authentication a,@RequestHeader(value="Idempotency-Key",required=false) String key,@Valid @RequestBody TransferRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.transfer(a.getName(),key,r));}
 @GetMapping("/transfers/{reference}") public TransferView reference(Authentication a,@PathVariable String reference){return service.byReference(reference,a.getName(),banker(a));}
 private boolean banker(Authentication a){return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_BANKER"));}
}
