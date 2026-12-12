package ma.ensa.gestagile.dto.response;

import lombok.*;
import ma.ensa.gestagile.enums.Role;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResponseDTO {

    private Long id;
    private String email;
    private String username;
    private Role role;
}
