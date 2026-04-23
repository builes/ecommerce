package com.example.app.controller;

import com.example.app.dto.request.RoleRequest;
import com.example.app.dto.response.RoleResponse;
import com.example.app.exception.BusinessException;
import com.example.app.exception.GlobalExceptionHandler;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RoleControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RoleService roleService;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new RoleController(roleService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void findAll_ShouldReturnListOfRoles() throws Exception {
        List<RoleResponse> roles = List.of(
                new RoleResponse(1L, "ADMIN"),
                new RoleResponse(2L, "USER")
        );
        when(roleService.findAll()).thenReturn(roles);

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("ADMIN"))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("USER"));
    }

    @Test
    void findById_WhenExists_ShouldReturnRole() throws Exception {
        when(roleService.findById(1L)).thenReturn(new RoleResponse(1L, "ADMIN"));

        mockMvc.perform(get("/api/roles/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ADMIN"));
    }

    @Test
    void findById_WhenNotFound_ShouldReturn404() throws Exception {
        when(roleService.findById(99L)).thenThrow(new ResourceNotFoundException("Role", "id", 99L));

        mockMvc.perform(get("/api/roles/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void create_WithValidData_ShouldReturn201() throws Exception {
        when(roleService.create(any(RoleRequest.class))).thenReturn(new RoleResponse(1L, "MODERATOR"));

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"MODERATOR"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("MODERATOR"));
    }

    @Test
    void create_WithEmptyName_ShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void create_WhenDuplicate_ShouldReturn409() throws Exception {
        when(roleService.create(any(RoleRequest.class)))
                .thenThrow(new BusinessException("Role already exists: ADMIN", HttpStatus.CONFLICT.value()));

        mockMvc.perform(post("/api/roles")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"ADMIN"}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Business Rule Violation"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void update_WithValidData_ShouldReturn200() throws Exception {
        when(roleService.update(eq(1L), any(RoleRequest.class))).thenReturn(new RoleResponse(1L, "SUPER_ADMIN"));

        mockMvc.perform(put("/api/roles/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"SUPER_ADMIN"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("SUPER_ADMIN"));
    }

    @Test
    void delete_WhenExists_ShouldReturn204() throws Exception {
        doNothing().when(roleService).delete(1L);

        mockMvc.perform(delete("/api/roles/1"))
                .andExpect(status().isNoContent());
    }
}
