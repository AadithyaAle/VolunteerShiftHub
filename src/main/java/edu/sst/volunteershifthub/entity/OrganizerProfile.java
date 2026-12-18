package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
        name = "organizer_profiles",
        uniqueConstraints = @UniqueConstraint(name = "uk_organizer_contact_email", columnNames = "contact_email")
)
public class OrganizerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_name", nullable = false, length = 150)
    private String organizationName;

    @Column(name = "contact_email", nullable = false, length = 254)
    private String contactEmail;

    @Column(length = 1000)
    private String mission;

    @ElementCollection
    @CollectionTable(name = "organizer_causes", joinColumns = @JoinColumn(name = "organizer_id"))
    @Column(name = "cause", nullable = false, length = 50)
    private Set<String> causes = new HashSet<>();

    // JPA needs a no-argument constructor to create objects it loads from the database
    protected OrganizerProfile() {
    }
    public OrganizerProfile(String organizationName, String contactEmail, String mission, Set<String> causes) {
        this.organizationName = organizationName;
        this.contactEmail = contactEmail;
        this.mission = mission;
        this.causes = causes;
    }

    public Long getId() { return id; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getMission() { return mission; }
    public void setMission(String mission) { this.mission = mission; }

    public Set<String> getCauses() { return causes; }
    public void setCauses(Set<String> causes) { this.causes = causes; }
}
