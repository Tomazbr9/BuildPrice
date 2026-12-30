package com.tomazbr9.buildprice.catalog.presentation.controller;

import com.tomazbr9.buildprice.catalog.application.dto.PageResult;
import com.tomazbr9.buildprice.catalog.application.dto.item.ItemResult;
import com.tomazbr9.buildprice.catalog.application.port.in.get.GetItemByCodeUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.SearchItemsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Insumos SINAPI")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/catalog")
public class ItemController {

    private final SearchItemsUseCase searchItemsUseCase;
    private final GetItemByCodeUseCase getItemByCodeUseCase;

    public ItemController(
            SearchItemsUseCase searchItemsUseCase,
            GetItemByCodeUseCase getItemByCodeUseCase
    ) {
        this.searchItemsUseCase =
                searchItemsUseCase;

        this.getItemByCodeUseCase =
                getItemByCodeUseCase;
    }

    @Operation(operationId = "searchItems", summary = "Pesquisar insumos na versão selecionada")
    @GetMapping("/items")
    public ResponseEntity<PageResult<ItemResult>> search(
            @RequestParam UUID versionId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        PageResult<ItemResult> result =
                searchItemsUseCase.execute(
                        versionId,
                        query,
                        page,
                        size
                );

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "getItemByCode", summary = "Consultar insumo pelo código")
    @GetMapping(
            "/versions/{versionId}/items/{code}"
    )
    public ResponseEntity<ItemResult> getByCode(
            @PathVariable UUID versionId,
            @PathVariable String code
    ) {

        ItemResult result =
                getItemByCodeUseCase.execute(
                        versionId,
                        code
                );

        return ResponseEntity.ok(result);
    }
}