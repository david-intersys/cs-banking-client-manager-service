package com.banking.controller;

import com.banking.model.AccountType;
import com.banking.model.Client;
import com.banking.service.ClientService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("ClientController Tests")
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClientService clientService;

    private Client testClient;

    @BeforeEach
    void setUp() {
        // Clear clients before each test
        clientService.getAllClients().forEach(client ->
            clientService.deleteClient(client.getId())
        );

        testClient = new Client(
            "John Doe",
            "john.doe@example.com",
            AccountType.SAVINGS,
            5000
        );
    }

    @Test
    @DisplayName("GET /api/clients - Should return all clients")
    void testGetAllClients() throws Exception {
        // Arrange
        Client client1 = clientService.createClient(testClient);
        Client client2 = clientService.createClient(
            new Client("Jane Smith", "jane@example.com", AccountType.CHECKING, 10000)
        );

        // Act & Assert
        mockMvc.perform(get("/api/clients"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].name").exists())
            .andExpect(jsonPath("$[0].email").exists());
    }

    @Test
    @DisplayName("GET /api/clients - Should return empty list when no clients exist")
    void testGetAllClientsEmpty() throws Exception {
        mockMvc.perform(get("/api/clients"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("GET /api/clients/{id} - Should return client by ID")
    void testGetClientById() throws Exception {
        // Arrange
        Client createdClient = clientService.createClient(testClient);

        // Act & Assert
        mockMvc.perform(get("/api/clients/{id}", createdClient.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(createdClient.getId().intValue())))
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john.doe@example.com")))
            .andExpect(jsonPath("$.accountType", is("SAVINGS")))
            .andExpect(jsonPath("$.balance", is(5000)));
    }

    @Test
    @DisplayName("GET /api/clients/{id} - Should return 404 when client not found")
    void testGetClientByIdNotFound() throws Exception {
        mockMvc.perform(get("/api/clients/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/clients - Should create a new client")
    void testCreateClient() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testClient)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").isNumber())
            .andExpect(jsonPath("$.name", is("John Doe")))
            .andExpect(jsonPath("$.email", is("john.doe@example.com")))
            .andExpect(jsonPath("$.accountType", is("SAVINGS")))
            .andExpect(jsonPath("$.balance", is(5000)));
    }

    @Test
    @DisplayName("POST /api/clients - Should return 400 when name is blank")
    void testCreateClientMissingName() throws Exception {
        // Arrange
        Client invalidClient = new Client(
            "",
            "test@example.com",
            AccountType.SAVINGS,
            1000
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidClient)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/clients - Should return 400 when email is invalid")
    void testCreateClientInvalidEmail() throws Exception {
        // Arrange
        Client invalidClient = new Client(
            "John Doe",
            "invalid-email",
            AccountType.SAVINGS,
            1000
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidClient)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/clients - Should return 400 when balance is negative")
    void testCreateClientNegativeBalance() throws Exception {
        // Arrange
        Client invalidClient = new Client(
            "John Doe",
            "john@example.com",
            AccountType.SAVINGS,
            -1000
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidClient)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status", is(400)));
    }

    @Test
    @DisplayName("POST /api/clients - Should return 400 when name is too short")
    void testCreateClientNameTooShort() throws Exception {
        // Arrange
        Client invalidClient = new Client(
            "J",
            "john@example.com",
            AccountType.SAVINGS,
            1000
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidClient)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /api/clients/{id} - Should update an existing client")
    void testUpdateClient() throws Exception {
        // Arrange
        Client createdClient = clientService.createClient(testClient);
        Client updateData = new Client(
            "John Updated",
            "john.updated@example.com",
            AccountType.CHECKING,
            7500
        );

        // Act & Assert
        mockMvc.perform(put("/api/clients/{id}", createdClient.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(updateData)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id", is(createdClient.getId().intValue())))
            .andExpect(jsonPath("$.name", is("John Updated")))
            .andExpect(jsonPath("$.email", is("john.updated@example.com")))
            .andExpect(jsonPath("$.accountType", is("CHECKING")))
            .andExpect(jsonPath("$.balance", is(7500)));
    }

    @Test
    @DisplayName("PUT /api/clients/{id} - Should return 404 when client not found")
    void testUpdateClientNotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(put("/api/clients/99999")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(testClient)))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/clients/{id} - Should return 400 when update data is invalid")
    void testUpdateClientInvalidData() throws Exception {
        // Arrange
        Client createdClient = clientService.createClient(testClient);
        Client invalidUpdate = new Client(
            "",
            "invalid-email",
            AccountType.SAVINGS,
            -1000
        );

        // Act & Assert
        mockMvc.perform(put("/api/clients/{id}", createdClient.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(invalidUpdate)))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/clients/{id} - Should delete an existing client")
    void testDeleteClient() throws Exception {
        // Arrange
        Client createdClient = clientService.createClient(testClient);
        Long clientId = createdClient.getId();

        // Act & Assert
        mockMvc.perform(delete("/api/clients/{id}", clientId))
            .andExpect(status().isNoContent());

        // Verify client is deleted
        mockMvc.perform(get("/api/clients/{id}", clientId))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /api/clients/{id} - Should return 404 when client not found")
    void testDeleteClientNotFound() throws Exception {
        mockMvc.perform(delete("/api/clients/99999"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /api/clients - Should accept CHECKING account type")
    void testCreateClientWithCheckingAccount() throws Exception {
        // Arrange
        Client checkingClient = new Client(
            "Jane Smith",
            "jane@example.com",
            AccountType.CHECKING,
            10000
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(checkingClient)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.accountType", is("CHECKING")));
    }

    @Test
    @DisplayName("POST /api/clients - Should handle client with zero balance")
    void testCreateClientWithZeroBalance() throws Exception {
        // Arrange
        Client zeroBalanceClient = new Client(
            "Zero Balance",
            "zero@example.com",
            AccountType.SAVINGS,
            0
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(zeroBalanceClient)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.balance", is(0)));
    }

    @Test
    @DisplayName("POST /api/clients - Should accept large balance values")
    void testCreateClientWithLargeBalance() throws Exception {
        // Arrange
        Client largeBalanceClient = new Client(
            "Rich Client",
            "rich@example.com",
            AccountType.SAVINGS,
            1000000
        );

        // Act & Assert
        mockMvc.perform(post("/api/clients")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(largeBalanceClient)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.balance", is(1000000)));
    }

    @Test
    @DisplayName("GET /api/clients - Should return correct response type")
    void testGetAllClientsResponseType() throws Exception {
        // Arrange
        clientService.createClient(testClient);

        // Act & Assert
        mockMvc.perform(get("/api/clients"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}

