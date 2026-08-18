package br.vcsaude.oncoia.core.identity;

import java.util.UUID;

import br.vcsaude.oncoia.core.shared.Ids;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "user_account")
public class UserAccountEntity {

    @Id
    private UUID id;

    @Column(name = "idp_subject", nullable = false, unique = true)
    private String idpSubject;

    @Column(nullable = false)
    private String username;

    private String email;

    @Column(name = "selected_organization_id")
    private UUID selectedOrganizationId;

    @Column(nullable = false)
    private String status = "ACTIVE";

    @Version
    private Long version;

    public static UserAccountEntity create(String subject, String username, String email) {
        UserAccountEntity entity = new UserAccountEntity();
        entity.id = Ids.v7();
        entity.idpSubject = subject;
        entity.username = username;
        entity.email = email;
        return entity;
    }

    public UUID getId() {
        return id;
    }

    public String getIdpSubject() {
        return idpSubject;
    }

    public String getUsername() {
        return username;
    }

    public UUID getSelectedOrganizationId() {
        return selectedOrganizationId;
    }

    public void setSelectedOrganizationId(UUID selectedOrganizationId) {
        this.selectedOrganizationId = selectedOrganizationId;
    }
}
