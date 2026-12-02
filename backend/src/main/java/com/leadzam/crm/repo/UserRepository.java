package com.leadzam.crm.repo;
import com.leadzam.crm.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<AppUser,Long> {
 Optional<AppUser> findByEmailIgnoreCase(String email);
 List<AppUser> findByOrganizationId(Long organizationId);
}
