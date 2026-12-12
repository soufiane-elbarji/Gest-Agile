package ma.ensa.gestagile.dto.response;

import lombok.*;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStoryResponseDTO {

    private Long id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private Long epicId;
    private String epicTitle;
    private Long productBacklogId;
    private Long sprintBacklogId;
}
