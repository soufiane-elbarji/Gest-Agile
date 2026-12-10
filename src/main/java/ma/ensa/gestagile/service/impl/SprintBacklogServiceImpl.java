package ma.ensa.gestagile.service.impl;

import jakarta.persistence.EntityNotFoundException;
import ma.ensa.gestagile.dao.ProjectRepository;
import ma.ensa.gestagile.dao.SprintBacklogRepository;
import ma.ensa.gestagile.dao.TaskRepository;
import ma.ensa.gestagile.dao.UserStoryRepository;
import ma.ensa.gestagile.entity.Project;
import ma.ensa.gestagile.entity.SprintBacklog;
import ma.ensa.gestagile.entity.Task;
import ma.ensa.gestagile.entity.UserStory;
import ma.ensa.gestagile.enums.SprintStatus;
import ma.ensa.gestagile.enums.Status;
import ma.ensa.gestagile.service.SprintBacklogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SprintBacklogServiceImpl implements SprintBacklogService {

    private final SprintBacklogRepository sprintBacklogRepository;
    private final ProjectRepository projectRepository;
    private final UserStoryRepository userStoryRepository;
    private final TaskRepository taskRepository;

    public SprintBacklogServiceImpl(
            SprintBacklogRepository sprintBacklogRepository,
            ProjectRepository projectRepository,
            UserStoryRepository userStoryRepository,
            TaskRepository taskRepository) {
        this.sprintBacklogRepository = sprintBacklogRepository;
        this.projectRepository = projectRepository;
        this.userStoryRepository = userStoryRepository;
        this.taskRepository = taskRepository;
    }

    @Override
    public SprintBacklog createSprintBacklog(Long projectId, SprintBacklog sprintBacklog) {
        if (sprintBacklog == null || sprintBacklog.getName() == null || sprintBacklog.getName().isBlank()) {
            throw new IllegalArgumentException("SprintBacklog name cannot be empty");
        }

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException("Project not found with id: " + projectId));

        validateDates(sprintBacklog.getStartDate(), sprintBacklog.getEndDate());

        sprintBacklog.setProject(project);
        sprintBacklog.setStatus(SprintStatus.PLANNED);

        return sprintBacklogRepository.save(sprintBacklog);
    }

    @Override
    public SprintBacklog updateSprintBacklog(Long id, SprintBacklog sprintBacklog) {
        SprintBacklog existing = getSprintOrThrow(id);

        if (existing.getStatus() == SprintStatus.CLOSED) {
            throw new IllegalStateException("Cannot modify a closed Sprint");
        }

        if (sprintBacklog.getName() != null && !sprintBacklog.getName().isBlank()) {
            existing.setName(sprintBacklog.getName());
        }

        LocalDate newStart = sprintBacklog.getStartDate() != null ? sprintBacklog.getStartDate() : existing.getStartDate();
        LocalDate newEnd = sprintBacklog.getEndDate() != null ? sprintBacklog.getEndDate() : existing.getEndDate();
        validateDates(newStart, newEnd);

        existing.setStartDate(newStart);
        existing.setEndDate(newEnd);

        return sprintBacklogRepository.save(existing);
    }

    @Override
    public boolean deleteSprintBacklog(Long id) {
        Optional<SprintBacklog> sprintOpt = sprintBacklogRepository.findById(id);
        if (sprintOpt.isEmpty()) {
            return false;
        }

        SprintBacklog sprint = sprintOpt.get();
        if (sprint.getStatus() == SprintStatus.ACTIVE) {
            throw new IllegalStateException("Cannot delete an active Sprint; close it first");
        }

        List<Task> tasks = taskRepository.findBySprintBacklogId(id);
        tasks.forEach(task -> task.setSprintBacklog(null));
        taskRepository.saveAll(tasks);

        List<UserStory> stories = userStoryRepository.findBySprintBacklogId(id);
        stories.forEach(story -> story.setSprintBacklog(null));
        userStoryRepository.saveAll(stories);

        sprintBacklogRepository.delete(sprint);
        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklog> findAllSprintBacklogs() {
        return sprintBacklogRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SprintBacklog> findSprintBacklogById(Long id) {
        return sprintBacklogRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklog> findSprintBacklogsByProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        return sprintBacklogRepository.findByProjectId(projectId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SprintBacklog> findSprintBacklogsByProjectAndStatus(Long projectId, SprintStatus status) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project not found with id: " + projectId);
        }
        if (status == null) {
            throw new IllegalArgumentException("SprintStatus filter cannot be null");
        }
        return sprintBacklogRepository.findByProjectIdAndStatus(projectId, status);
    }

    @Override
    public SprintBacklog startSprint(Long id) {
        SprintBacklog sprint = getSprintOrThrow(id);

        if (sprint.getStatus() != SprintStatus.PLANNED) {
            throw new IllegalStateException("Only a PLANNED Sprint can be started (current: " + sprint.getStatus() + ")");
        }

        if (sprint.getProject() != null
                && sprintBacklogRepository.existsByProjectIdAndStatus(sprint.getProject().getId(), SprintStatus.ACTIVE)) {
            throw new IllegalStateException("Project already has an ACTIVE Sprint");
        }

        if (sprint.getStartDate() == null) {
            sprint.setStartDate(LocalDate.now());
        }
        validateDates(sprint.getStartDate(), sprint.getEndDate());

        sprint.setStatus(SprintStatus.ACTIVE);
        return sprintBacklogRepository.save(sprint);
    }

    @Override
    public SprintBacklog closeSprint(Long id) {
        SprintBacklog sprint = getSprintOrThrow(id);

        if (sprint.getStatus() != SprintStatus.ACTIVE) {
            throw new IllegalStateException("Only an ACTIVE Sprint can be closed (current: " + sprint.getStatus() + ")");
        }

        if (sprint.getEndDate() == null) {
            sprint.setEndDate(LocalDate.now());
        }

        // Return unfinished stories back to the Product Backlog; keep DONE stories in the closed sprint history
        List<UserStory> sprintStories = userStoryRepository.findBySprintBacklogId(id);
        for (UserStory story : sprintStories) {
            if (story.getStatus() != Status.DONE) {
                story.setSprintBacklog(null);
                if (story.getTasks() != null) {
                    story.getTasks().forEach(task -> task.setSprintBacklog(null));
                }
            }
        }
        userStoryRepository.saveAll(sprintStories);

        sprint.setStatus(SprintStatus.CLOSED);
        return sprintBacklogRepository.save(sprint);
    }

    private SprintBacklog getSprintOrThrow(Long id) {
        return sprintBacklogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("SprintBacklog not found with id: " + id));
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Sprint endDate cannot be before startDate");
        }
    }
}
