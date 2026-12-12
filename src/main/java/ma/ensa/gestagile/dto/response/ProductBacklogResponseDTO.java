package ma.ensa.gestagile.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductBacklogResponseDTO {

    private Long id;
    private String name;
    private Long projectId;
}
