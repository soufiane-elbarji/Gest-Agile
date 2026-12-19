package ma.ensa.gestagile.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@NoArgsConstructor
@Entity
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Column(length = 1000)
    private String description;
    private LocalDate startDate;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    private List<SprintBacklog> sprintBacklogs;

    @OneToOne(mappedBy = "project", cascade = CascadeType.ALL)
    private ProductBacklog productBacklog;

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ProjectMember> members;
}
