package com.vdobrev.renewflow.offer;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface OfferMapper {

    @Mapping(target = "planId", source = "plan.id")
    @Mapping(target = "planCode", source = "plan.code")
    @Mapping(target = "planName", source = "plan.name")
    @Mapping(target = "dataGb", source = "plan.dataGb")
    @Mapping(target = "minutes", source = "plan.minutes")
    OfferResponse toResponse(Offer offer);
}
