package com.ferbo.sgp.api.mapper;

import com.ferbo.sgp.api.dto.EmpleadoDetalleDTO;
import com.ferbo.sgp.api.model.Empleado;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 *
 * @author alberto
 */
@Mapper(componentModel = "spring")
public interface EmpleadoDetalleMapper 
{
    @Mapping(source = "idEmpleado", target = "id")
    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "primeroAp", target = "primerApellido")
    @Mapping(source = "segundoAp", target = "segundoApellido")
    @Mapping(source = "numeroEmpleado", target = "numero")
    @Mapping(source = "empleado.informacionEmpresa.puesto.descripcion", target = "puesto")
    EmpleadoDetalleDTO toDTO(Empleado empleado);
    
    @Mapping(source = "id", target = "idEmpleado")
    @Mapping(source = "nombre", target = "nombre")
    @Mapping(source = "primerApellido", target = "primeroAp")
    @Mapping(source = "segundoApellido", target = "segundoAp")
    @Mapping(source = "numero", target = "numeroEmpleado")
    @Mapping(source = "puesto", target = "informacionEmpresa.puesto.descripcion")
    Empleado toEntity(EmpleadoDetalleDTO empleadoDTO);
    
}
