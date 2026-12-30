package com.tomazbr9.buildprice.budget.application.port.in;

import com.tomazbr9.buildprice.budget.application.dto.BudgetResult;

import java.util.List;
import java.util.UUID;

public interface ListBudgetsByProjectUseCase {

    List<BudgetResult> execute(UUID projectId);
}
