package com.wiremit.transfers;

import com.wiremit.transfers.controller.HealthController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HealthController.class)
class HealthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DataSource dataSource;

    @MockitoBean
    private Connection connection;

    // 1. Database is available

    @Test
    void shouldReturnOkWhenDatabaseIsAvailable() throws Exception {

        when(dataSource.getConnection()).thenReturn(connection);

        when(connection.isValid(2)).thenReturn(true);

        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        verify(dataSource).getConnection();
        verify(connection).close();
    }

    // 2. Database connection is invalid

    @Test
    void shouldReturnServiceUnavailableWhenDatabaseConnectionIsInvalid()
            throws Exception {

        when(dataSource.getConnection()).thenReturn(connection);

        when(connection.isValid(2)).thenReturn(false);

        mockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message")
                        .value("Database unavailable"));

        verify(connection).close();
    }

    // 3. Database connection throws an exception

    @Test
    void shouldReturnServiceUnavailableWhenDatabaseConnectionFails()
            throws Exception {

        when(dataSource.getConnection())
                .thenThrow(new SQLException("Connection failed"));

        mockMvc.perform(get("/health"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message")
                        .value("Database unavailable"));
    }
}
