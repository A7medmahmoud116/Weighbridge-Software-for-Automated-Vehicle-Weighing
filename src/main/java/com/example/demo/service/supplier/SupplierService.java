package com.example.demo.service.supplier;

import com.example.demo.dto.SupplierDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.Supplier;
import com.example.demo.repository.SupplierRepository;
import com.example.demo.request.SupplierRequest;
import com.example.demo.request.SupplierUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierService implements ISupplierService {

    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    @Override
    public SupplierDto addSupplier(SupplierRequest request) {
        if (supplierRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Supplier already exists with name: " + request.getName());
        }

        Supplier supplier = new Supplier();
        supplier.setName(request.getName());
        supplier.setActive(true);

        return toSupplierDto(supplierRepository.save(supplier));
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierDto getSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (!supplier.isActive()) {
            throw new ResourceNotFoundException("Supplier is not active");
        }
        return toSupplierDto(supplier);
    }

    @Override
    @Transactional(readOnly = true)
    public SupplierDto getSupplierByName(String name) {
        Supplier supplier = supplierRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (!supplier.isActive()) {
            throw new ResourceNotFoundException("Supplier is not active");
        }
        return toSupplierDto(supplier);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierDto> getAllSuppliers() {
        return convertAllSuppliersToDto(supplierRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SupplierDto> getAllActiveSuppliers() {
        return convertAllSuppliersToDto(
                supplierRepository.findAll()
                        .stream()
                        .filter(Supplier::isActive)
                        .toList()
        );
    }

    @Override
    public SupplierDto updateSupplier(Long supplierId, SupplierUpdateRequest request) {
        Supplier existingSupplier = supplierRepository.findById(supplierId)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (!existingSupplier.isActive()) {
            throw new ResourceNotFoundException("Supplier is not active");
        }

        if (!existingSupplier.getName().equals(request.getName()) &&
                supplierRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Supplier already exists with name: " + request.getName());
        }

        existingSupplier.setName(request.getName());

        return toSupplierDto(supplierRepository.save(existingSupplier));
    }

    @Override
    public void deleteSupplier(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        supplierRepository.delete(supplier);
    }

    @Override
    public void inActiveSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        supplier.setActive(false);
        supplierRepository.save(supplier);
    }

    @Override
    public void activeSupplierById(Long id) {
        Supplier supplier = supplierRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if (supplier.isActive()) {
            throw new AlreadyExistsException("Supplier is already active");
        }
        supplier.setActive(true);
        supplierRepository.save(supplier);
    }

    @Override
    public SupplierDto toSupplierDto(Supplier supplier) {
        return modelMapper.map(supplier, SupplierDto.class);
    }

    @Override
    public List<SupplierDto> convertAllSuppliersToDto(List<Supplier> suppliers) {
        return suppliers.stream()
                .map(this::toSupplierDto)
                .toList();
    }
}
