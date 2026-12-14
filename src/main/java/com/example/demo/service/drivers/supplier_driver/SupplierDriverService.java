package com.example.demo.service.drivers.supplier_driver;

import com.example.demo.dto.SupplierDriverDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.Supplier;
import com.example.demo.model.drivers.SupplierDriver;
import com.example.demo.repository.SupplierDriverRepository;
import com.example.demo.repository.SupplierRepository;
import com.example.demo.request.SupplierDriverRequest;
import com.example.demo.request.SupplierDriverUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SupplierDriverService implements ISupplierDriverService {

    private final SupplierDriverRepository supplierDriverRepository;
    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    @Override
    public SupplierDriverDto addSupplierDriver(SupplierDriverRequest request) {
        if (request.getLicenseNumber() != null)
        {
            if (supplierDriverRepository.existsByLicenseNumber(request.getLicenseNumber()) && !request.getLicenseNumber().isEmpty()) {
            throw new AlreadyExistsException("Driver already exists with license: " + request.getLicenseNumber());
            }
        }

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));

        SupplierDriver driver = new SupplierDriver();
        driver.setName(request.getName());
        driver.setPhoneNumber(request.getPhoneNumber());
        driver.setLicenseNumber(request.getLicenseNumber());
        driver.setSupplier(supplier);
        driver.setActive(true);

        return toSupplierDriverDto(supplierDriverRepository.save(driver));
    }

    @Transactional(readOnly = true)
    @Override
    public SupplierDriverDto getSupplierDriverById(Long id) {
        SupplierDriver driver = supplierDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier Driver not found"));
        if (!driver.isActive()) {
            throw new ResourceNotFoundException("Supplier Driver is not active");
        }
        return toSupplierDriverDto(driver);
    }
    @Transactional(readOnly = true)
    @Override
    public SupplierDriverDto getSupplierDriverByName(String name) {
        SupplierDriver driver = supplierDriverRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier Driver not found"));
        if (!driver.isActive()) {
            throw new ResourceNotFoundException("Supplier Driver is not active");
        }
        return toSupplierDriverDto(driver);
    }

    @Transactional(readOnly = true)
    @Override
    public List<SupplierDriverDto> getAllSupplierDrivers() {
        return convertAllSupplierDriversToDto(supplierDriverRepository.findAll());
    }

    @Transactional(readOnly = true)
    @Override
    public List<SupplierDriverDto> getAllActiveSupplierDrivers() {
        return convertAllSupplierDriversToDto(
                supplierDriverRepository.findAll()
                        .stream()
                        .filter(SupplierDriver::isActive)
                        .toList()
        );
    }

    @Override
    public SupplierDriverDto updateSupplierDriver(Long id, SupplierDriverUpdateRequest request) {
        SupplierDriver existingDriver = supplierDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier Driver not found"));
        if (!existingDriver.isActive()) {
            throw new ResourceNotFoundException("Supplier Driver is not active");
        }

        if (!existingDriver.getLicenseNumber().equals(request.getLicenseNumber()) &&
                supplierDriverRepository.existsByLicenseNumber(request.getLicenseNumber())
                && !request.getLicenseNumber().isEmpty()
        ) {
            throw new AlreadyExistsException("Driver already exists with license: " + request.getLicenseNumber());
        }

        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
        if(!supplier.isActive()){
            throw new ResourceNotFoundException("Supplier is not active");
        }

        existingDriver.setName(request.getName());
        existingDriver.setPhoneNumber(request.getPhoneNumber());
        existingDriver.setLicenseNumber(request.getLicenseNumber());
        existingDriver.setSupplier(supplier);

        return toSupplierDriverDto(supplierDriverRepository.save(existingDriver));
    }

    @Override
    public void deleteSupplierDriver(Long id) {
        SupplierDriver driver = supplierDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier Driver not found"));
        supplierDriverRepository.delete(driver);
    }

    @Override
    public void inActiveSupplierDriverById(Long id) {
        SupplierDriver driver = supplierDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier Driver not found"));
        driver.setActive(false);
        supplierDriverRepository.save(driver);
    }

    @Override
    public void activeSupplierDriverById(Long id) {
        SupplierDriver driver = supplierDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Supplier Driver not found"));
        if (driver.isActive()) {
            throw new AlreadyExistsException("Supplier Driver is already active");
        }
        driver.setActive(true);
        supplierDriverRepository.save(driver);
    }

    @Override
    public SupplierDriverDto toSupplierDriverDto(SupplierDriver driver) {
        SupplierDriverDto dto = modelMapper.map(driver, SupplierDriverDto.class);
        dto.setSupplierId(driver.getSupplier().getId());
        dto.setSupplierName(driver.getSupplier().getName());
        return dto;
    }

    @Override
    public List<SupplierDriverDto> convertAllSupplierDriversToDto(List<SupplierDriver> drivers) {
        return drivers.stream()
                .map(this::toSupplierDriverDto)
                .toList();
    }
}
