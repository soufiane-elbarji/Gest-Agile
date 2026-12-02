package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.EpicRepository;
import ma.ensa.gestagile.dao.ProductBacklogRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.entity.Epic;
import ma.ensa.gestagile.entity.ProductBacklog;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.service.EpicService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EpicServiceImpl implements EpicService {

    private final EpicRepository epicRepository;
    private final ProductBacklogRepository productBacklogRepository;
    private final UserStoryRepository userStoryRepository;

    public EpicServiceImpl(
            EpicRepository epicRepository,
            ProductBacklogRepository productBacklogRepository,
            UserStoryRepository userStoryRepository) {
        this.epicRepository = epicRepository;
        this.productBacklogRepository = productBacklogRepository;
        this.userStoryRepository = userStoryRepository;
    }

    @Override
    public Epic createEpic(Epic epic) {
        ProductBacklog backlog = productBacklogRepository.findById(epic.getProductBacklog().getId())
                .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found"));
        epic.setProductBacklog(backlog);
        epic.setDefaultEpic(false);
        return epicRepository.save(epic);
    }

    @Override
    public Epic updateEpic(Long id, Epic epic) {
        Epic existing = epicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Epic not found with id: " + id));
        if (existing.isDefaultEpic()) {
            throw new IllegalStateException("Cannot modify the default common epic");
        }
        existing.setTitle(epic.getTitle());
        existing.setDescription(epic.getDescription());
        return epicRepository.save(existing);
    }

    @Override
    public boolean deleteEpic(Long id) {
        Optional<Epic> epicOptional = epicRepository.findById(id);
        if (epicOptional.isEmpty()) {
            return false;
        }

        Epic epic = epicOptional.get();
        if (epic.isDefaultEpic()) {
            throw new IllegalStateException("Cannot delete the default common epic");
        }

        Epic defaultEpic = getOrCreateDefaultEpic(epic.getProductBacklog());
        List<UserStory> stories = userStoryRepository.findByEpicId(id);
        stories.forEach(story -> story.setEpic(defaultEpic));
        userStoryRepository.saveAll(stories);

        epicRepository.delete(epic);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Epic> findAllEpics() {
        return epicRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Epic> findEpicsByProductBacklog(Long productBacklogId) {
        return epicRepository.findByProductBacklogId(productBacklogId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Epic> findEpicById(Long id) {
        return epicRepository.findById(id);
    }

    @Override
    public Epic getOrCreateDefaultEpic(ProductBacklog productBacklog) {
        return epicRepository.findByProductBacklogIdAndDefaultEpicTrue(productBacklog.getId())
                .orElseGet(() -> {
                    ProductBacklog managedBacklog = productBacklogRepository.findById(productBacklog.getId())
                            .orElseThrow(() -> new EntityNotFoundException("ProductBacklog not found"));
                    Epic defaultEpic = new Epic();
                    defaultEpic.setTitle("General");
                    defaultEpic.setDescription("Default epic for user stories without a specific epic");
                    defaultEpic.setDefaultEpic(true);
                    defaultEpic.setProductBacklog(managedBacklog);
                    return epicRepository.save(defaultEpic);
                });
    }
}
