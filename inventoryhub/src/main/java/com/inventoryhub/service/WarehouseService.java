package com.inventoryhub.service;

import com.inventoryhub.dto.WarehouseDto;
import com.inventoryhub.entity.Warehouse;
import com.inventoryhub.exception.DuplicateResourceException;
import com.inventoryhub.exception.ResourceNotFoundException;
import com.inventoryhub.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;

    public List<WarehouseDto> getAll() {
        return warehouseRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public WarehouseDto getById(Long id) {
        return toDto(findEntity(id));
    }

    @Transactional
    public WarehouseDto create(WarehouseDto dto) {
        if (warehouseRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Warehouse code already exists: " + dto.getCode());
        }
        Warehouse warehouse = Warehouse.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .location(dto.getLocation())
                .build();
        return toDto(warehouseRepository.save(warehouse));
    }

    @Transactional
    public WarehouseDto update(Long id, WarehouseDto dto) {
        Warehouse warehouse = findEntity(id);

        if (!warehouse.getCode().equals(dto.getCode()) && warehouseRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Warehouse code already exists: " + dto.getCode());
        }

        warehouse.setCode(dto.getCode());
        warehouse.setName(dto.getName());
        warehouse.setLocation(dto.getLocation());
        return toDto(warehouseRepository.save(warehouse));
    }

    @Transactional
    public void delete(Long id) {
        Warehouse warehouse = findEntity(id);
        warehouseRepository.delete(warehouse);
    }

    private Warehouse findEntity(Long id) {
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found with id: " + id));
    }

    private WarehouseDto toDto(Warehouse warehouse) {
        WarehouseDto dto = new WarehouseDto();
        dto.setId(warehouse.getId());
        dto.setCode(warehouse.getCode());
        dto.setName(warehouse.getName());
        dto.setLocation(warehouse.getLocation());
        return dto;
    }
}
