package ma.ensa.gestagile.service;

import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.ProductBacklog;

import java.util.List;
import java.util.Optional;

public interface EpicService {
    Epic createEpic(Epic epic);

    Epic updateEpic(Long id, Epic epic);

    boolean deleteEpic(Long id);

    List<Epic> findAllEpics();

    List<Epic> findEpicsByProductBacklog(Long productBacklogId);

    Optional<Epic> findEpicById(Long id);

    Epic getOrCreateDefaultEpic(ProductBacklog productBacklog);
}
