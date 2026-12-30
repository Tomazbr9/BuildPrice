package com.tomazbr9.buildprice.budget.application.usecase;

import com.tomazbr9.buildprice.budget.application.command.CreateBudgetCommand;
import com.tomazbr9.buildprice.budget.application.dto.BudgetResult;
import com.tomazbr9.buildprice.budget.application.exception.SinapiTableVersionNotFoundException;
import com.tomazbr9.buildprice.budget.application.mapper.BudgetResultMapper;
import com.tomazbr9.buildprice.budget.application.port.in.CreateBudgetUseCase;
import com.tomazbr9.buildprice.budget.application.port.out.BudgetRepository;
import com.tomazbr9.buildprice.budget.application.port.out.SinapiCatalogGateway;
import com.tomazbr9.buildprice.budget.application.service.ProjectAccessService;
import com.tomazbr9.buildprice.budget.domain.entity.Budget;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateBudgetUseCaseImpl
        implements CreateBudgetUseCase {

    private final BudgetRepository budgetRepository;
    private final ProjectAccessService projectAccessService;
    private final SinapiCatalogGateway sinapiCatalogGateway;

    @Override
    @Transactional
    public BudgetResult execute(
            CreateBudgetCommand command
    ) {

        var project = projectAccessService.getProjectForCurrentUser(command.projectId());

        if (!sinapiCatalogGateway.versionExists(
                command.sinapiTableVersionId()
        )) {
            throw new SinapiTableVersionNotFoundException();
        }

        Budget budget =
                Budget.create(
                        project.id(),
                        command.sinapiTableVersionId(),
                        project.defaultBdiPercentage()
                );

        Budget saved =
                budgetRepository.save(budget);

        return BudgetResultMapper.toResult(saved);
    }
}