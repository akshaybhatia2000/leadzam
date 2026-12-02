package com.leadzam.crm.repo;
import com.leadzam.crm.model.Lead;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.*;
public interface LeadRepository extends JpaRepository<Lead,Long> {
 @Query("select l from Lead l where l.organization.id=:org and (:all=true or l.assignedTo.id=:uid) and (:q='' or lower(l.name) like lower(concat('%',:q,'%')) or lower(coalesce(l.company,'')) like lower(concat('%',:q,'%')) or lower(l.email) like lower(concat('%',:q,'%'))) order by l.id desc")
 List<Lead> search(@Param("org") Long org,@Param("uid") Long uid,@Param("all") boolean all,@Param("q") String q);
 Optional<Lead> findByIdAndOrganizationId(Long id,Long organizationId);
}
