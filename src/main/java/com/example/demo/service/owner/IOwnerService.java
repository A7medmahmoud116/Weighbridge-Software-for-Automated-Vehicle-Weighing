package com.example.demo.service.owner;

import com.example.demo.dto.OwnerDto;
import com.example.demo.model.vehicle.Owner;
import com.example.demo.request.AddOwnerRequest;
import com.example.demo.request.UpdateOwnerRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface IOwnerService {

    OwnerDto addOwner(AddOwnerRequest request);

    @Transactional(readOnly = true)
    OwnerDto getOwnerById(Long id);

    @Transactional(readOnly = true)
    OwnerDto getOwnerByName(String name);

    @Transactional(readOnly = true)
    List<OwnerDto> getAllOwners();

    @Transactional(readOnly = true)
    List<OwnerDto> getAllActiveOwners();

    OwnerDto updateOwner(Long id, UpdateOwnerRequest request);

    void deleteOwner(Long id);

    void inActiveOwnerById(Long id);

    void activeOwnerById(Long id);

    OwnerDto toOwnerDto(Owner owner);

    List<OwnerDto> convertAllOwnersToDto(List<Owner> owners);
}
