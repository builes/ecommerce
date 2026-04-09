package com.example.app.service;

import com.example.app.dto.request.RoleRequest;
import com.example.app.dto.response.RoleResponse;
import com.example.app.entity.Role;
import com.example.app.exception.BusinessException;
import com.example.app.exception.ResourceNotFoundException;
import com.example.app.repository.RoleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RoleService {

    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public RoleResponse create(RoleRequest request) {
        if (roleRepository.findByName(request.name()).isPresent()) {
            throw new BusinessException("Role already exists: " + request.name(), HttpStatus.CONFLICT.value());
        }
        Role role = new Role(request.name());
        role = roleRepository.save(role);
        return toResponse(role);
    }

    @Transactional(readOnly = true)
    public List<RoleResponse> findAll() {
        return roleRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RoleResponse findById(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        return toResponse(role);
    }

    public RoleResponse update(Long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        if (!role.getName().equals(request.name()) && roleRepository.findByName(request.name()).isPresent()) {
            throw new BusinessException("Role already exists: " + request.name(), HttpStatus.CONFLICT.value());
        }
        role.setName(request.name());
        role = roleRepository.save(role);
        return toResponse(role);
    }

    public void delete(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new ResourceNotFoundException("Role", "id", id);
        }
        roleRepository.deleteById(id);
    }

    private RoleResponse toResponse(Role role) {
        return new RoleResponse(role.getId(), role.getName());
    }
}
