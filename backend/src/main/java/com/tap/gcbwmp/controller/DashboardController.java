package com.tap.gcbwmp.controller;
import com.tap.gcbwmp.dto.ApiDtos.*;import com.tap.gcbwmp.service.DashboardService;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/dashboard") public class DashboardController {
 private final DashboardService service;public DashboardController(DashboardService s){service=s;}
 @GetMapping("/customer") public CustomerDashboard customer(Authentication a){return service.customer(a.getName());}
 @GetMapping("/banker") public BankerDashboard banker(){return service.banker();}
}
