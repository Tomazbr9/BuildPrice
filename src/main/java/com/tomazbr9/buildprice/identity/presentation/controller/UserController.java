package com.tomazbr9.buildprice.identity.presentation.controller;

import com.tomazbr9.buildprice.identity.application.command.CreateUserCommand;
import com.tomazbr9.buildprice.identity.application.port.in.CreateUserUseCase;
import com.tomazbr9.buildprice.identity.presentation.request.CreateUserRequest;
import com.tomazbr9.buildprice.shared.exception.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Tag(name = "Autenticação")
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final CreateUserUseCase createUserUsecase;

    @Operation(operationId = "createUser", summary = "Cadastrar um usuário")
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(responseCode = "201", description = "Criado com sucesso", useReturnTypeSchema = true)
    @PostMapping("/register")
    public ResponseEntity<UUID> createUser(@Valid @RequestBody CreateUserRequest request){

        CreateUserCommand command = new CreateUserCommand(
                request.name(),
                request.email(),
                request.password()
        );

        UUID response = createUserUsecase.execute(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);

    }


}
