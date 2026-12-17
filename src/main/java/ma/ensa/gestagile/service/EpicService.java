package ma.ensa.gestagile.service;

import ma.ensa.gestagile.dto.request.EpicRequestDTO;
import ma.ensa.gestagile.dto.response.EpicResponseDTO;
import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.ProductBacklog;

import java.util.List;
import java.util.Optional;

public interface EpicService {

    EpicResponseDTO createEpic(Long productBacklogId, EpicRequestDTO dto);

    EpicResponseDTO updateEpic(Long id, EpicRequestDTO dto);

    boolean deleteEpic(Long id);

    List<EpicResponseDTO> findAllEpics();

    List<EpicResponseDTO> findEpicsByProductBacklog(Long productBacklogId);

    Optional<EpicResponseDTO> findEpicById(Long id);

    Epic getOrCreateDefaultEpic(ProductBacklog productBacklog);
}
