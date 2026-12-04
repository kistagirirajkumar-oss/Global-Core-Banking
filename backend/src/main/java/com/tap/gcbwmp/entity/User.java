package com.tap.gcbwmp.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity @Table(name="users", indexes=@Index(name="ix_users_email", columnList="email"))
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="full_name", nullable=false, length=120) private String fullName;
    @Column(nullable=false, unique=true, length=190) private String email;
    @Column(name="mobile_number", nullable=false, unique=true, length=24) private String mobileNumber;
    @Column(nullable=false) private String password;
    @Column(nullable=false, length=255) private String address;
    @Column(name="date_of_birth", nullable=false) private LocalDate dateOfBirth;
    @Column(nullable=false) private boolean active=true;
    @Column(name="token_version",nullable=false) private long tokenVersion=0;
    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(name="user_roles", joinColumns=@JoinColumn(name="user_id"), inverseJoinColumns=@JoinColumn(name="role_id"))
    private Set<Role> roles=new HashSet<>();
    protected User() {}
    public User(String fullName,String email,String mobileNumber,String password,String address,LocalDate dateOfBirth){this.fullName=fullName;this.email=email.toLowerCase();this.mobileNumber=mobileNumber;this.password=password;this.address=address;this.dateOfBirth=dateOfBirth;}
    public Long getId(){return id;} public String getFullName(){return fullName;} public String getEmail(){return email;} public String getMobileNumber(){return mobileNumber;} public String getPassword(){return password;} public String getAddress(){return address;} public LocalDate getDateOfBirth(){return dateOfBirth;} public boolean isActive(){return active;} public long getTokenVersion(){return tokenVersion;} public Set<Role> getRoles(){return roles;}
    public void updateProfile(String fullName,String mobileNumber,String address){this.fullName=fullName;this.mobileNumber=mobileNumber;this.address=address;}
    public void setActive(boolean active){this.active=active;} public void invalidateTokens(){this.tokenVersion++;}
}
