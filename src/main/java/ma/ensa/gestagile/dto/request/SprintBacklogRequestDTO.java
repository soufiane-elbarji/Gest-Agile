package ma.ensa.gestagile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SprintBacklogRequestDTO {

    @NotBlank(message = "Le nom du Sprint est obligatoire")
    @Size(min = 2, max = 150, message = "Le nom du Sprint doit contenir entre 2 et 150 caractères")
    private String name;

    private LocalDate startDate;

    private LocalDate endDate;
}
