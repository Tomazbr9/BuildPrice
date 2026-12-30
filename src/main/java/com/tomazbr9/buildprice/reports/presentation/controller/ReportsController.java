
package com.tomazbr9.buildprice.reports.presentation.controller;

import com.tomazbr9.buildprice.reports.application.dto.AbcCurveResult;
import com.tomazbr9.buildprice.reports.application.port.in.ExportBudgetPdfUseCase;
import com.tomazbr9.buildprice.reports.application.port.in.GetBudgetAbcCurveUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Relatórios")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportsController {

    private final GetBudgetAbcCurveUseCase getBudgetAbcCurveUseCase;
    private final ExportBudgetPdfUseCase exportBudgetPdfUseCase;

    @Operation(operationId = "getBudgetAbcCurve", summary = "Consultar a Curva ABC do orçamento")
    @GetMapping("/budgets/{budgetId}/abc-curve")
    public ResponseEntity<AbcCurveResult> getBudgetAbcCurve(
            @PathVariable UUID budgetId
    ) {
        AbcCurveResult result =
                getBudgetAbcCurveUseCase.execute(budgetId);

        return ResponseEntity.ok(result);
    }


    @Operation(operationId = "exportBudgetPdf", summary = "Baixar o orçamento em PDF")
    @ApiResponse(responseCode = "200", description = "Arquivo PDF do orçamento",
            content = @Content(mediaType = "application/pdf",
                    schema = @Schema(type = "string", format = "binary")))
    @GetMapping("/budgets/{budgetId}/export/pdf")
    public ResponseEntity<byte[]> exportBudgetPdf(
            @PathVariable UUID budgetId
    ) {

        byte[] pdf = exportBudgetPdfUseCase.execute(budgetId);

        String filename = "orcamento-" + budgetId + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\""
                )
                .contentLength(pdf.length)
                .body(pdf);
    }

}
