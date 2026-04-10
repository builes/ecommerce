package com.example.app.controller;

import com.example.app.dto.request.OrderRequest;
import com.example.app.dto.response.OrderResponse;
import com.example.app.entity.User;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.repository.UserRepository;
import com.example.app.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "orders", description = "Order management endpoints")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(OrderService orderService, UserRepository userRepository) {
        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    @PostMapping
    @Operation(summary = "Create a new order")
    public ResponseEntity<OrderResponse> create(
            @Valid @RequestBody OrderRequest request,
            Authentication authentication) {
        User currentUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.create(request, currentUser));
    }

    @GetMapping
    @Operation(summary = "List orders (ADMIN sees all, USER sees own)")
    public ResponseEntity<Page<OrderResponse>> findAll(
            Authentication authentication,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (isAdmin) {
            return ResponseEntity.ok(orderService.findAll(pageable));
        }
        User currentUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));
        return ResponseEntity.ok(orderService.findByUserId(currentUser.getId(), pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID (ADMIN sees any, USER sees own)")
    public ResponseEntity<OrderResponse> findById(
            @PathVariable Long id,
            Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        OrderResponse order = orderService.findById(id);
        if (!isAdmin && !order.username().equals(authentication.getName())) {
            throw new AccessDeniedException("You do not have permission to view this order");
        }
        return ResponseEntity.ok(order);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get orders by user ID (ADMIN or own user)")
    public ResponseEntity<Page<OrderResponse>> findByUserId(
            @PathVariable Long userId,
            Authentication authentication,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        User currentUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("User", "username", authentication.getName()));
        if (!isAdmin && !currentUser.getId().equals(userId)) {
            throw new AccessDeniedException("You do not have permission to view these orders");
        }
        return ResponseEntity.ok(orderService.findByUserId(userId, pageable));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete order by ID")
    public ResponseEntity<Void> delete(@PathVariable Long id, Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        OrderResponse order = orderService.findById(id);
        if (!isAdmin && !order.username().equals(authentication.getName())) {
            throw new AccessDeniedException("You do not have permission to delete this order");
        }
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
