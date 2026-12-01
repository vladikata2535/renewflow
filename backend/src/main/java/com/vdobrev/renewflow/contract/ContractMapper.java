package com.vdobrev.renewflow.contract;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface ContractMapper {

    @Mapping(target = "planCode", source = "plan.code")
    @Mapping(target = "planName", source = "plan.name")
    ContractResponse toResponse(Contract contract);
}
