package com.leadzam.crm.model;
import jakarta.persistence.*;
@Entity @Table(name="permission_templates")
public class PermissionTemplate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String name;
 @Column(nullable=false) public boolean viewLeads;
 @Column(nullable=false) public boolean createLeads;
 @Column(nullable=false) public boolean editLeads;
 @Column(nullable=false) public boolean deleteLeads;
 @Column(nullable=false) public boolean exportLeads;
 @Enumerated(EnumType.STRING) @Column(nullable=false) public Visibility visibility=Visibility.ASSIGNED;
 @ManyToOne(optional=false) public Organization organization;
 public PermissionTemplate() {}
 public enum Visibility { ASSIGNED, ALL }
}
