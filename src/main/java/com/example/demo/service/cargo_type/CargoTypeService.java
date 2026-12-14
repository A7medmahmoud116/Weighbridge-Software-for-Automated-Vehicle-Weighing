package com.example.demo.service.cargo_type;

import com.example.demo.dto.CargoTypeDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.CargoType;
import com.example.demo.repository.CargoTypeRepository;
import com.example.demo.request.CargoTypeRequest;
import com.example.demo.request.CargoTypeUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CargoTypeService implements ICargoTypeService {

    private final CargoTypeRepository cargoTypeRepository;
    private final ModelMapper modelMapper;

    @Override
    public CargoTypeDto addCargoType(CargoTypeRequest request) {
        if (cargoTypeRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("CargoType with name " + request.getName() + " already exists");
        }

        CargoType cargoType = new CargoType();
        cargoType.setName(request.getName());
        cargoType.setActive(true);

        return toCargoTypeDto(cargoTypeRepository.save(cargoType));
    }

    @Override
    @Transactional(readOnly = true)
    public CargoTypeDto getCargoTypeById(Long id) {
        CargoType cargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CargoType not found"));
        if (!cargoType.isActive()) {
            throw new ResourceNotFoundException("CargoType is not active");
        }
        return toCargoTypeDto(cargoType);
    }

    @Override
    public CargoTypeDto getCargoTypeByName(String name) {
        CargoType cargoType = cargoTypeRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("CargoType not found"));
        if (!cargoType.isActive()) {
            throw new ResourceNotFoundException("CargoType is not active");
        }
        return toCargoTypeDto(cargoType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CargoTypeDto> getAllCargoTypes() {
        return convertAllCargoTypesToDto(cargoTypeRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CargoTypeDto> getAllActiveCargoTypes() {
        return convertAllCargoTypesToDto(
                cargoTypeRepository.findAll()
                        .stream()
                        .filter(CargoType::isActive)
                        .toList()
        );
    }

    @Override
    public CargoTypeDto updateCargoType(Long id, CargoTypeUpdateRequest request) {
        CargoType existingCargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CargoType not found"));

        if (!existingCargoType.isActive()) {
            throw new ResourceNotFoundException("CargoType is not active");
        }

        // Check uniqueness
        if (!existingCargoType.getName().equals(request.getName()) &&
                cargoTypeRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("CargoType with name " + request.getName() + " already exists");
        }

        existingCargoType.setName(request.getName());

        return toCargoTypeDto(cargoTypeRepository.save(existingCargoType));
    }

    @Override
    public void deleteCargoType(Long id) {
        CargoType cargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CargoType not found"));
        cargoTypeRepository.delete(cargoType);
    }

    @Override
    public void inActiveCargoTypeById(Long id) {
        CargoType cargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CargoType not found"));
        if (!cargoType.isActive()) {
            throw new ResourceNotFoundException("CargoType is already not active");
        }
        cargoType.setActive(false);
        cargoTypeRepository.save(cargoType);
    }

    @Override
    public void activeCargoTypeById(Long id) {
        CargoType cargoType = cargoTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CargoType not found"));
        if (cargoType.isActive()) {
            throw new AlreadyExistsException("CargoType is already active");
        }
        cargoType.setActive(true);
        cargoTypeRepository.save(cargoType);
    }

    @Override
    public CargoTypeDto toCargoTypeDto(CargoType cargoType) {
        return modelMapper.map(cargoType, CargoTypeDto.class);
    }

    @Override
    public List<CargoTypeDto> convertAllCargoTypesToDto(List<CargoType> cargoTypes) {
        return cargoTypes.stream()
                .map(this::toCargoTypeDto)
                .toList();
    }
}
