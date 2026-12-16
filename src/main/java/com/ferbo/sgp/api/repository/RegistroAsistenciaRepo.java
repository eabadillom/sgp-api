package com.ferbo.sgp.api.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.ferbo.sgp.api.model.RegistroAsistencia;

public interface RegistroAsistenciaRepo extends CrudRepository<RegistroAsistencia, Integer>{
	
	@Query("SELECT r FROM RegistroAsistencia r WHERE r.empleado.numeroEmpleado = :numeroEmpleado AND r.fechaEntrada BETWEEN :fechaInicio AND :fechaFin")
	public abstract Optional<RegistroAsistencia> buscarPorPeriodo(String numeroEmpleado, OffsetDateTime fechaInicio, OffsetDateTime fechaFin);
        
        @Query("SELECT r FROM RegistroAsistencia r LEFT JOIN r.status s WHERE r.fecha = :fecha AND (:idEmp IS NULL OR r.empleado.idEmpleado = :idEmp) AND (:codigo IS NULL OR s.codigo = :codigo)")
        public abstract Optional<RegistroAsistencia> buscarPorFecha(OffsetDateTime fecha, Integer idEmp, String codigo);
        
        @Query("SELECT r FROM RegistroAsistencia r LEFT JOIN r.status s WHERE (r.fecha BETWEEN :fechaInicio AND :fechaFin) AND (:idEmp IS NULL OR r.empleado.idEmpleado = :idEmp) AND (:codigo IS NULL OR s.codigo = :codigo)")
        public abstract List<RegistroAsistencia> buscarPorPeriodo(OffsetDateTime fechaInicio, OffsetDateTime fechaFin, Integer idEmp, String codigo);
        
}
