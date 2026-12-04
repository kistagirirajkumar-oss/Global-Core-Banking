package com.tap.gcbwmp.controller;
import org.springframework.security.web.csrf.CsrfToken;import org.springframework.web.bind.annotation.*;
@RestController public class CsrfController { @GetMapping("/api/v1/csrf") public String csrf(CsrfToken token){return token.getToken();} }
