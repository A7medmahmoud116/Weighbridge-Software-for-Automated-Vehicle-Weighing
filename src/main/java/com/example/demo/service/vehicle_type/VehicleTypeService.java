package com.example.demo.service.vehicle_type;

import com.example.demo.dto.VehicleTypeDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.vehicle.VehicleType;
import com.example.demo.repository.VehicleTypeRepository;
import com.example.demo.request.AddVehicleTypeRequest;
import com.example.demo.request.UpdateVehicleTypeRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleTypeService implements IVehicleTypeService {
    private final VehicleTypeRepository vehicleTypeRepository;
    private final ModelMapper modelMapper;

    @Override
    public VehicleTypeDto addVehicleType(AddVehicleTypeRequest request) {
        if (vehicleTypeRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Vehicle type already exists with name: " + request.getName());
        }

        VehicleType type = new VehicleType();
        type.setName(request.getName());
        type.setInitialWeight(request.getInitialWeight());
        type.setActive(true);

        return toVehicleTypeDto(vehicleTypeRepository.save(type));
    }


    @Override
    @Transactional(readOnly = true)
    public VehicleTypeDto getVehicleTypeById(Long id) {
        VehicleType type = vehicleTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        if (!type.isActive()) {
            throw new ResourceNotFoundException("Vehicle type is not active");
        }
        return toVehicleTypeDto(type);
    }

    @Override
    @Transactional(readOnly = true)
    public VehicleTypeDto getVehicleTypeByName(String name) {
        VehicleType type = vehicleTypeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        if (!type.isActive()) {
            throw new ResourceNotFoundException("Vehicle type is not active");
        }
        return toVehicleTypeDto(type);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleTypeDto> getAllVehicleTypes() {
        return convertAllVehicleTypesToDto(vehicleTypeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehicleTypeDto> getAllActiveVehicleTypes() {
        return convertAllVehicleTypesToDto(
                vehicleTypeRepository.findAll()
                        .stream()
                        .filter(VehicleType::isActive)
                        .toList()
        );
    }

    @Override
    public VehicleTypeDto updateVehicleType(Long id, UpdateVehicleTypeRequest request) {
        VehicleType existingType = vehicleTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        if (!existingType.isActive()) {
            throw new ResourceNotFoundException("Vehicle type is not active");
        }

        if (!existingType.getName().equals(request.getName()) &&
                vehicleTypeRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Vehicle type already exists with name: " + request.getName());
        }

        existingType.setName(request.getName());
        existingType.setInitialWeight(request.getInitialWeight());

        return toVehicleTypeDto(vehicleTypeRepository.save(existingType));
    }

    @Override
    public void deleteVehicleType(Long id) {
        VehicleType type = vehicleTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        vehicleTypeRepository.delete(type);
    }

    @Override
    public void inActiveVehicleTypeById(Long id) {
        VehicleType type = vehicleTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        type.setActive(false);
        vehicleTypeRepository.save(type);
    }

    @Override
    public void activeVehicleTypeById(Long id) {
        VehicleType type = vehicleTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        if (type.isActive()) {
            throw new AlreadyExistsException("Vehicle type is already active");
        }
        type.setActive(true);
        vehicleTypeRepository.save(type);
    }

    @Override
    public VehicleTypeDto toVehicleTypeDto(VehicleType vehicleType) {
        return modelMapper.map(vehicleType, VehicleTypeDto.class);
    }

    @Override
    public List<VehicleTypeDto> convertAllVehicleTypesToDto(List<VehicleType> vehicleTypes) {
        return vehicleTypes.stream()
                .map(this::toVehicleTypeDto)
                .toList();
    }
}
