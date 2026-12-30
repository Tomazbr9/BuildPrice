package com.tomazbr9.buildprice.budget.application.usecase;

import com.tomazbr9.buildprice.budget.application.dto.BudgetResult;
import com.tomazbr9.buildprice.budget.application.exception.BudgetProjectNotFoundException;
import com.tomazbr9.buildprice.budget.application.port.out.BudgetRepository;
import com.tomazbr9.buildprice.budget.application.port.out.ProjectGateway;
import com.tomazbr9.buildprice.budget.application.service.ProjectAccessService;
import com.tomazbr9.buildprice.budget.domain.entity.Budget;
import com.tomazbr9.buildprice.budget.domain.enums.BudgetStatus;
import com.tomazbr9.buildprice.shared.security.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ListBudgetsByProjectUseCaseImplTest {

    private final UUID userId = UUID.randomUUID();
    private final UUID projectId = UUID.randomUUID();

    @Mock
    private BudgetRepository budgets;
    @Mock
    private ProjectGateway projects;
    @Mock
    private CurrentUserProvider currentUser;

    private ListBudgetsByProjectUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        when(currentUser.getCurrentUserId()).thenReturn(userId);
        useCase = new ListBudgetsByProjectUseCaseImpl(
                budgets, new ProjectAccessService(projects, currentUser)
        );
    }

    private void projectOwnedBy(UUID ownerId) {
        var project = new ProjectGateway.ProjectData(projectId, ownerId, BigDecimal.ZERO);
        when(projects.findById(projectId)).thenReturn(Optional.of(project));
    }

    @Test
    void listsDraftAndCompletedBudgets() {
        projectOwnedBy(userId);
        UUID version = UUID.randomUUID();
        Budget draft = Budget.create(projectId, version, BigDecimal.TEN);
        Budget completed = Budget.create(projectId, version, BigDecimal.ZERO);
        completed.complete();
        when(budgets.findByProjectId(projectId)).thenReturn(List.of(draft, completed));

        var results = useCase.execute(projectId);

        assertEquals(List.of(
                new BudgetResult(draft.getId(), projectId, version, BudgetStatus.DRAFT, draft.getBdiPercentage()),
                new BudgetResult(completed.getId(), projectId, version, BudgetStatus.COMPLETED, completed.getBdiPercentage())
        ), results);
    }

    @Test
    void returnsEmptyListForProjectWithoutBudgets() {
        projectOwnedBy(userId);
        when(budgets.findByProjectId(projectId)).thenReturn(List.of());

        assertTrue(useCase.execute(projectId).isEmpty());
    }

    @Test
    void hidesAnotherUsersProjectBeforeQueryingBudgets() {
        projectOwnedBy(UUID.randomUUID());

        assertThrows(BudgetProjectNotFoundException.class, () -> useCase.execute(projectId));
        verifyNoInteractions(budgets);
    }

    @Test
    void rejectsUnknownProjectBeforeQueryingBudgets() {
        when(projects.findById(projectId)).thenReturn(Optional.empty());

        assertThrows(BudgetProjectNotFoundException.class, () -> useCase.execute(projectId));
        verifyNoInteractions(budgets);
    }
}
