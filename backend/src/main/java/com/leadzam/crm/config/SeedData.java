package com.leadzam.crm.config;
import com.leadzam.crm.model.*;
import com.leadzam.crm.repo.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration
public class SeedData {
 @Bean CommandLineRunner seed(OrganizationRepository orgs,UserRepository users,TemplateRepository templates,LeadRepository leads,PasswordEncoder encoder){
  return args->{
   if(users.count()>0)return;
   Organization acme=orgs.save(new Organization("Acme Sales"));Organization globex=orgs.save(new Organization("Globex CRM"));
   PermissionTemplate junior=template(templates,acme,"Junior Caller",true,false,true,false,false,PermissionTemplate.Visibility.ASSIGNED);
   PermissionTemplate senior=template(templates,acme,"Senior Caller",true,true,true,false,false,PermissionTemplate.Visibility.ASSIGNED);
   PermissionTemplate manager=template(templates,acme,"Manager",true,true,true,true,true,PermissionTemplate.Visibility.ALL);
   AppUser owner=user(users,encoder,acme,"owner@acme.test","Workspace Owner",true,null);
   AppUser j=user(users,encoder,acme,"junior@acme.test","Jamie Junior",false,junior);
   AppUser s=user(users,encoder,acme,"senior@acme.test","Sam Senior",false,senior);
   AppUser m=user(users,encoder,acme,"manager@acme.test","Morgan Manager",false,manager);
   AppUser other=user(users,encoder,globex,"owner@globex.test","Globex Owner",true,null);
   lead(leads,acme,"Ava Patel","Northstar","ava@northstar.test",j);lead(leads,acme,"Noah Kim","Bright Labs","noah@bright.test",s);lead(leads,acme,"Mia Singh","Orbit Co","mia@orbit.test",m);lead(leads,acme,"Ethan Brown","Pine Group","ethan@pine.test",j);lead(leads,globex,"Globex Example","Globex","lead@globex.test",other);
  };
 }
 private PermissionTemplate template(TemplateRepository r,Organization o,String n,boolean v,boolean c,boolean e,boolean d,boolean x,PermissionTemplate.Visibility vis){PermissionTemplate p=new PermissionTemplate();p.organization=o;p.name=n;p.viewLeads=v;p.createLeads=c;p.editLeads=e;p.deleteLeads=d;p.exportLeads=x;p.visibility=vis;return r.save(p);}
 private AppUser user(UserRepository r,PasswordEncoder e,Organization o,String email,String name,boolean owner,PermissionTemplate t){AppUser u=new AppUser();u.organization=o;u.email=email;u.fullName=name;u.passwordHash=e.encode("Password123!");u.owner=owner;u.template=t;return r.save(u);}
 private void lead(LeadRepository r,Organization o,String n,String company,String email,AppUser u){Lead l=new Lead();l.organization=o;l.name=n;l.company=company;l.email=email;l.status="NEW";l.assignedTo=u;r.save(l);}
}
