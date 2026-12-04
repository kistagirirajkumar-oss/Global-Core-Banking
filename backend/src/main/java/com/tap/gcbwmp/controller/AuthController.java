package com.tap.gcbwmp.controller;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.service.AuthService;import jakarta.servlet.http.*;import jakarta.validation.Valid;import org.springframework.beans.factory.annotation.Value;import org.springframework.http.*;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/auth")
public class AuthController {
 private final AuthService auth;private final boolean secure;
 public AuthController(AuthService a,@Value("${app.cookie.secure:false}") boolean secure){auth=a;this.secure=secure;}
 @PostMapping("/register") ResponseEntity<UserView> register(@Valid @RequestBody RegisterRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(r));}
 @GetMapping("/me") UserView me(Authentication a){return auth.me(a.getName());}
 @PostMapping("/login") ResponseEntity<UserView> login(@Valid @RequestBody LoginRequest r){var result=auth.login(r);ResponseCookie cookie=ResponseCookie.from("GCB_SESSION",result.token()).httpOnly(true).secure(secure).sameSite("Lax").path("/").maxAge(result.expiresIn()).build();return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE,cookie.toString()).body(result.user());}
 @PostMapping("/logout") ResponseEntity<Void> logout(Authentication authentication){auth.logout(authentication.getName());ResponseCookie cookie=ResponseCookie.from("GCB_SESSION","").httpOnly(true).secure(secure).sameSite("Lax").path("/").maxAge(0).build();return ResponseEntity.noContent().header(HttpHeaders.SET_COOKIE,cookie.toString()).build();}
}
