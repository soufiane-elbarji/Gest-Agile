package ma.ensa.gestagile.security;


import org.springframework.transaction.annotation.Transactional;
import ma.ensa.gestagile.dao.ProjectMemberRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import ma.ensa.gestagile.enums.Role;
import org.springframework.security.access.AccessDeniedException;
import java.util.Arrays;

@Service
@Transactional(readOnly = true)
public class ProjectAuthorizationService {
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectAuthorizationService(ProjectMemberRepository projectMemberRepository) {
        this.projectMemberRepository = projectMemberRepository;
    }

    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails currentUser)) {
            throw new AccessDeniedException("Utilisateur non authentifié");
        }
        return currentUser.getId();
    }

    public boolean isMember(Long userId, Long projectId) {
        return projectMemberRepository.existsByProjectIdAndUserId(projectId, userId);
    }

    public boolean hasRole(Long userId, Long projectId, Role role) {
        return projectMemberRepository.existsByProjectIdAndUserIdAndRole(projectId, userId, role);
    }

    public boolean hasAnyRole(Long userId, Long projectId, Role... roles) {
        if (roles == null || roles.length == 0) {
            return false;
        }
        return projectMemberRepository.existsByProjectIdAndUserIdAndRoleIn(
                projectId, userId, Arrays.asList(roles)
        );
    }

    public void checkMember(Long projectId) {
        Long currentUserId = getCurrentUserId();
        if (!isMember(currentUserId, projectId)) {
            throw new AccessDeniedException("Vous n'êtes pas membre de ce projet");
        }
    }

    public void checkRole(Long projectId, Role... allowedRoles) {
        Long currentUserId = getCurrentUserId();
        if (!hasAnyRole(currentUserId, projectId, allowedRoles)) {
            throw new AccessDeniedException(
                    "Accès refusé pour ce projet. Rôle requis : " + Arrays.toString(allowedRoles)
            );
        }
    }
}

