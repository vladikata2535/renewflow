package com.vdobrev.renewflow.offer;

import org.mapstruct.Mapper;

@Mapper
interface PlanMapper {

    PlanResponse toResponse(Plan plan);
}
