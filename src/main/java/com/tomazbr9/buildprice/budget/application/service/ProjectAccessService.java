package com.tomazbr9.buildprice.budget.application.service;

import com.tomazbr9.buildprice.budget.application.exception.BudgetProjectNotFoundException;
import com.tomazbr9.buildprice.budget.application.port.out.ProjectGateway;
import com.tomazbr9.buildprice.shared.security.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectAccessService {

    private final ProjectGateway projectGateway;
    private final CurrentUserProvider currentUserProvider;

    public ProjectGateway.ProjectData getProjectForCurrentUser(UUID projectId) {
        UUID userId = currentUserProvider.getCurrentUserId();

        return projectGateway.findById(projectId)
                .filter(project -> project.userId().equals(userId))
                .orElseThrow(BudgetProjectNotFoundException::new);
    }
}
