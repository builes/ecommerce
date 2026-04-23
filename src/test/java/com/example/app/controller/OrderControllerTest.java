package com.example.app.controller;

import com.example.app.dto.request.OrderRequest;
import com.example.app.dto.response.OrderResponse;
import com.example.app.entity.User;
import com.example.app.exception.GlobalExceptionHandler;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.repository.UserRepository;
import com.example.app.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @Mock
    private UserRepository userRepository;

    private final LocalDateTime now = LocalDateTime.now();
    private final LocalDate today = LocalDate.now();

    private OrderResponse createOrderResponse() {
        return new OrderResponse(1L, 1L, "user",
                Set.of(new OrderResponse.OrderItemResponse(1L, 1L, "Product", 2, new BigDecimal("10.00"))),
                new BigDecimal("20.00"), today, now, now);
    }

    @BeforeEach
    void setUp() {
        ObjectMapper mapper = Jackson2ObjectMapperBuilder.json()
                .modulesToInstall(new JavaTimeModule())
                .build();
        mockMvc = MockMvcBuilders
                .standaloneSetup(new OrderController(orderService, userRepository))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(mapper))
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private RequestPostProcessor withAuth(String username, String role) {
        return request -> {
            Authentication auth = new UsernamePasswordAuthenticationToken(
                    username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))
            );
            request.setUserPrincipal(auth);
            SecurityContextHolder.getContext().setAuthentication(auth);
            return request;
        };
    }

    @Test
    void create_WithValidData_ShouldReturn201() throws Exception {
        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("user");

        OrderResponse response = createOrderResponse();
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(currentUser));
        when(orderService.create(any(OrderRequest.class), any(User.class))).thenReturn(response);

        mockMvc.perform(post("/api/orders")
                        .with(withAuth("user", "USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":1,"items":[{"productId":1,"quantity":2}]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.userId").value(1))
                .andExpect(jsonPath("$.total").value(20.00))
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void create_WithEmptyItems_ShouldReturn400() throws Exception {
        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":1,"items":[]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void findAll_AsAdmin_ShouldReturnAllOrders() throws Exception {
        Page<OrderResponse> page = new PageImpl<>(List.of(createOrderResponse()), PageRequest.of(0, 10), 1);
        when(orderService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/orders").with(withAuth("admin", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void findAll_AsUser_ShouldReturnOwnOrders() throws Exception {
        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("user");

        Page<OrderResponse> page = new PageImpl<>(List.of(createOrderResponse()), PageRequest.of(0, 10), 1);
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(currentUser));
        when(orderService.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/orders").with(withAuth("user", "USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(1));
    }

    @Test
    void findById_AsOwner_ShouldReturnOrder() throws Exception {
        when(orderService.findById(1L)).thenReturn(createOrderResponse());

        mockMvc.perform(get("/api/orders/1").with(withAuth("user", "USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.total").value(20.00));
    }

    @Test
    void findById_AsAdmin_ShouldSeeAnyOrder() throws Exception {
        when(orderService.findById(1L)).thenReturn(createOrderResponse());

        mockMvc.perform(get("/api/orders/1").with(withAuth("admin", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void findById_AsUser_ShouldNotSeeOtherOrder() throws Exception {
        when(orderService.findById(1L)).thenReturn(createOrderResponse());

        mockMvc.perform(get("/api/orders/1").with(withAuth("other", "USER")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Access Denied"));
    }

    @Test
    void findById_WhenNotFound_ShouldReturn404() throws Exception {
        when(orderService.findById(99L)).thenThrow(new ResourceNotFoundException("Order", "id", 99L));

        mockMvc.perform(get("/api/orders/99").with(withAuth("user", "USER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"))
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void findByUserId_AsAdmin_ShouldReturnUserOrders() throws Exception {
        Page<OrderResponse> page = new PageImpl<>(List.of(createOrderResponse()), PageRequest.of(0, 10), 1);
        User adminUser = new User();
        adminUser.setId(999L);
        adminUser.setUsername("admin");
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(adminUser));
        when(orderService.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/orders/user/1").with(withAuth("admin", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].userId").value(1));
    }

    @Test
    void findByUserId_AsOwner_ShouldReturnOwnOrders() throws Exception {
        User currentUser = new User();
        currentUser.setId(1L);
        currentUser.setUsername("user");

        Page<OrderResponse> page = new PageImpl<>(List.of(createOrderResponse()), PageRequest.of(0, 10), 1);
        when(userRepository.findByUsername("user")).thenReturn(Optional.of(currentUser));
        when(orderService.findByUserId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/orders/user/1").with(withAuth("user", "USER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].userId").value(1));
    }

    @Test
    void delete_AsOwner_ShouldReturn204() throws Exception {
        OrderResponse response = createOrderResponse();
        when(orderService.findById(1L)).thenReturn(response);
        doNothing().when(orderService).delete(1L);

        mockMvc.perform(delete("/api/orders/1").with(withAuth("user", "USER")))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_AsAdmin_ShouldReturn204() throws Exception {
        OrderResponse response = createOrderResponse();
        when(orderService.findById(1L)).thenReturn(response);
        doNothing().when(orderService).delete(1L);

        mockMvc.perform(delete("/api/orders/1").with(withAuth("admin", "ADMIN")))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_AsOtherUser_ShouldReturn403() throws Exception {
        OrderResponse response = createOrderResponse();
        when(orderService.findById(1L)).thenReturn(response);

        mockMvc.perform(delete("/api/orders/1").with(withAuth("other", "USER")))
                .andExpect(status().isForbidden());
    }

}
