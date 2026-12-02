package com.leadzam.crm.model;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="leads")
public class Lead {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String name;
 public String company;
 @Column(nullable=false) public String email;
 public String phone;
 public String status="NEW";
 @ManyToOne(optional=false) public Organization organization;
 @ManyToOne(optional=false) public AppUser assignedTo;
 @Column(nullable=false) public Instant createdAt=Instant.now();
 public Lead() {}
}
