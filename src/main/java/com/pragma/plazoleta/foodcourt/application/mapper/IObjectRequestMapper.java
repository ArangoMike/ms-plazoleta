package com.pragma.plazoleta.foodcourt.application.mapper;

import com.pragma.plazoleta.foodcourt.application.dto.request.ObjectRequestDto;
import com.pragma.plazoleta.foodcourt.domain.model.ObjectModel;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        unmappedSourcePolicy = ReportingPolicy.IGNORE)
public interface IObjectRequestMapper {
    ObjectModel toObject(ObjectRequestDto objectRequestDto);
}
