package com.example.demo.service.drivers.supplier_driver;

import com.example.demo.dto.SupplierDriverDto;
import com.example.demo.model.drivers.SupplierDriver;
import com.example.demo.request.SupplierDriverRequest;
import com.example.demo.request.SupplierDriverUpdateRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ISupplierDriverService {
    SupplierDriverDto addSupplierDriver(SupplierDriverRequest request);

    SupplierDriverDto getSupplierDriverById(Long id);

    @Transactional(readOnly = true)
    SupplierDriverDto getSupplierDriverByName(String name);

    List<SupplierDriverDto> getAllSupplierDrivers();

    List<SupplierDriverDto> getAllActiveSupplierDrivers();

    SupplierDriverDto updateSupplierDriver(Long id, SupplierDriverUpdateRequest request);

    void deleteSupplierDriver(Long id);

    void inActiveSupplierDriverById(Long id);

    void activeSupplierDriverById(Long id);

    SupplierDriverDto toSupplierDriverDto(SupplierDriver driver);

    List<SupplierDriverDto> convertAllSupplierDriversToDto(List<SupplierDriver> drivers);
}