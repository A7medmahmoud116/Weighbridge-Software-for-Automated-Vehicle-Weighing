package com.example.demo.service.drivers.company_driver;

import com.example.demo.dto.CompanyDriverDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.drivers.CompanyDriver;
import com.example.demo.repository.CompanyDriverRepository;
import com.example.demo.request.CompanyDriverRequest;
import com.example.demo.request.CompanyDriverUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CompanyDriverService implements ICompanyDriverService {

    private final CompanyDriverRepository companyDriverRepository;
    private final ModelMapper modelMapper;

    @Override
    public CompanyDriverDto addCompanyDriver(CompanyDriverRequest request) {
        if ( request.getLicenseNumber() != null) {
            if (companyDriverRepository.existsByLicenseNumber(request.getLicenseNumber()) && !request.getLicenseNumber().isEmpty()) {
                throw new AlreadyExistsException("Driver already exists with license: " + request.getLicenseNumber());
            }
        }
        CompanyDriver driver = new CompanyDriver();
        driver.setName(request.getName());
        driver.setPhoneNumber(request.getPhoneNumber());
        driver.setLicenseNumber(request.getLicenseNumber());
        driver.setCompanyId(request.getCompanyId());
        driver.setActive(true);

        return toCompanyDriverDto(companyDriverRepository.save(driver));
    }

    @Transactional(readOnly = true)
    @Override
    public CompanyDriverDto getCompanyDriverById(Long id) {
        CompanyDriver driver = companyDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company Driver not found"));
        if (!driver.isActive()) {
            throw new ResourceNotFoundException("Company Driver is not active");
        }
        return toCompanyDriverDto(driver);
    }

    @Transactional(readOnly = true)
    @Override
    public CompanyDriverDto getCompanyDriverByName(String name) {
        CompanyDriver driver = companyDriverRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Company Driver not found"));
        if (!driver.isActive()) {
            throw new ResourceNotFoundException("Company Driver is not active");
        }
        return toCompanyDriverDto(driver);
    }

    @Transactional(readOnly = true)
    @Override
    public List<CompanyDriverDto> getAllCompanyDrivers() {
        return convertAllCompanyDriversToDto(companyDriverRepository.findAll());
    }

    @Transactional(readOnly = true)
    @Override
    public List<CompanyDriverDto> getAllActiveCompanyDrivers() {
        return convertAllCompanyDriversToDto(
                companyDriverRepository.findAll()
                        .stream()
                        .filter(CompanyDriver::isActive)
                        .toList()
        );
    }

    @Override
    public CompanyDriverDto updateCompanyDriver(Long id, CompanyDriverUpdateRequest request) {
        CompanyDriver existingDriver = companyDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company Driver not found"));

        if (!existingDriver.isActive()) {
            throw new ResourceNotFoundException("Company Driver is not active");
        }

        if (!existingDriver.getLicenseNumber().equals(request.getLicenseNumber()) &&
                companyDriverRepository.existsByLicenseNumber(request.getLicenseNumber())
                && !request.getLicenseNumber().isEmpty()
        ) {
            throw new AlreadyExistsException("Driver already exists with license: " + request.getLicenseNumber());
        }

        existingDriver.setName(request.getName());
        existingDriver.setPhoneNumber(request.getPhoneNumber());
        existingDriver.setLicenseNumber(request.getLicenseNumber());
        existingDriver.setCompanyId(request.getCompanyId());

        return toCompanyDriverDto(companyDriverRepository.save(existingDriver));
    }

    @Override
    public void deleteCompanyDriver(Long id) {
        CompanyDriver driver = companyDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company Driver not found"));
        companyDriverRepository.delete(driver);
    }

    @Override
    public void inActiveCompanyDriverById(Long id) {
        CompanyDriver driver = companyDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company Driver not found"));
        driver.setActive(false);
        companyDriverRepository.save(driver);
    }

    @Override
    public void activeCompanyDriverById(Long id) {
        CompanyDriver driver = companyDriverRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company Driver not found"));
        if (driver.isActive()) {
            throw new AlreadyExistsException("Company Driver is already active");
        }
        driver.setActive(true);
        companyDriverRepository.save(driver);
    }

    @Override
    public CompanyDriverDto toCompanyDriverDto(CompanyDriver driver) {
        return modelMapper.map(driver, CompanyDriverDto.class);
    }

    @Override
    public List<CompanyDriverDto> convertAllCompanyDriversToDto(List<CompanyDriver> drivers) {
        return drivers.stream()
                .map(this::toCompanyDriverDto)
                .toList();
    }
}
