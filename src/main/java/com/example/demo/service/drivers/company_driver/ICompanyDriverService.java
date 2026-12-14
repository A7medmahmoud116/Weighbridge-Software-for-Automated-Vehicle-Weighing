package com.example.demo.service.drivers.company_driver;

import com.example.demo.dto.CompanyDriverDto;
import com.example.demo.model.drivers.CompanyDriver;
import com.example.demo.request.CompanyDriverRequest;
import com.example.demo.request.CompanyDriverUpdateRequest;

import java.util.List;

public interface ICompanyDriverService {
    CompanyDriverDto addCompanyDriver(CompanyDriverRequest request);

    CompanyDriverDto getCompanyDriverById(Long id);

    CompanyDriverDto getCompanyDriverByName(String name);

    List<CompanyDriverDto> getAllCompanyDrivers();

    List<CompanyDriverDto> getAllActiveCompanyDrivers();

    CompanyDriverDto updateCompanyDriver(Long id, CompanyDriverUpdateRequest request);

    void deleteCompanyDriver(Long id);

    void inActiveCompanyDriverById(Long id);

    void activeCompanyDriverById(Long id);

    CompanyDriverDto toCompanyDriverDto(CompanyDriver driver);

    List<CompanyDriverDto> convertAllCompanyDriversToDto(List<CompanyDriver> drivers);
}
