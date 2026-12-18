package edu.sst.volunteershifthub.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;


public class VolunteerShift {
    @Entity
    @Table(name = "volunteer_shifts")
    public class VolunteerShift {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false, length = 150)
        private String title;

        @Column(nullable = false, length = 2000)
        private String description;

        @ElementCollection
        @CollectionTable(name = "shift_tags", joinColumns = @JoinColumn(name = "shift_id"))
        @Column(name = "tag", nullable = false, length = 50)
        private Set<String> tags = new HashSet<>();

        @ManyToOne(optional = false, fetch = FetchType.LAZY)
        @JoinColumn(name = "organizer_id", nullable = false)
        private OrganizerProfile owner;

        protected VolunteerShift() {
        }

        public VolunteerShift(String title, String description, Set<String> tags, OrganizerProfile owner) {
            this.title = title;
            this.description = description;
            this.tags = tags;
            this.owner = owner;
        }

        public Long getId() { return id; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Set<String> getTags() { return tags; }
        public void setTags(Set<String> tags) { this.tags = tags; }

        public OrganizerProfile getOwner() { return owner; }
        public void setOwner(OrganizerProfile owner) { this.owner = owner; }
}
