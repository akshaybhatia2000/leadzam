package com.leadzam.crm.repo;
import com.leadzam.crm.model.PermissionTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface TemplateRepository extends JpaRepository<PermissionTemplate,Long> {
 List<PermissionTemplate> findByOrganizationId(Long organizationId);
 Optional<PermissionTemplate> findByIdAndOrganizationId(Long id,Long organizationId);
}
