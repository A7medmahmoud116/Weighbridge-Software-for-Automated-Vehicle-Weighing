package com.example.demo.service.customer;

import com.example.demo.dto.CustomerDto;
import com.example.demo.model.Customer;
import com.example.demo.request.CustomerRequest;
import com.example.demo.request.CustomerUpdateRequest;

import java.util.List;

public interface ICustomerService {
    CustomerDto addCustomer(CustomerRequest request);

    CustomerDto getCustomerById(Long id);

    CustomerDto getCustomerByName(String name);

    List<CustomerDto> getAllCustomers();

    List<CustomerDto> getAllActiveCustomers();

    CustomerDto updateCustomer(Long id, CustomerUpdateRequest request);

    void deleteCustomer(Long id);

    void inActiveCustomerById(Long id);

    void activeCustomerById(Long id);

    CustomerDto toCustomerDto(Customer customer);

    List<CustomerDto> convertAllCustomersToDto(List<Customer> customers);
}
