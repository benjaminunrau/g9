package py.una.crm.inquiry;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InquiryRepository extends JpaRepository<InquiryEntity, UUID> {

    List<InquiryEntity> findAllByOrderByCreatedAtDesc();

    @Query("""
            select i from InquiryEntity i
            join i.property p
            left join p.agent propertyAgent
            left join i.assignedAgent assignedAgent
            where lower(propertyAgent.email) = lower(:email)
               or lower(assignedAgent.email) = lower(:email)
            order by i.createdAt desc
            """)
    List<InquiryEntity> findVisibleToAgent(@Param("email") String email);
}
