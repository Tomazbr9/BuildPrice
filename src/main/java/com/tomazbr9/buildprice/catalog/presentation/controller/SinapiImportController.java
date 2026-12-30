package com.tomazbr9.buildprice.catalog.presentation.controller;

import com.tomazbr9.buildprice.catalog.application.command.ImportSinapiCommand;
import com.tomazbr9.buildprice.catalog.application.port.in.create.ImportSinapiUseCase;
import com.tomazbr9.buildprice.catalog.domain.enums.TaxReliefRegime;
import com.tomazbr9.buildprice.catalog.presentation.response.SinapiImportResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

@Tag(name = "Administração SINAPI")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/admin/sinapi")
@RequiredArgsConstructor
public class SinapiImportController {

    private final ImportSinapiUseCase importSinapiUseCase;

    @Operation(operationId = "importSinapi", summary = "Importar tabela SINAPI (requer perfil ADMIN)")
    @PostMapping(
            value = "/import",
            consumes = "multipart/form-data"
    )
    public ResponseEntity<SinapiImportResponse> importSinapi(
            @RequestParam UUID stateId,

            @RequestParam
            @Parameter(description = "Mês de referência", schema = @Schema(type = "string", example = "2026-10"))
            @DateTimeFormat(pattern = "yyyy-MM")
            YearMonth referenceMonth,

            @RequestParam
            TaxReliefRegime taxReliefRegime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate publicationDate,

            @RequestPart("file")
            MultipartFile file
    ) throws IOException {

        ImportSinapiCommand command =
                new ImportSinapiCommand(
                        stateId,
                        referenceMonth,
                        taxReliefRegime,
                        publicationDate,
                        file.getInputStream()
                );

        UUID versionId =
                importSinapiUseCase.execute(command);

        SinapiImportResponse response =
                new SinapiImportResponse(
                        versionId,
                        "Importação SINAPI concluída com sucesso"
                );

        return ResponseEntity.ok(response);
    }
}