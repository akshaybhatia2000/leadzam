package com.leadzam.crm.controller;
import com.leadzam.crm.model.*;
import com.leadzam.crm.repo.*;
import com.leadzam.crm.service.CurrentUser;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
@RestController @RequestMapping("/api/admin")
public class AdminController {
 private final CurrentUser current; private final TemplateRepository templates; private final UserRepository users;
 public AdminController(CurrentUser c,TemplateRepository t,UserRepository u){current=c;templates=t;users=u;}
 public record TemplateDto(String name,boolean viewLeads,boolean createLeads,boolean editLeads,boolean deleteLeads,boolean exportLeads,String visibility){}
 @GetMapping("/users") public List<Map<String,Object>> users(){current.requireOwner();return users.findByOrganizationId(current.get().organization.id).stream().map(AuthController::userDto).toList();}
 @GetMapping("/templates") public List<Map<String,Object>> templates(){current.requireOwner();return templates.findByOrganizationId(current.get().organization.id).stream().map(this::dto).toList();}
 @PostMapping("/templates") public Map<String,Object> create(@RequestBody TemplateDto d){current.requireOwner();PermissionTemplate p=new PermissionTemplate();p.organization=current.get().organization;apply(p,d);return dto(templates.save(p));}
 @PutMapping("/templates/{id}") public Map<String,Object> update(@PathVariable Long id,@RequestBody TemplateDto d){current.requireOwner();PermissionTemplate p=templates.findByIdAndOrganizationId(id,current.get().organization.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));apply(p,d);return dto(templates.save(p));}
 @DeleteMapping("/templates/{id}") public void delete(@PathVariable Long id){current.requireOwner();PermissionTemplate p=templates.findByIdAndOrganizationId(id,current.get().organization.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(users.findByOrganizationId(current.get().organization.id).stream().anyMatch(u->u.template!=null&&u.template.id.equals(id)))throw new ResponseStatusException(HttpStatus.CONFLICT,"Template is assigned to users");templates.delete(p);}
 @PutMapping("/users/{userId}/template") public Map<String,Object> assign(@PathVariable Long userId,@RequestBody Map<String,Long> body){current.requireOwner();AppUser u=users.findById(userId).filter(x->x.organization.id.equals(current.get().organization.id)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));if(u.owner)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Cannot change owner template");PermissionTemplate p=templates.findByIdAndOrganizationId(body.get("templateId"),current.get().organization.id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));u.template=p;return AuthController.userDto(users.save(u));}
 private void apply(PermissionTemplate p,TemplateDto d){if(d.name()==null||d.name().isBlank())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Template name required");p.name=d.name().trim();p.viewLeads=d.viewLeads();p.createLeads=d.createLeads();p.editLeads=d.editLeads();p.deleteLeads=d.deleteLeads();p.exportLeads=d.exportLeads();try{p.visibility=PermissionTemplate.Visibility.valueOf(d.visibility());}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"visibility must be ASSIGNED or ALL");}}
 private Map<String,Object> dto(PermissionTemplate p){return Map.of("id",p.id,"name",p.name,"viewLeads",p.viewLeads,"createLeads",p.createLeads,"editLeads",p.editLeads,"deleteLeads",p.deleteLeads,"exportLeads",p.exportLeads,"visibility",p.visibility.name());}
}
