package com.ferbo.sgp.api.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ferbo.sgp.api.dto.EmpleadoDTO;
import com.ferbo.sgp.api.dto.EmpleadoDetalleDTO;
import com.ferbo.sgp.api.model.Empleado;
import com.ferbo.sgp.api.mapper.EmpleadoMapper;
import com.ferbo.sgp.api.repository.EmpleadoRepo;
import java.util.Comparator;
import java.util.stream.Collectors;
import com.ferbo.sgp.api.mapper.EmpleadoDetalleMapper;

@Service
public class EmpleadoSrv 
{
    @Autowired
    EmpleadoRepo detEmpleadoRepository;
    
    @Autowired
    EmpleadoMapper empleadoMapper;
    
    @Autowired
    private EmpleadoDetalleMapper empleadoDetalleMapper;

    public List<Empleado> obtenerEmpleados(){
        return (List<Empleado>) detEmpleadoRepository.findAll();
    }

    public Empleado buscarPorNumeroEmpleado(String numeroEmpleado ){
        return (Empleado) detEmpleadoRepository.findByNumeroEmpleado(numeroEmpleado)
            .orElseThrow(() -> new RuntimeException("No se encontro registro de empleado con ese indentificador"));
    }
    
    public List<Empleado> obtenerEmpleadosActivos() {
    	return (List<Empleado>) detEmpleadoRepository.findByActivo();
    }
    
    public List<EmpleadoDTO> obtenerEmpleadosDTO() {
        List<EmpleadoDTO> listEmpleadosDTO = this.obtenerEmpleadosActivos().stream()
            .map(this::convertirEmpleado).collect(Collectors.toList());
        
        return listEmpleadosDTO.stream()
            .sorted(Comparator.comparing(EmpleadoDTO::getNombre)
            .thenComparing(EmpleadoDTO::getPrimerApellido))
            .collect(Collectors.toList());
    }
    
    public EmpleadoDetalleDTO obtenerEmpleadoDetalleDTO(String numeroEmpleado) {
        Empleado empleado = (Empleado) detEmpleadoRepository.findByNumeroEmpleado(numeroEmpleado)
            .orElseThrow(() -> new RuntimeException("No se encontro registro de empleado con ese indentificador"));
        
        return convertirEmpleadoDetDTO(empleado);
    }
    
    public EmpleadoDTO convertirEmpleado(Empleado empleado) {
        return empleadoMapper.toDTO(empleado);
    }
    
    public EmpleadoDetalleDTO convertirEmpleadoDetDTO(Empleado empleado)
    {
        return empleadoDetalleMapper.toDTO(empleado);
    }
    
}
