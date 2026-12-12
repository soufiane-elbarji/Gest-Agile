package ma.ensa.gestagile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import ma.ensa.gestagile.enums.Priority;
import ma.ensa.gestagile.enums.Status;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserStoryRequestDTO {

    @NotBlank(message = "Le titre de la User Story est obligatoire")
    @Size(min = 2, max = 200, message = "Le titre doit contenir entre 2 et 200 caractères")
    private String title;

    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    private Priority priority;

    private Status status;

    private Long epicId;

    private Long sprintBacklogId;
}
