package com.tap.gcbwmp;

import com.tap.gcbwmp.entity.Role;
import com.tap.gcbwmp.entity.User;
import com.tap.gcbwmp.repository.RoleRepository;
import com.tap.gcbwmp.repository.UserRepository;
import com.tap.gcbwmp.repository.AccountRepository;
import com.tap.gcbwmp.entity.Account;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@SpringBootApplication
public class GcbWmpApplication {
    public static void main(String[] args) { SpringApplication.run(GcbWmpApplication.class, args); }

    @org.springframework.context.annotation.Bean
    CommandLineRunner bootstrap(RoleRepository roles, UserRepository users, AccountRepository accounts, PasswordEncoder encoder,
            @Value("${app.banker.email}") String email, @Value("${app.banker.password}") String password,
            @Value("${app.demo-data.enabled:false}") boolean demoData) {
        return args -> bootstrapData(roles, users, accounts, encoder, email, password, demoData);
    }

    @Transactional
    void bootstrapData(RoleRepository roles, UserRepository users, AccountRepository accounts, PasswordEncoder encoder, String email, String password, boolean demoData) {
        Role customer = roles.findByName("ROLE_CUSTOMER").orElseGet(() -> roles.save(new Role("ROLE_CUSTOMER")));
        Role banker = roles.findByName("ROLE_BANKER").orElseGet(() -> roles.save(new Role("ROLE_BANKER")));
        if (!users.existsByEmailIgnoreCase(email)) {
            User user = new User("GCB Banker", email, "+10000000000", encoder.encode(password), "Local development", java.time.LocalDate.of(1980, 1, 1));
            user.getRoles().add(banker);
            users.save(user);
        }
        if (demoData) {
            demoCustomer("demo.customer@gcb.local", "Demo Customer", "+10000000001", customer, users, encoder, accounts, "GCBDEMO00000000001", "12500.00");
            demoCustomer("demo.receiver@gcb.local", "Demo Receiver", "+10000000002", customer, users, encoder, accounts, "GCBDEMO00000000002", "5000.00");
        }
    }

    private void demoCustomer(String email,String name,String phone,Role role,UserRepository users,PasswordEncoder encoder,AccountRepository accounts,String accountNo,String balance){
        if(users.existsByEmailIgnoreCase(email))return;
        User u=new User(name,email,phone,encoder.encode("Customer123!"),"Local demo address",java.time.LocalDate.of(1995,1,1));u.getRoles().add(role);u=users.save(u);
        Account a=new Account(accountNo,u,Account.Type.SAVINGS);a.credit(new java.math.BigDecimal(balance));accounts.save(a);
    }
}
