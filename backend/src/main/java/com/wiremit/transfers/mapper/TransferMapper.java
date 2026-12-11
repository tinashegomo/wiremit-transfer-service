
package com.wiremit.transfers.mapper;

import com.wiremit.transfers.dto.response.TransferResponseDTO;
import com.wiremit.transfers.entity.Transfer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransferMapper {

    @Mapping(source = "customer.customerId", target = "customerId")
    @Mapping(source = "recipient.recipientId", target = "recipientId")
    TransferResponseDTO toResponse(Transfer transfer);

    List<TransferResponseDTO> toResponseList(List<Transfer> transfers);

}
