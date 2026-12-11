
package com.wiremit.transfers.mapper;

import com.wiremit.transfers.dto.request.RecipientRequestDTO;
import com.wiremit.transfers.dto.response.RecipientResponseDTO;
import com.wiremit.transfers.entity.Recipient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RecipientMapper {

    @Mapping(target = "recipientId", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "transfers", ignore = true)
    Recipient toEntity(RecipientRequestDTO requestDTO);

    @Mapping(source = "customer.customerId", target = "customerId")
    RecipientResponseDTO toResponse(Recipient recipient);

    List<RecipientResponseDTO> toResponseList(List<Recipient> recipients);

}
