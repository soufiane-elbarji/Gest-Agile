package ma.ensa.gestagile.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Data
@Entity
public class SprintBacklog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @OneToMany(mappedBy = "sprintBacklog")
    private List<UserStory> userStories;

    @OneToMany(mappedBy = "sprintBacklog")
    private List<Task> tasks;
}
