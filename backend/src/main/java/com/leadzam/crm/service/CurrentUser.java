package com.leadzam.crm.service;
import com.leadzam.crm.model.*;
import com.leadzam.crm.repo.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
@Component
public class CurrentUser {
 private final UserRepository users;
 public CurrentUser(UserRepository users){this.users=users;}
 public AppUser get(){
  Object p=SecurityContextHolder.getContext().getAuthentication().getPrincipal();
  if(!(p instanceof AppUser u)) throw new RuntimeException("Unauthenticated");
  return users.findById(u.id).orElseThrow();
 }
 public PermissionTemplate template(){
  AppUser u=get(); if(u.owner) return null;
  if(u.template==null) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"No permission template assigned");
  return u.template;
 }
 public void requireOwner(){if(!get().owner) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Owner access required");}
 public void require(String permission){
  AppUser u=get(); if(u.owner)return; PermissionTemplate p=template();
  boolean allowed=switch(permission){case "view"->p.viewLeads;case "create"->p.createLeads;case "edit"->p.editLeads;case "delete"->p.deleteLeads;case "export"->p.exportLeads;default->false;};
  if(!allowed) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Permission denied: "+permission);
 }
 public boolean allVisibility(){AppUser u=get();return u.owner || (template()!=null && template().visibility==PermissionTemplate.Visibility.ALL);}
}
