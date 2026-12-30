package com.tomazbr9.buildprice.catalog.presentation.controller;

import com.tomazbr9.buildprice.catalog.application.dto.PageResult;
import com.tomazbr9.buildprice.catalog.application.dto.composition.CompositionDetailResult;
import com.tomazbr9.buildprice.catalog.application.dto.composition.CompositionResult;
import com.tomazbr9.buildprice.catalog.application.port.in.get.GetCompositionByCodeUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.GetCompositionDetailUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.SearchCompositionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Tag(name = "Composições SINAPI")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CompositionController {

    private final GetCompositionByCodeUseCase getCompositionByCodeUseCase;
    private final SearchCompositionsUseCase searchCompositionsUseCase;
    private final GetCompositionDetailUseCase getCompositionDetailUseCase;

    @Operation(operationId = "getCompositionByCode", summary = "Consultar composição pelo código")
    @GetMapping(
            "/versions/{versionId}/compositions/{code}"
    )
    public ResponseEntity<CompositionResult> getByCode(
            @PathVariable UUID versionId,
            @PathVariable String code
    ) {

        CompositionResult result =
                getCompositionByCodeUseCase.execute(
                        versionId,
                        code
                );

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "searchCompositions", summary = "Pesquisar composições na versão selecionada")
    @GetMapping("/compositions")
    public ResponseEntity<PageResult<CompositionResult>> search(
            @RequestParam UUID versionId,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        PageResult<CompositionResult> result =
                searchCompositionsUseCase.execute(
                        versionId,
                        query,
                        page,
                        size
                );

        return ResponseEntity.ok(result);
    }

    @Operation(operationId = "getCompositionDetails", summary = "Consultar detalhes e insumos da composição")
    @GetMapping(
            "/versions/{versionId}/compositions/{code}/details"
    )
    public ResponseEntity<CompositionDetailResult> getDetails(
            @PathVariable UUID versionId,
            @PathVariable String code
    ) {

        CompositionDetailResult result =
                getCompositionDetailUseCase.execute(
                        versionId,
                        code
                );

        return ResponseEntity.ok(result);
    }
}