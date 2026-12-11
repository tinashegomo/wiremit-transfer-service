
package com.wiremit.transfers.mapper;

import com.wiremit.transfers.dto.request.CustomerRequestDTO;
import com.wiremit.transfers.dto.response.CustomerResponseDTO;
import com.wiremit.transfers.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "recipients", ignore = true)
    @Mapping(target = "transfers", ignore = true)
    Customer toEntity(CustomerRequestDTO requestDTO);

    CustomerResponseDTO toResponse(Customer customer);

    List<CustomerResponseDTO> toResponseList(List<Customer> customers);

}
