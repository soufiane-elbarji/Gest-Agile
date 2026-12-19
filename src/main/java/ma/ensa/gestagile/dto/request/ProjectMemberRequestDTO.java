package ma.ensa.gestagile.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import ma.ensa.gestagile.enums.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProjectMemberRequestDTO {

    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    private Long userId;

    @NotNull(message = "Le rôle dans le projet est obligatoire")
    private Role role;
}
