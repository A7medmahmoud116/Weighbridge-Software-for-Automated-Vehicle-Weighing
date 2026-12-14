package com.example.demo.service.vehicle;

import com.example.demo.dto.VehicleDto;
import com.example.demo.dto.VehicleImageDto;
import com.example.demo.dto.VehicleTypeDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.Project;
import com.example.demo.model.Supplier;
import com.example.demo.model.vehicle.Owner;
import com.example.demo.model.vehicle.Vehicle;
import com.example.demo.model.vehicle.VehicleType;
import com.example.demo.model.images.VehicleImage;
import com.example.demo.repository.*;
import com.example.demo.request.AddVehicleRequest;
import com.example.demo.request.UpdateVehicleRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VehicleService implements IVehicleService {
    private final VehicleRepository vehicleRepository;
    private final SupplierRepository supplierRepository;
    private final VehicleTypeRepository vehicleTypeRepository;
    private final ModelMapper modelMapper;
    private final VehicleImageRepository vehicleImageRepository;
    private final OwnerRepository ownerRepository;
    private final ProjectRepository projectRepository;

    @Override
    public Vehicle addVehicle(AddVehicleRequest vehicleRequest) {
        if (vehicleRequest.getPlateNumber() != null) {
            if (vehicleRepository.existsByPlateNumber(vehicleRequest.getPlateNumber()) && !vehicleRequest.getPlateNumber().isEmpty()) {
                throw new AlreadyExistsException("Vehicle already exists with plate number: " + vehicleRequest.getPlateNumber());
            }
        }

        if (vehicleRequest.getVehicleCode() != null) {
            if (vehicleRepository.existsByVehicleCode(vehicleRequest.getVehicleCode()) && !vehicleRequest.getVehicleCode().isEmpty()) {
                throw new AlreadyExistsException("Vehicle already exists with Vehicle Code: " + vehicleRequest.getVehicleCode());
            }
        }


        // Supplier
        Supplier supplier = null;
        if (vehicleRequest.getSupplierId() != null) {
            supplier = supplierRepository.findById(vehicleRequest.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
            if (!supplier.isActive()) {
                throw new ResourceNotFoundException("Supplier is not active");
            }
        }

        // VehicleType
        VehicleType vehicleType = vehicleTypeRepository.findById(vehicleRequest.getVehicleTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        if (!vehicleType.isActive()) {
            throw new ResourceNotFoundException("Vehicle type is not active");
        }

        // Owner
        Owner owner = null;
        if (vehicleRequest.getOwnerId() != null) {
            owner = ownerRepository.findById(vehicleRequest.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
            if (!owner.isActive()) {
                throw new ResourceNotFoundException("Owner is not active");
            }
        }
        // Project
        Project project = null;
        if (vehicleRequest.getProjectId() != null) {
            project = projectRepository.findById(vehicleRequest.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
            if (!project.isActive()) {
                throw new ResourceNotFoundException("Project is not active");
            }
        }

        Vehicle vehicle = new Vehicle();
        vehicle.setPlateNumber(vehicleRequest.getPlateNumber());
        vehicle.setVehicleCode(vehicleRequest.getVehicleCode());
        vehicle.setSupplier(supplier);
        vehicle.setVehicleType(vehicleType);
        vehicle.setOwner(owner);
        vehicle.setProject(project);

        return vehicleRepository.save(vehicle);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicle getVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        if (!vehicle.isActive()) {
            throw new ResourceNotFoundException("Vehicle is not active");
        }
        return vehicle;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> getVehicleByPlateNumber(String plateNumber) {
        return vehicleRepository.findByPlateNumber(plateNumber);
    }

    @Transactional(readOnly = true)
    @Override
    public List<Vehicle> getVehicleByVehicleCode(String vehicleCode) {
        return vehicleRepository.findByVehicleCode(vehicleCode);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> getAllVehicles() {
        return vehicleRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> getAllActiveVehicles() {
        return vehicleRepository.findAllActiveVehicles();
    }

    @Override
    public Vehicle updateVehicle(Long id, UpdateVehicleRequest vehicleRequest) {
        Vehicle existingVehicle = getVehicleById(id);
        if (!existingVehicle.isActive()) {
            throw new ResourceNotFoundException("Vehicle is not active");
        }
        Supplier supplier = null;
        if (vehicleRequest.getSupplierId() != null) {
            supplier = supplierRepository.findById(vehicleRequest.getSupplierId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supplier not found"));
            if (!supplier.isActive()) {
                throw new ResourceNotFoundException("Supplier is not active");
            }
        }

        // VehicleType
        VehicleType vehicleType = vehicleTypeRepository.findById(vehicleRequest.getVehicleTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle type not found"));
        if (!vehicleType.isActive()) {
            throw new ResourceNotFoundException("Vehicle type is not active");
        }

        // Owner
        Owner owner = null;
        if (vehicleRequest.getOwnerId() != null) {
            owner = ownerRepository.findById(vehicleRequest.getOwnerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
            if (!owner.isActive()) {
                throw new ResourceNotFoundException("Owner is not active");
            }
        }

        if (!existingVehicle.getPlateNumber().equals(vehicleRequest.getPlateNumber())
                && vehicleRepository.existsByPlateNumber(vehicleRequest.getPlateNumber()) &&
                !vehicleRequest.getPlateNumber().isEmpty()) {
            throw new AlreadyExistsException("Vehicle already exists with plate number: " + vehicleRequest.getPlateNumber());
        }

        if (!existingVehicle.getVehicleCode().equals(vehicleRequest.getVehicleCode())
                && vehicleRepository.existsByVehicleCode(vehicleRequest.getVehicleCode()) &&
                !vehicleRequest.getVehicleCode().isEmpty()) {
            throw new AlreadyExistsException("Vehicle already exists with Vehicle Code: " + vehicleRequest.getVehicleCode());
        }
        // Project
        Project project = null;
        if (vehicleRequest.getProjectId() != null) {
            project = projectRepository.findById(vehicleRequest.getProjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Project not found"));
            if (!project.isActive()) {
                throw new ResourceNotFoundException("Project is not active");
            }
        }
        existingVehicle.setPlateNumber(vehicleRequest.getPlateNumber());
        existingVehicle.setVehicleCode(vehicleRequest.getVehicleCode());
        existingVehicle.setSupplier(supplier);
        existingVehicle.setVehicleType(vehicleType);
        existingVehicle.setOwner(owner);
        existingVehicle.setProject(project);

        return vehicleRepository.save(existingVehicle);
    }

    @Override
    public Vehicle deleteVehicle(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        vehicleRepository.delete(vehicle);
        return vehicle;
    }

    @Override
    public List<Vehicle> deleteVehicleByPlateNumber(String plateNumber) {
        List<Vehicle> vehicle = vehicleRepository.findByPlateNumber(plateNumber);
        //.orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        vehicleRepository.deleteAllByPlateNumber(plateNumber);
        return vehicle;
    }

    @Override
    public void inActiveVehicleById(Long id) {
        Vehicle vehicle = getVehicleById(id);
        vehicle.setActive(false);
        vehicleRepository.save(vehicle);
    }

    //    @Override
//    public void inActiveVehicleByPlateNumber(String plateNumber) {
//        Vehicle vehicle = getVehicleByPlateNumber(plateNumber);
//        vehicle.setActive(false);
//        vehicleRepository.save(vehicle);
//    }
    @Override
    public void activeVehicleById(Long id) {
        Vehicle vehicle = vehicleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
        if (vehicle.isActive()) {
            throw new AlreadyExistsException("Vehicle is already active");
        }
        vehicle.setActive(true);
        vehicleRepository.save(vehicle);
    }
//    @Override
//    public void activeVehicleByPlateNumber(String plateNumber) {
//        Vehicle vehicle = vehicleRepository.findByPlateNumber(plateNumber)
//                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found"));
//        if (vehicle.isActive()) {
//            throw new AlreadyExistsException("Vehicle is already active");
//        }
//        vehicle.setActive(true);
//        vehicleRepository.save(vehicle);
//    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicle> getVehiclesBySupplierName(String supplierName) {
        List<Vehicle> vehicles = vehicleRepository.findBySupplier_Name(supplierName);
        if (vehicles.isEmpty()) {
            throw new ResourceNotFoundException("No vehicles found for supplier: " + supplierName);
        }
        return vehicles;
    }

    @Override
    public VehicleDto toVehicleDto(Vehicle vehicle) {
        VehicleDto vehicleDto = modelMapper.map(vehicle, VehicleDto.class);

        if (vehicle.getSupplier() == null) {
            vehicleDto.setSupplierName("Company Vehicle");
        } else {
            vehicleDto.setSupplierName(vehicle.getSupplier().getName());
        }

        if (vehicle.getVehicleType() != null) {
            vehicleDto.setVehicleType(modelMapper.map(vehicle.getVehicleType(), VehicleTypeDto.class));
        }

        List<VehicleImage> images = vehicleImageRepository.findByVehicle_VehicleId(vehicle.getVehicleId());
        List<VehicleImageDto> imageDtos = images.stream()
                .map(image -> modelMapper.map(image, VehicleImageDto.class))
                .toList();
        vehicleDto.setImages(imageDtos);

        return vehicleDto;
    }

    @Override
    public List<VehicleDto> convertAllVehiclesToDto(List<Vehicle> vehicles) {
        return vehicles.stream()
                .map(this::toVehicleDto)
                .toList();
    }

    @Override
    public List<VehicleDto> getVehiclesByProjectId(Long projectId) {
         projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        List<Vehicle> vehicles = vehicleRepository.findByProject_Id(projectId);
        return vehicles.stream()
                .map(this::toVehicleDto)
                .toList();
    }

    @Override
    public VehicleDto assignVehicleToProject(Long vehicleId, Long projectId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found with id: " + projectId));

        if (!vehicle.isActive()) {
            throw new ResourceNotFoundException("Vehicle is not active");
        }
        if (!project.isActive()) {
            throw new ResourceNotFoundException("Project is not active");
        }

        vehicle.setProject(project);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        return toVehicleDto(updatedVehicle);
    }

    @Override
    public VehicleDto unassignVehicleFromProject(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with id: " + vehicleId));

        if (!vehicle.isActive()) {
            throw new ResourceNotFoundException("Vehicle is not active");
        }

        vehicle.setProject(null);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);

        return toVehicleDto(updatedVehicle);
    }

}
