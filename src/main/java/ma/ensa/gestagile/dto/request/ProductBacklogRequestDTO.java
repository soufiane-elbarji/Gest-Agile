package ma.ensa.gestagile.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductBacklogRequestDTO {

    @NotBlank(message = "Le nom du Product Backlog est obligatoire")
    @Size(min = 2, max = 150, message = "Le nom du Product Backlog doit contenir entre 2 et 150 caractères")
    private String name;
}
