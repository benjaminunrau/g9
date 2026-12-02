package py.una.crm.inquiry;

import java.time.OffsetDateTime;
import java.util.UUID;

import py.una.crm.client.ClientEntity;
import py.una.crm.organization.OrganizationEntity;
import py.una.crm.property.PropertyEntity;
import py.una.crm.user.UserAccountEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "inquiry")
public class InquiryEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private OrganizationEntity organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "property_id", nullable = false)
    private PropertyEntity property;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private ClientEntity client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_agent_id")
    private UserAccountEntity assignedAgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private InquiryStatus status;

    @Column(nullable = false, length = 2000)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected InquiryEntity() {
    }

    public InquiryEntity(
            UUID id,
            OrganizationEntity organization,
            PropertyEntity property,
            ClientEntity client,
            InquiryStatus status,
            String notes) {
        this.id = id;
        this.organization = organization;
        this.property = property;
        this.client = client;
        this.status = status;
        this.notes = notes;
    }

    @PrePersist
    void setCreationTimestamps() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void setUpdateTimestamp() {
        updatedAt = OffsetDateTime.now();
    }

    public void updateStatus(InquiryStatus status) {
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public OrganizationEntity getOrganization() {
        return organization;
    }

    public PropertyEntity getProperty() {
        return property;
    }

    public ClientEntity getClient() {
        return client;
    }

    public UserAccountEntity getAssignedAgent() {
        return assignedAgent;
    }

    public InquiryStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
