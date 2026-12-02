package com.leadzam.crm.model;
import jakarta.persistence.*;
@Entity @Table(name="app_users")
public class AppUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false, unique=true) public String email;
 @Column(nullable=false) public String fullName;
 @Column(nullable=false) public String passwordHash;
 @Column(nullable=false) public boolean owner;
 @ManyToOne(optional=false) public Organization organization;
 @ManyToOne public PermissionTemplate template;
 public AppUser() {}
}
