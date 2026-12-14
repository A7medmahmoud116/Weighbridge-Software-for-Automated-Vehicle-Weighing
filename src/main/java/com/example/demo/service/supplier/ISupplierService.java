package com.example.demo.service.supplier;

import com.example.demo.dto.SupplierDto;
import com.example.demo.model.Supplier;
import com.example.demo.request.SupplierRequest;
import com.example.demo.request.SupplierUpdateRequest;

import java.util.List;

public interface ISupplierService {
    SupplierDto addSupplier(SupplierRequest request);

    SupplierDto getSupplierById(Long id);

    SupplierDto getSupplierByName(String name);

    List<SupplierDto> getAllSuppliers();

    List<SupplierDto> getAllActiveSuppliers();

    SupplierDto updateSupplier(Long supplierId, SupplierUpdateRequest request);

    void deleteSupplier(Long id);

    void inActiveSupplierById(Long id);

    void activeSupplierById(Long id);

    SupplierDto toSupplierDto(Supplier supplier);

    List<SupplierDto> convertAllSuppliersToDto(List<Supplier> suppliers);
}