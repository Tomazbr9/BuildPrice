package com.tomazbr9.buildprice.budget.presentation.controller;

import com.tomazbr9.buildprice.budget.application.command.*;
import com.tomazbr9.buildprice.budget.application.dto.BudgetGroupResult;
import com.tomazbr9.buildprice.budget.application.dto.BudgetItemResult;
import com.tomazbr9.buildprice.budget.application.dto.BudgetResult;
import com.tomazbr9.buildprice.budget.application.dto.BudgetStructureResult;
import com.tomazbr9.buildprice.budget.application.port.in.*;
import com.tomazbr9.buildprice.budget.presentation.request.*;
import com.tomazbr9.buildprice.shared.exception.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Tag(name = "Orçamentos")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final ListBudgetsByProjectUseCase listBudgetsByProjectUseCase;
    private final GetBudgetStructureUseCase getBudgetStructureUseCase;
    private final CreateBudgetUseCase createBudgetUseCase;
    private final CreateBudgetGroupUseCase createBudgetGroupUseCase;
    private final AddSinapiBudgetItemUseCase addSinapiBudgetItemUseCase;
    private final AddManualBudgetItemUseCase addManualBudgetItemUseCase;
    private final UpdateBudgetItemQuantityUseCase updateBudgetItemQuantityUseCase;
    private final DeleteBudgetItemUseCase deleteBudgetItemUseCase;
    private final UpdateBudgetBdiUseCase updateBudgetBdiUseCase;
    private final CompleteBudgetUseCase completeBudgetUseCase;
    private final ReopenBudgetUseCase reopenBudgetUseCase;

    @Operation(
            operationId = "listBudgetsByProject",
            summary = "Listar orçamentos de um projeto",
            description = "Inclui rascunhos e orçamentos concluídos. Retorna uma lista vazia se o projeto não tiver orçamentos."
    )
    @ApiResponse(responseCode = "200", description = "Orçamentos do projeto", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "projectId ausente ou inválido", content = @Content)
    @ApiResponse(responseCode = "401", description = "Autenticação necessária", content = @Content)
    @ApiResponse(responseCode = "404", description = "Projeto inexistente ou de outro usuário",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @GetMapping
    public ResponseEntity<List<BudgetResult>> listByProject(@RequestParam UUID projectId) {
        return ResponseEntity.ok(listBudgetsByProjectUseCase.execute(projectId));
    }

    @Operation(operationId = "getBudgetStructure", summary = "Consultar estrutura, itens e totais do orçamento")
    @GetMapping("/{budgetId}")
    public ResponseEntity<BudgetStructureResult> getBudgetStructure(
            @PathVariable UUID budgetId
    ) {

        BudgetStructureResult result =
                getBudgetStructureUseCase.execute(
                        budgetId
                );

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "createBudget", summary = "Criar orçamento com uma versão SINAPI")
    @ApiResponse(responseCode = "201", description = "Criado com sucesso", useReturnTypeSchema = true)
    @PostMapping
    public ResponseEntity<BudgetResult> create(
            @Valid @RequestBody CreateBudgetRequest request
    ) {

        CreateBudgetCommand command =
                new CreateBudgetCommand(
                        request.projectId(),
                        request.sinapiTableVersionId()
                );

        BudgetResult result =
                createBudgetUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    @Operation(operationId = "createGroup", summary = "Criar grupo ou subgrupo")
    @ApiResponse(responseCode = "201", description = "Criado com sucesso", useReturnTypeSchema = true)
    @PostMapping("/{budgetId}/groups")
    public ResponseEntity<BudgetGroupResult> createGroup(
            @PathVariable UUID budgetId,
            @Valid @RequestBody CreateBudgetGroupRequest request
    ) {

        CreateBudgetGroupCommand command =
                new CreateBudgetGroupCommand(
                        budgetId,
                        request.parentGroupId(),
                        request.name(),
                        request.sortOrder()
                );

        BudgetGroupResult result =
                createBudgetGroupUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    @Operation(operationId = "addSinapiItem", summary = "Adicionar composição SINAPI ao grupo")
    @ApiResponse(responseCode = "201", description = "Criado com sucesso", useReturnTypeSchema = true)
    @PostMapping("/groups/{groupId}/items/sinapi")
    public ResponseEntity<BudgetItemResult> addSinapiItem(
            @PathVariable UUID groupId,
            @Valid @RequestBody AddSinapiBudgetItemRequest request
    ) {

        AddSinapiBudgetItemCommand command =
                new AddSinapiBudgetItemCommand(
                        groupId,
                        request.compositionId(),
                        request.quantity()
                );

        BudgetItemResult result =
                addSinapiBudgetItemUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    @Operation(operationId = "addManualItem", summary = "Adicionar item manual ao grupo")
    @ApiResponse(responseCode = "201", description = "Criado com sucesso", useReturnTypeSchema = true)
    @PostMapping("/groups/{groupId}/items/manual")
    public ResponseEntity<BudgetItemResult> addManualItem(
            @PathVariable UUID groupId,
            @Valid @RequestBody AddManualBudgetItemRequest request
    ) {

        AddManualBudgetItemCommand command =
                new AddManualBudgetItemCommand(
                        groupId,
                        request.description(),
                        request.unit(),
                        request.unitPrice(),
                        request.quantity()
                );

        BudgetItemResult result =
                addManualBudgetItemUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(result);
    }

    @Operation(operationId = "updateItemQuantity", summary = "Alterar quantidade do item")
    @PatchMapping("/items/{itemId}/quantity")
    public ResponseEntity<BudgetItemResult> updateItemQuantity(
            @PathVariable UUID itemId,
            @Valid @RequestBody UpdateBudgetItemQuantityRequest request
    ) {
        UpdateBudgetItemQuantityCommand command =
                new UpdateBudgetItemQuantityCommand(
                        itemId,
                        request.quantity()
                );

        BudgetItemResult result =
                updateBudgetItemQuantityUseCase.execute(command);

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "deleteItem", summary = "Remover item")
    @ApiResponse(responseCode = "204", description = "Operação concluída sem conteúdo")
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable UUID itemId
    ) {
        deleteBudgetItemUseCase.execute(itemId);

        return ResponseEntity.noContent().build();
    }

    @Operation(operationId = "updateBdi", summary = "Alterar o percentual de BDI")
    @PatchMapping("/{budgetId}/bdi")
    public ResponseEntity<BudgetResult> updateBdi(
            @PathVariable UUID budgetId,
            @Valid @RequestBody UpdateBudgetBdiRequest request
    ) {
        UpdateBudgetBdiCommand command =
                new UpdateBudgetBdiCommand(
                        budgetId,
                        request.bdiPercentage()
                );

        BudgetResult result =
                updateBudgetBdiUseCase.execute(command);

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "completeBudget", summary = "Concluir orçamento")
    @PatchMapping("/{budgetId}/complete")
    public ResponseEntity<BudgetResult> completeBudget(
            @PathVariable UUID budgetId
    ) {
        BudgetResult result = completeBudgetUseCase.execute(budgetId);

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "reopenBudget", summary = "Reabrir orçamento")
    @PatchMapping("/{budgetId}/reopen")
    public ResponseEntity<BudgetResult> reopenBudget(
            @PathVariable UUID budgetId
    ) {
        BudgetResult result = reopenBudgetUseCase.execute(budgetId);

        return ResponseEntity.ok(result);
    }
}