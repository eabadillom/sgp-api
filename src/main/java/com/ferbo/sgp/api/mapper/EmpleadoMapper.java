package com.ferbo.sgp.api.mapper;

import com.ferbo.sgp.api.dto.EmpleadoDTO;
import com.ferbo.sgp.api.model.Empleado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmpleadoMapper 
{
    @Mapping(source = "idEmpleado", target = "id")
    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "primeroAp", target = "primerApellido")
    @Mapping(source = "segundoAp", target = "segundoApellido")
    EmpleadoDTO toDTO(Empleado empleado);
    
    @Mapping(source = "id", target = "idEmpleado")
    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "primerApellido", target = "primeroAp")
    @Mapping(source = "segundoApellido", target = "segundoAp")
    Empleado toEntity(EmpleadoDTO empleadoDTO);
    
}
