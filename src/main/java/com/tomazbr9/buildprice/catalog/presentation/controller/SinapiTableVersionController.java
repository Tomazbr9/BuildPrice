package com.tomazbr9.buildprice.catalog.presentation.controller;

import com.tomazbr9.buildprice.catalog.application.dto.version.SinapiTableVersionResult;
import com.tomazbr9.buildprice.catalog.application.port.in.get.ListSinapiTableVersionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@Tag(name = "Versões SINAPI")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/catalog/versions")
@RequiredArgsConstructor
public class SinapiTableVersionController {

    private final ListSinapiTableVersionsUseCase listSinapiTableVersionsUseCase;

    @Operation(operationId = "listSinapiTableVersions", summary = "Listar versões por UF e mês de referência")
    @GetMapping
    public ResponseEntity<List<SinapiTableVersionResult>> list(
            @RequestParam(required = false) String state,
            @RequestParam(required = false)
            @Parameter(description = "Mês de referência", schema = @Schema(type = "string", example = "2026-10"))
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth referenceMonth
    ) {

        List<SinapiTableVersionResult> result =
                listSinapiTableVersionsUseCase.execute(
                        state,
                        referenceMonth
                );

        return ResponseEntity.ok(result);
    }
}
