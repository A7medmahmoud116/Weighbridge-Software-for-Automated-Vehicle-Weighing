package com.example.demo.service.weighing_transaction;

import com.example.demo.dto.*;
import com.example.demo.enums.TransactionType;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.*;
import com.example.demo.model.drivers.Driver;
import com.example.demo.model.vehicle.Vehicle;
import com.example.demo.repository.*;
import com.example.demo.request.AddWeighingTransactionRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class WeighingTransactionService implements IWeighingTransactionService {
    private final WeighingTransactionRepository transactionRepo;
    private final WeighingDetailRepository detailRepo;
    private final VehicleRepository vehicleRepo;
    private final DriverRepository driverRepo;
    private final CustomerRepository customerRepository;
    private final ProjectRepository projectRepository;
    private final CargoTypeRepository cargoTypeRepo;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;


    @Override
    @Transactional
    public TransactionDto createTransaction(AddWeighingTransactionRequest request) {
        WeighingTransaction transaction = new WeighingTransaction();
        transaction.setNotes(request.getNotes());


        // Driver check
        Driver driver = driverRepo.findById(request.getDriverId())
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found!"));
        if (!driver.isActive()) {
            throw new ResourceNotFoundException("Driver is not active");
        }
        transaction.setDriver(driver);
        // project check
        Project project = projectRepository.findById(request.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project not found!"));
        if (!project.isActive()) {
            throw new ResourceNotFoundException("Project is not active");
        }
        transaction.setProject(project);

        // Customer check
        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found!"));
        if (!customer.isActive()) {
            throw new ResourceNotFoundException("Customer is not active");
        }
        transaction.setCustomer(customer);

        // CargoType check
        CargoType cargoType = cargoTypeRepo.findById(request.getCargoTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Cargo type not found!"));
        if (!cargoType.isActive()) {
            throw new ResourceNotFoundException("Cargo type is not active");
        }
        transaction.setCargoType(cargoType);

        if (request.getType().equals("INCOMING")) {
            transaction.setType(TransactionType.INCOMING);
        } else if (request.getType().equals("OUTGOING")) {
            transaction.setType(TransactionType.OUTGOING);
        } else {
            throw new ResourceNotFoundException("Invalid transaction type");
        }
        transaction.setUser(getCurrentUser());

        // Save transaction first
        transaction = transactionRepo.save(transaction);

        // Link vehicles -> details
        for (Long vehicleId : request.getVehicleIds()) {
            Vehicle vehicle = vehicleRepo.findById(vehicleId)
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found!"));
            if (!vehicle.isActive()) {
                throw new ResourceNotFoundException("Vehicle is not active");
            }

            WeighingDetail detail = new WeighingDetail();
            detail.setVehicle(vehicle);
            detail.setTransaction(transaction);

            detailRepo.save(detail);
            transaction.getDetails().add(detail);
        }

        transaction = transactionRepo.save(transaction);
        return convertToDto(transaction);
    }
    private User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        String username;
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else {
            username = principal.toString();
        }

        return userRepository.findByUserName(username)
                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found!"));
    }

    @Override
    @Transactional
    public TransactionDto addFirstWeight(Long detailId, Long weight) {
        WeighingDetail detail = detailRepo.findById(detailId)
                .orElseThrow(() -> new ResourceNotFoundException("Transactional Detail not found"));
        detail.setFirstWeight(weight);
        detail.setFirstWeightTime(LocalDateTime.now());
        detailRepo.save(detail);

        WeighingTransaction transaction = detail.getTransaction();
        long netWeight = transaction.getDetails().stream()
                .filter(d -> d.getFirstWeight() != null && d.getSecondWeight() != null)
                .mapToLong(d -> Math.abs(d.getFirstWeight() - d.getSecondWeight()))
                .sum();
        transaction.setNetWeight(netWeight);
        transactionRepo.save(transaction);
        return convertToDto(detail.getTransaction());
    }

    @Override
    @Transactional
    public TransactionDto addSecondWeight(Long detailId, Long weight) {
        WeighingDetail detail = detailRepo.findById(detailId)
                .orElseThrow(() -> new ResourceNotFoundException("Transactional Detail not found"));
        detail.setSecondWeight(weight);
        detail.setSecondWeightTime(LocalDateTime.now());
        detailRepo.save(detail);

        // Calculate net weight
        WeighingTransaction transaction = detail.getTransaction();
        long netWeight = transaction.getDetails().stream()
                .filter(d -> d.getFirstWeight() != null && d.getSecondWeight() != null)
                .mapToLong(d -> Math.abs(d.getFirstWeight() - d.getSecondWeight()))
                .sum();
        transaction.setNetWeight(netWeight);
        transactionRepo.save(transaction);

        return convertToDto(detail.getTransaction());
    }


    @Override
    @Transactional
    public TransactionDto closeTransaction(Long transactionId) {
        WeighingTransaction transaction = transactionRepo.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        transaction.setActive(false);
        transaction = transactionRepo.save(transaction);
        long netWeight = transaction.getDetails().stream()
                .filter(d -> d.getFirstWeight() != null && d.getSecondWeight() != null)
                .mapToLong(d -> Math.abs(d.getFirstWeight() - d.getSecondWeight()))
                .sum();
        transaction.setNetWeight(netWeight);

        transaction = transactionRepo.save(transaction);
        return convertToDto(transaction);
    }


    @Override
    public TransactionDto getTransactionById(Long transactionId) {
        WeighingTransaction transaction = transactionRepo.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        return convertToDto(transaction);
    }

    @Override
    public WeighingTransaction getTransactionEntityById(Long transactionId) {
        return transactionRepo.findById(transactionId)
                .orElseThrow(()->new ResourceNotFoundException("Transaction not found!"));
    }

    private TransactionDto convertToDto(WeighingTransaction transaction) {
        TransactionDto dto = modelMapper.map(transaction, TransactionDto.class);

        // map driver
        if (transaction.getDriver() != null) {
            dto.setDriverId(transaction.getDriver().getId());
        }

        // map customer
        if (transaction.getCustomer() != null) {
            dto.setCustomerId(transaction.getCustomer().getId());
        }

        // map cargoType
        if (transaction.getCargoType() != null) {
            dto.setCargoTypeId(transaction.getCargoType().getId());
        }

        // map details
        if (transaction.getDetails() != null) {
            dto.setDetailDtos(
                    transaction.getDetails().stream()
                            .map(detail -> modelMapper.map(detail, WeighingDetailDto.class))
                            .toList()
            );
        }
        return dto;
    }
    @Override
    public List<TransactionDto> getAllTransactions() {
        List<WeighingTransaction> transactions = transactionRepo.findAll();
        return transactions.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TransactionDto> getTransactionsWithMissingSecondWeight() {
        List<WeighingTransaction> transactions = transactionRepo.findAll();

        return transactions.stream()
                .filter(transaction -> hasMissingSecondWeight(transaction))
                .map(this::convertToDto)
                .toList();
    }

    private boolean hasMissingSecondWeight(WeighingTransaction transaction) {
        if (transaction.getDetails() == null || transaction.getDetails().isEmpty()) {
            return false;
        }

        // Check if any detail has second weight as null or 0
        return transaction.getDetails().stream()
                .anyMatch(detail -> detail.getSecondWeight() == null || detail.getSecondWeight() == 0);
    }
    @Override
    public List<TransactionDto> getTransactionsBySupplierId(Long supplierId) {
        List<WeighingTransaction> transactions = transactionRepo.findByCustomerId(supplierId);
        return transactions.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TransactionDto> getTransactionsByVehicleId(Long vehicleId) {
        List<WeighingTransaction> transactions = transactionRepo.findByDetailsVehicleVehicleId(vehicleId);
        return transactions.stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public List<TransactionDto> getTransactionsByDriverId(Long driverId) {
        List<WeighingTransaction> transactions = transactionRepo.findByDriverId(driverId);
        return transactions.stream()
                .map(this::convertToDto)
                .toList();
    }
    @Override
    public List<TransactionDto> getAllIncompleteTransactions() {
        List<WeighingTransaction> transactions = transactionRepo.findAll();
        return transactions.stream()
                .filter(transaction -> !transaction.isActive())
                .map(this::convertToDto)
                .toList();
    }

}