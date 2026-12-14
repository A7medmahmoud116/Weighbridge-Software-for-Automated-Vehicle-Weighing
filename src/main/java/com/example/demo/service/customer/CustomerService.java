package com.example.demo.service.customer;

import com.example.demo.dto.CustomerDto;
import com.example.demo.exceptions.AlreadyExistsException;
import com.example.demo.exceptions.ResourceNotFoundException;
import com.example.demo.model.Customer;
import com.example.demo.repository.CustomerRepository;
import com.example.demo.request.CustomerRequest;
import com.example.demo.request.CustomerUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService implements ICustomerService {

    private final CustomerRepository customerRepository;
    private final ModelMapper modelMapper;

    @Override
    public CustomerDto addCustomer(CustomerRequest request) {
        // Unique check (by name + phone)
        if (customerRepository.existsByNameAndPhone(request.getName(), request.getPhone())) {
            throw new AlreadyExistsException("Customer already exists with name: " + request.getName() +
                    " and phone: " + request.getPhone());
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setPhone(request.getPhone());
        customer.setAddress(request.getAddress());
        customer.setActive(true);

        return toCustomerDto(customerRepository.save(customer));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (!customer.isActive()) {
            throw new ResourceNotFoundException("Customer is not active");
        }
        return toCustomerDto(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDto getCustomerByName(String name) {
        Customer customer = customerRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (!customer.isActive()) {
            throw new ResourceNotFoundException("Customer is not active");
        }
        return toCustomerDto(customer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> getAllCustomers() {
        return convertAllCustomersToDto(customerRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> getAllActiveCustomers() {
        return convertAllCustomersToDto(
                customerRepository.findAll()
                        .stream()
                        .filter(Customer::isActive)
                        .toList()
        );
    }

    @Override
    public CustomerDto updateCustomer(Long id, CustomerUpdateRequest request) {
        Customer existingCustomer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        if (!existingCustomer.isActive()) {
            throw new ResourceNotFoundException("Customer is not active");
        }

        // Check uniqueness for name
        if (!existingCustomer.getName().equals(request.getName()) &&
                customerRepository.existsByName(request.getName())) {
            throw new AlreadyExistsException(
                    "Customer already exists with name: " + request.getName()
            );
        }

        // Check uniqueness for phone
        if (!existingCustomer.getPhone().equals(request.getPhone()) &&
                customerRepository.existsByPhone(request.getPhone())) {
            throw new AlreadyExistsException(
                    "Customer already exists with phone: " + request.getPhone()
            );
        }

        existingCustomer.setName(request.getName());
        existingCustomer.setPhone(request.getPhone());
        existingCustomer.setAddress(request.getAddress());

        return toCustomerDto(customerRepository.save(existingCustomer));
    }

    @Override
    public void deleteCustomer(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        customerRepository.delete(customer);
    }

    @Override
    public void inActiveCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (!customer.isActive()) {
            throw new ResourceNotFoundException("Customer is already not active");
        }
        customer.setActive(false);
        customerRepository.save(customer);
    }

    @Override
    public void activeCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        if (customer.isActive()) {
            throw new AlreadyExistsException("Customer is already active");
        }
        customer.setActive(true);
        customerRepository.save(customer);
    }

    @Override
    public CustomerDto toCustomerDto(Customer customer) {
        return modelMapper.map(customer, CustomerDto.class);
    }

    @Override
    public List<CustomerDto> convertAllCustomersToDto(List<Customer> customers) {
        return customers.stream()
                .map(this::toCustomerDto)
                .toList();
    }
}
