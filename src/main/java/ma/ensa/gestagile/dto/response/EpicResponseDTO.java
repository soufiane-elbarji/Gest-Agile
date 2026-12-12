package ma.ensa.gestagile.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EpicResponseDTO {

    private Long id;
    private String title;
    private String description;
    private boolean defaultEpic;
    private Long productBacklogId;
}
