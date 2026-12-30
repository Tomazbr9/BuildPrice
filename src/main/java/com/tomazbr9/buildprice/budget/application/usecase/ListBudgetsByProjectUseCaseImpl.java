package com.tomazbr9.buildprice.budget.application.usecase;

import com.tomazbr9.buildprice.budget.application.dto.BudgetResult;
import com.tomazbr9.buildprice.budget.application.mapper.BudgetResultMapper;
import com.tomazbr9.buildprice.budget.application.port.in.ListBudgetsByProjectUseCase;
import com.tomazbr9.buildprice.budget.application.port.out.BudgetRepository;
import com.tomazbr9.buildprice.budget.application.service.ProjectAccessService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ListBudgetsByProjectUseCaseImpl implements ListBudgetsByProjectUseCase {

    private final BudgetRepository budgetRepository;
    private final ProjectAccessService projectAccessService;

    @Override
    @Transactional(readOnly = true)
    public List<BudgetResult> execute(UUID projectId) {
        var project = projectAccessService.getProjectForCurrentUser(projectId);

        return budgetRepository.findByProjectId(project.id()).stream()
                .map(BudgetResultMapper::toResult)
                .toList();
    }
}
