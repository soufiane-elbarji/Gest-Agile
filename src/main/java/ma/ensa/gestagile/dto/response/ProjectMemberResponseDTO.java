package ma.ensa.gestagile.dto.response;

import lombok.*;
import ma.ensa.gestagile.enums.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectMemberResponseDTO {

    private Long id;
    private Long projectId;
    private Long userId;
    private String username;
    private String email;
    private Role role;
}
