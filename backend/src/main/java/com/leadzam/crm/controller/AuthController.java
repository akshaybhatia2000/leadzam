package com.leadzam.crm.controller;
import com.leadzam.crm.model.AppUser;
import com.leadzam.crm.repo.UserRepository;
import com.leadzam.crm.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
@RestController @RequestMapping("/api/auth")
public class AuthController {
 private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
 public AuthController(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
 public record LoginRequest(String email,String password){}
 @PostMapping("/login") public Map<String,Object> login(@RequestBody LoginRequest r){
  AppUser u=users.findByEmailIgnoreCase(r.email()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password"));
  if(!encoder.matches(r.password(),u.passwordHash)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid email or password");
  return Map.of("token",jwt.generate(u.id),"user",userDto(u));
 }
 @GetMapping("/me") public Map<String,Object> me(@org.springframework.security.core.annotation.AuthenticationPrincipal Object ignored){
  AppUser u=(AppUser)org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal(); return userDto(u);
 }
 public static Map<String,Object> userDto(AppUser u){Map<String,Object> permissions=new HashMap<>();
  if(u.owner){permissions.put("viewLeads",true);permissions.put("createLeads",true);permissions.put("editLeads",true);permissions.put("deleteLeads",true);permissions.put("exportLeads",true);permissions.put("visibility","ALL");}
  else if(u.template!=null){permissions.put("viewLeads",u.template.viewLeads);permissions.put("createLeads",u.template.createLeads);permissions.put("editLeads",u.template.editLeads);permissions.put("deleteLeads",u.template.deleteLeads);permissions.put("exportLeads",u.template.exportLeads);permissions.put("visibility",u.template.visibility.name());}
  return Map.of("id",u.id,"name",u.fullName,"email",u.email,"owner",u.owner,"organizationId",u.organization.id,"organization",u.organization.name,"templateId",u.template==null?0:u.template.id,"templateName",u.template==null?"Owner":u.template.name,"permissions",permissions);}
}
