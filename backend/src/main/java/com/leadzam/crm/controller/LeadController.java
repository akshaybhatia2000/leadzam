
package com.leadzam.crm.controller;

import com.leadzam.crm.model.*;
import com.leadzam.crm.repo.*;
import com.leadzam.crm.service.CurrentUser;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

 private final CurrentUser current;
 private final LeadRepository leads;
 private final UserRepository users;

 public LeadController(
         CurrentUser c,
         LeadRepository l,
         UserRepository u
 ) {
  current = c;
  leads = l;
  users = u;
 }

 public record LeadDto(
         String name,
         String company,
         String email,
         String phone,
         String status,
         Long assignedToId
 ) {}

 @GetMapping
 public List<Map<String, Object>> list(
         @RequestParam(defaultValue = "") String search
 ) {
  current.require("view");

  AppUser u = current.get();

  return leads.search(
          u.organization.id,
          u.id,
          current.allVisibility(),
          search.trim()
  ).stream().map(this::dto).toList();
 }

 @GetMapping("/assignees")
 public List<Map<String, Object>> assignees() {
  return users.findByOrganizationId(
                  current.get().organization.id
          ).stream()
          .map(u -> Map.<String, Object>of(
                  "id", u.id,
                  "name", u.fullName
          ))
          .toList();
 }

 @PostMapping
 public Map<String, Object> create(@RequestBody LeadDto d) {
  current.require("create");
  return dto(leads.save(build(new Lead(), d)));
 }

 @PutMapping("/{id}")
 public Map<String, Object> update(
         @PathVariable Long id,
         @RequestBody LeadDto d
 ) {
  current.require("edit");
  return dto(leads.save(build(findVisible(id), d)));
 }

 @DeleteMapping("/{id}")
 public void delete(@PathVariable Long id) {
  current.require("delete");
  leads.delete(findVisible(id));
 }

 @GetMapping("/export")
 public ResponseEntity<byte[]> export(
         @RequestParam(defaultValue = "") String search
 ) {
  current.require("export");

  AppUser u = current.get();

  List<Lead> data = leads.search(
          u.organization.id,
          u.id,
          current.allVisibility(),
          search.trim()
  );

  StringBuilder csv = new StringBuilder(
          "Name,Company,Email,Phone,Status,Assigned To\n"
  );

  for (Lead l : data) {
   csv.append(csv(l.name)).append(',')
           .append(csv(l.company)).append(',')
           .append(csv(l.email)).append(',')
           .append(csv(l.phone)).append(',')
           .append(csv(l.status)).append(',')
           .append(csv(l.assignedTo.fullName))
           .append("\n");
  }

  return ResponseEntity.ok()
          .header(
                  HttpHeaders.CONTENT_DISPOSITION,
                  "attachment; filename=leads.csv"
          )
          .contentType(new MediaType("text", "csv"))
          .body(csv.toString().getBytes(StandardCharsets.UTF_8));
 }

 private Lead findVisible(Long id) {
  AppUser u = current.get();

  Lead l = leads.findByIdAndOrganizationId(
          id,
          u.organization.id
  ).orElseThrow(() ->
          new ResponseStatusException(HttpStatus.NOT_FOUND)
  );

  if (!current.allVisibility()
          && !l.assignedTo.id.equals(u.id)) {
   throw new ResponseStatusException(HttpStatus.NOT_FOUND);
  }

  return l;
 }

 private Lead build(Lead l, LeadDto d) {

  if (d.name() == null || d.name().isBlank()
          || d.email() == null || d.email().isBlank()) {
   throw new ResponseStatusException(
           HttpStatus.BAD_REQUEST,
           "Name and email required"
   );
  }

  AppUser u = current.get();

  AppUser assignee = users.findById(
          d.assignedToId() == null ? u.id : d.assignedToId()
  ).filter(x ->
          x.organization.id.equals(u.organization.id)
  ).orElseThrow(() ->
          new ResponseStatusException(
                  HttpStatus.BAD_REQUEST,
                  "Invalid assignee"
          )
  );

  if (!current.allVisibility() && !assignee.id.equals(u.id)) {
   throw new ResponseStatusException(
           HttpStatus.FORBIDDEN,
           "Cannot assign to another user"
   );
  }

  l.name = d.name().trim();
  l.company = d.company();
  l.email = d.email().trim();
  l.phone = d.phone();
  l.status = d.status() == null ? "NEW" : d.status();
  l.organization = u.organization;
  l.assignedTo = assignee;

  return l;
 }

 private Map<String, Object> dto(Lead l) {
  return Map.of(
          "id", l.id,
          "name", l.name,
          "company", l.company == null ? "" : l.company,
          "email", l.email,
          "phone", l.phone == null ? "" : l.phone,
          "status", l.status,
          "assignedToId", l.assignedTo.id,
          "assignedTo", l.assignedTo.fullName
  );
 }

 private String csv(String s) {
  if (s == null) {
   return "";
  }

  String x = s.replace("\"", "\"\"");
  return "\"" + x + "\"";
 }
}
