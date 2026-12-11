
package com.wiremit.transfers.service;

import com.wiremit.transfers.dto.request.CustomerRequestDTO;
import com.wiremit.transfers.dto.response.CustomerResponseDTO;
import com.wiremit.transfers.entity.Customer;
import com.wiremit.transfers.exception.DuplicateResourceException;
import com.wiremit.transfers.exception.ResourceNotFoundException;
import com.wiremit.transfers.mapper.CustomerMapper;
import com.wiremit.transfers.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    /*
     * CREATE CUSTOMER
     */
    public CustomerResponseDTO createCustomer(
            CustomerRequestDTO requestDTO
    ) {

        if (customerRepository.findByEmail(requestDTO.email()).isPresent()) {
            throw new DuplicateResourceException(
                    "A customer with this email already exists"
            );
        }

        Customer customer = customerMapper.toEntity(requestDTO);

        Customer savedCustomer = customerRepository.save(customer);

        return customerMapper.toResponse(savedCustomer);
    }


    /*
     * GET CUSTOMER BY ID
     */
    @Transactional(readOnly = true)
    public CustomerResponseDTO getCustomerById(UUID customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Customer not found"));

        return customerMapper.toResponse(customer);
    }


    /*
     * GET ALL CUSTOMERS
     */
    @Transactional(readOnly = true)
    public List<CustomerResponseDTO> getAllCustomers() {

        List<Customer> customers = customerRepository.findAll();

        return customerMapper.toResponseList(customers);
    }

}
