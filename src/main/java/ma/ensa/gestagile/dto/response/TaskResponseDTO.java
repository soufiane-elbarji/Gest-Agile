package ma.ensa.gestagile.dto.response;

import lombok.*;
import ma.ensa.gestagile.enums.Status;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskResponseDTO {

    private Long id;
    private String title;
    private String description;
    private Status status;
    private Long userStoryId;
    private Long sprintBacklogId;
}
