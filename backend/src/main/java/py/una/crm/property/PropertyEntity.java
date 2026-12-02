package py.una.crm.property;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import py.una.crm.organization.OrganizationEntity;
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
@Table(name = "property")
public class PropertyEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private OrganizationEntity organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "agent_id")
    private UserAccountEntity agent;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(nullable = false, length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false, length = 20)
    private PropertyType propertyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 10)
    private OperationType operationType;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 100)
    private String city;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PropertyStatus status;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected PropertyEntity() {
    }

    public PropertyEntity(
            UUID id,
            OrganizationEntity organization,
            PropertyType propertyType,
            OperationType operationType,
            BigDecimal price,
            String currency,
            String city,
            String title,
            String description,
            PropertyStatus status) {
        this.id = id;
        this.organization = organization;
        this.propertyType = propertyType;
        this.operationType = operationType;
        this.price = price;
        this.currency = currency;
        this.city = city;
        this.title = title;
        this.description = description;
        this.status = status;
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

    public void update(
            PropertyType propertyType,
            OperationType operationType,
            BigDecimal price,
            String currency,
            String city,
            String title,
            String description,
            PropertyStatus status) {
        this.propertyType = propertyType;
        this.operationType = operationType;
        this.price = price;
        this.currency = currency;
        this.city = city;
        this.title = title;
        this.description = description;
        this.status = status;
    }

    public void assignAgent(UserAccountEntity agent) {
        this.agent = agent;
    }

    public UUID getId() {
        return id;
    }

    public OrganizationEntity getOrganization() {
        return organization;
    }

    public UserAccountEntity getAgent() {
        return agent;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public OperationType getOperationType() {
        return operationType;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }

    public String getCity() {
        return city;
    }

    public PropertyStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
