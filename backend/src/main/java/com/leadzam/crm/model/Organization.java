package com.leadzam.crm.model;
import jakarta.persistence.*;
@Entity @Table(name="organizations")
public class Organization {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false, unique=true) public String name;
 public Organization() {}
 public Organization(String name) { this.name=name; }
}
