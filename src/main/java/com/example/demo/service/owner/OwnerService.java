package com.example.demo.service.owner;

import com.example.demo.dto.OwnerDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.vehicle.Owner;
import com.example.demo.repository.OwnerRepository;
import com.example.demo.request.AddOwnerRequest;
import com.example.demo.request.UpdateOwnerRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OwnerService implements IOwnerService {

    private final OwnerRepository ownerRepository;
    private final ModelMapper modelMapper;

    @Override
    public OwnerDto addOwner(AddOwnerRequest request) {
        if (ownerRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Owner already exists with name: " + request.getName());
        }

        Owner owner = new Owner();
        owner.setName(request.getName());
        owner.setActive(true);

        return toOwnerDto(ownerRepository.save(owner));
    }

    @Transactional(readOnly = true)
    @Override
    public OwnerDto getOwnerById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        if (!owner.isActive()) {
            throw new ResourceNotFoundException("Owner is not active");
        }
        return toOwnerDto(owner);
    }

    @Transactional(readOnly = true)
    @Override
    public OwnerDto getOwnerByName(String name) {
        Owner owner = ownerRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        if (!owner.isActive()) {
            throw new ResourceNotFoundException("Owner is not active");
        }
        return toOwnerDto(owner);
    }

    @Transactional(readOnly = true)
    @Override
    public List<OwnerDto> getAllOwners() {
        return convertAllOwnersToDto(ownerRepository.findAll());
    }

    @Transactional(readOnly = true)
    @Override
    public List<OwnerDto> getAllActiveOwners() {
        return convertAllOwnersToDto(
                ownerRepository.findAll()
                        .stream()
                        .filter(Owner::isActive)
                        .toList()
        );
    }

    @Override
    public OwnerDto updateOwner(Long id, UpdateOwnerRequest request) {
        Owner existingOwner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        if (!existingOwner.isActive()) {
            throw new ResourceNotFoundException("Owner is not active");
        }

        if (!existingOwner.getName().equals(request.getName()) &&
                ownerRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException("Owner already exists with name: " + request.getName());
        }

        existingOwner.setName(request.getName());

        return toOwnerDto(ownerRepository.save(existingOwner));
    }

    @Override
    public void deleteOwner(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        ownerRepository.delete(owner);
    }

    @Override
    public void inActiveOwnerById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        owner.setActive(false);
        ownerRepository.save(owner);
    }

    @Override
    public void activeOwnerById(Long id) {
        Owner owner = ownerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found"));
        if (owner.isActive()) {
            throw new AlreadyExistsException("Owner is already active");
        }
        owner.setActive(true);
        ownerRepository.save(owner);
    }

    @Override
    public OwnerDto toOwnerDto(Owner owner) {
        return modelMapper.map(owner, OwnerDto.class);
    }

    @Override
    public List<OwnerDto> convertAllOwnersToDto(List<Owner> owners) {
        return owners.stream()
                .map(this::toOwnerDto)
                .toList();
    }
}
