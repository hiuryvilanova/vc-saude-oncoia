package br.vcsaude.oncoia.core.identity;

import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "user_organization")
public class UserOrganizationEntity {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String status = "ACTIVE";

    public static UserOrganizationEntity bind(UUID userId, UUID organizationId, String role) {
        UserOrganizationEntity entity = new UserOrganizationEntity();
        entity.id = Ids.v7();
        entity.userId = userId;
        entity.organizationId = organizationId;
        entity.role = role;
        return entity;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getRole() {
        return role;
    }
}
