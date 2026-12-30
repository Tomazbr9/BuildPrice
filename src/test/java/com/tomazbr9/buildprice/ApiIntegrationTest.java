package com.tomazbr9.buildprice;

import com.tomazbr9.buildprice.budget.application.port.in.AddManualBudgetItemUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.AddSinapiBudgetItemUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.CompleteBudgetUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.CreateBudgetGroupUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.CreateBudgetUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.DeleteBudgetItemUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.GetBudgetStructureUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.ListBudgetsByProjectUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.ReopenBudgetUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.UpdateBudgetBdiUseCase;
import com.tomazbr9.buildprice.budget.application.port.in.UpdateBudgetItemQuantityUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.create.ImportSinapiUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.GetCompositionByCodeUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.GetCompositionDetailUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.GetItemByCodeUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.ListSinapiTableVersionsUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.SearchCompositionsUseCase;
import com.tomazbr9.buildprice.catalog.application.port.in.get.SearchItemsUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.CreateClientUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.DeleteClientUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.GetClientByIdUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.ListClientsUseCase;
import com.tomazbr9.buildprice.clients.application.port.in.UpdateClientUseCase;
import com.tomazbr9.buildprice.identity.application.port.in.AuthenticateUserUseCase;
import com.tomazbr9.buildprice.identity.application.port.in.CreateUserUseCase;
import com.tomazbr9.buildprice.identity.application.port.in.LogoutUseCase;
import com.tomazbr9.buildprice.identity.application.port.in.RefreshTokenUseCase;
import com.tomazbr9.buildprice.projects.application.port.in.CreateProjectUseCase;
import com.tomazbr9.buildprice.projects.application.port.in.DeleteProjectUseCase;
import com.tomazbr9.buildprice.projects.application.port.in.GetProjectByIdUseCase;
import com.tomazbr9.buildprice.projects.application.port.in.ListProjectsUseCase;
import com.tomazbr9.buildprice.projects.application.port.in.UpdateProjectUseCase;
import com.tomazbr9.buildprice.reports.application.port.in.ExportBudgetPdfUseCase;
import com.tomazbr9.buildprice.reports.application.port.in.GetBudgetAbcCurveUseCase;
import com.tomazbr9.buildprice.identity.infrastructure.security.JwtService;
import com.tomazbr9.buildprice.identity.infrastructure.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.core.properties.SwaggerUiOAuthProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springdoc.webmvc.ui.SwaggerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(properties = {
        "app.cors.allowed-origins=http://localhost:5173,https://app.example.com",
        "springdoc.default-produces-media-type=application/json",
        "springdoc.override-with-generic-response=false"
})
@Import({SecurityConfiguration.class, OpenApiConfiguration.class})
@ImportAutoConfiguration({
        SpringDocConfiguration.class, SpringDocConfigProperties.class,
        SpringDocWebMvcConfiguration.class, SwaggerConfig.class,
        SwaggerUiConfigProperties.class, SwaggerUiOAuthProperties.class
})
@MockitoBean(types = {
        JwtService.class,
        UserDetailsService.class,
        AddManualBudgetItemUseCase.class,
        AddSinapiBudgetItemUseCase.class,
        AuthenticateUserUseCase.class,
        CompleteBudgetUseCase.class,
        CreateBudgetGroupUseCase.class,
        CreateBudgetUseCase.class,
        CreateClientUseCase.class,
        CreateProjectUseCase.class,
        CreateUserUseCase.class,
        DeleteBudgetItemUseCase.class,
        DeleteClientUseCase.class,
        DeleteProjectUseCase.class,
        ExportBudgetPdfUseCase.class,
        GetBudgetAbcCurveUseCase.class,
        GetBudgetStructureUseCase.class,
        GetClientByIdUseCase.class,
        GetCompositionByCodeUseCase.class,
        GetCompositionDetailUseCase.class,
        GetItemByCodeUseCase.class,
        GetProjectByIdUseCase.class,
        ImportSinapiUseCase.class,
        ListBudgetsByProjectUseCase.class,
        ListClientsUseCase.class,
        ListProjectsUseCase.class,
        ListSinapiTableVersionsUseCase.class,
        LogoutUseCase.class,
        RefreshTokenUseCase.class,
        ReopenBudgetUseCase.class,
        SearchCompositionsUseCase.class,
        SearchItemsUseCase.class,
        UpdateBudgetBdiUseCase.class,
        UpdateBudgetItemQuantityUseCase.class,
        UpdateClientUseCase.class,
        UpdateProjectUseCase.class
})
class ApiIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void documentsPublicAndProtectedOperations() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.responses['200'].content['application/json']").exists())
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.responses['401']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.security").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/v1/projects'].get.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.paths['/api/v1/budgets'].get.parameters[0].required").value(true))
                .andExpect(jsonPath("$.paths['/api/v1/budgets'].get.responses['200'].content['application/json'].schema.type").value("array"))
                .andExpect(jsonPath("$.paths['/api/v1/projects'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/reports/budgets/{budgetId}/export/pdf'].get.responses['200'].content['application/pdf']").exists());
        mvc.perform(get("/v3/api-docs.yaml")).andExpect(status().isOk());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk());
    }

    @Test
    void acceptsPreflightWithoutTokenAndKeepsProjectsProtected() throws Exception {
        String origin = "https://app.example.com";
        mvc.perform(options("/api/v1/projects")
                        .header("Origin", origin)
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", origin))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("POST")));

        mvc.perform(get("/api/v1/projects").header("Origin", origin))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("Access-Control-Allow-Origin", origin))
                .andExpect(header().string("Access-Control-Expose-Headers", containsString("Content-Disposition")));
    }

    @Test
    void rejectsUnknownOrigins() throws Exception {
        mvc.perform(options("/api/v1/projects")
                        .header("Origin", "https://unknown.example.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
