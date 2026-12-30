package com.tomazbr9.buildprice.clients.presentation.controller;

import com.tomazbr9.buildprice.clients.application.command.CreateClientCommand;
import com.tomazbr9.buildprice.clients.application.command.UpdateClientCommand;
import com.tomazbr9.buildprice.clients.application.dto.ClientResult;
import com.tomazbr9.buildprice.clients.application.port.in.CreateClientUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.DeleteClientUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.GetClientByIdUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.ListClientsUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.UpdateClientUseCase;
import com.tomazbr9.buildprice.clients.presentation.request.CreateClientRequest;
import com.tomazbr9.buildprice.clients.presentation.request.UpdateClientRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Tag(name = "Clientes")
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
public class ClientController {

    private final CreateClientUseCase createClientUseCase;
    private final ListClientsUseCase listClientsUseCase;
    private final GetClientByIdUseCase getClientByIdUseCase;
    private final UpdateClientUseCase updateClientUseCase;
    private final DeleteClientUseCase deleteClientUseCase;

    @Operation(operationId = "createClient", summary = "Cadastrar cliente")
    @ApiResponse(responseCode = "201", description = "Criado com sucesso", useReturnTypeSchema = true)
    @PostMapping
    public ResponseEntity<ClientResult> create(
            @Valid @RequestBody CreateClientRequest request
    ) {

        CreateClientCommand command =
                new CreateClientCommand(
                        request.name(),
                        request.email(),
                        request.phone()
                );

        ClientResult result =
                createClientUseCase.execute(command);

        return ResponseEntity
                .created(
                        URI.create(
                                "/api/v1/clients/" + result.id()
                        )
                )
                .body(result);
    }

    @Operation(operationId = "listClients", summary = "Listar meus clientes")
    @GetMapping
    public ResponseEntity<List<ClientResult>> list() {

        return ResponseEntity.ok(
                listClientsUseCase.execute()
        );
    }

    @Operation(operationId = "getClientById", summary = "Consultar cliente")
    @GetMapping("/{clientId}")
    public ResponseEntity<ClientResult> getById(
            @PathVariable UUID clientId
    ) {

        return ResponseEntity.ok(
                getClientByIdUseCase.execute(clientId)
        );
    }

    @Operation(operationId = "updateClient", summary = "Atualizar cliente")
    @PutMapping("/{clientId}")
    public ResponseEntity<ClientResult> update(
            @PathVariable UUID clientId,
            @Valid @RequestBody UpdateClientRequest request
    ) {

        UpdateClientCommand command =
                new UpdateClientCommand(
                        request.name(),
                        request.email(),
                        request.phone()
                );

        return ResponseEntity.ok(
                updateClientUseCase.execute(
                        clientId,
                        command
                )
        );
    }

    @Operation(operationId = "deleteClient", summary = "Excluir cliente")
    @ApiResponse(responseCode = "204", description = "Operação concluída sem conteúdo")
    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID clientId
    ) {

        deleteClientUseCase.execute(clientId);

        return ResponseEntity.noContent().build();
    }
}