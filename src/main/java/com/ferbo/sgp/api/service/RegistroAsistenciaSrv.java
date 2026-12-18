package com.ferbo.sgp.api.service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ferbo.sgp.api.dto.RegistroAsisDTO;
import com.ferbo.sgp.api.dto.RegistroAsistenciaDTO;
import com.ferbo.sgp.api.dto.RegistroDetalleDTO;
import com.ferbo.sgp.api.dto.RegistroDTO;
import com.ferbo.sgp.api.mapper.EmpleadoAsisMapper;
import com.ferbo.sgp.api.mapper.RegistroAsistenciaMapper;
import com.ferbo.sgp.api.mapper.RegistroDetalleMapper;
import com.ferbo.sgp.api.mapper.RegistroMapper;
import com.ferbo.sgp.api.model.Empleado;
import com.ferbo.sgp.api.model.RegistroAsistencia;
import com.ferbo.sgp.api.repository.EmpleadoRepo;
import com.ferbo.sgp.api.repository.EstadoRegistroRepo;
import com.ferbo.sgp.api.repository.RegistroAsistenciaRepo;
import com.ferbo.sgp.api.tool.DateUtil;

@Service
public class RegistroAsistenciaSrv {
	private static Logger log = LogManager.getLogger(RegistroAsistenciaSrv.class);

	@Autowired
	private RegistroAsistenciaRepo asistenciaRepo;
        
        @Autowired
        private EmpleadoRepo empleadoRepo;

	@Autowired
	private RegistroDetalleMapper registroCompletoMapper;

	@Autowired
	private RegistroMapper registroParcialMapper;

	@Autowired
	private EstadoRegistroRepo estadoRegistroRepo;
        
        @Autowired
        private EmpleadoAsisMapper empleadoAsisMapper;

        @Autowired
        private RegistroAsistenciaMapper registroAsistenciaMapper;

	public RegistroAsistencia guardar(RegistroAsistencia asistencia) {
		RegistroAsistencia asistenciaPrevia = null;
		OffsetDateTime fechaEntrada = asistencia.getFechaEntrada();

		OffsetDateTime fechaInicio = fechaEntrada.withHour(0).withMinute(0).withSecond(0).withNano(0);
		OffsetDateTime fechaFin = fechaEntrada.withHour(23).withMinute(59).withSecond(59).withNano(999);

		/*
		 * Se debe verificar en el SGP si el número de empleado ya cuenta con un
		 * registro de asistencia.
		 */
		Optional<RegistroAsistencia> oAsistencia = asistenciaRepo
				.buscarPorPeriodo(asistencia.getEmpleado().getNumeroEmpleado(), fechaInicio, fechaFin);

		if (oAsistencia.isPresent()) {
			/*
			 * Si hay un regitro previo de asistencia para el mismo día, entonces
			 * el usuario ya había registrado su asistencia.
			 */
			asistenciaPrevia = oAsistencia.get();

			if (asistencia.getFechaSalida() == null) {
				asistenciaPrevia.setFechaSalida(asistencia.getFechaEntrada());
			} else {
				asistenciaPrevia.setFechaSalida(asistencia.getFechaSalida());
			}
			asistencia = asistenciaRepo.save(asistenciaPrevia);
			log.info("Actualizando asistencia: {}", asistencia);
		} else {
			/**
			 * En caso de no tener registro de asistencia en SGP, entonces
			 * se guardará un nuevo registro tal como se recibe de la sincronización
			 * del FP-Client
			 */
			asistencia = asistenciaRepo.save(asistencia);
			log.info("Guardando asistencia: {}", asistencia);
		}

		return asistencia;
	}
	
	public List<RegistroDTO> obtenerPorPeriodoYEstatus(String fechaIni, String fechaFin, String codgio) {

		OffsetDateTime fechaInicio = DateUtil.stringToOffSetTime(fechaIni);
		OffsetDateTime fechaFinal = DateUtil.stringToOffSetTime(fechaFin);

		fechaInicio = DateUtil.resetOffSetTime(fechaInicio);
		fechaFinal = DateUtil.setToEndOfDay(fechaFinal);

		if (fechaInicio.isAfter(fechaFinal)) {
			OffsetDateTime fechaAux = fechaFinal;
			fechaFinal = fechaInicio;
			fechaInicio = fechaAux;
		}

		return asistenciaRepo.buscarPorPeriodo(fechaInicio, fechaFinal, null, codgio)
                        .stream()
                        .map(this::convertir)
                        .collect(Collectors.toList());
	}
        
        public List<RegistroAsisDTO> buscarPorParametros(String fechaIni, String fechaFin, Integer idPlanta, Integer idEmpresa) 
        {
            log.info("Buscando empleados por el periodo {} al {}, planta {} y empresa {}.", fechaIni, fechaFin, idPlanta, idEmpresa);
            OffsetDateTime fechaInicio = DateUtil.stringToOffSetTime(fechaIni);
            OffsetDateTime fechaFinal = DateUtil.stringToOffSetTime(fechaFin);

            fechaInicio = DateUtil.resetOffSetTime(fechaInicio);
            fechaFinal = DateUtil.setToEndOfDay(fechaFinal);

            return empleadoRepo.findByParametros(fechaInicio, fechaFinal, idPlanta, idEmpresa).stream().map(this::convertirEmpleadoAsis).collect(Collectors.toList());
        }
        
        public RegistroAsisDTO obtenerRegistrosPorEmpleado(String fechaIni, String fechaFin, Integer idEmpleado) 
        {
            log.info("Buscando asistencias del empleado {} del periodo {} al {}.", idEmpleado,fechaIni, fechaFin);
            OffsetDateTime fechaInicio = DateUtil.stringToOffSetTime(fechaIni);
            OffsetDateTime fechaFinal = DateUtil.stringToOffSetTime(fechaFin);

            fechaInicio = DateUtil.resetOffSetTime(fechaInicio);
            fechaFinal = DateUtil.setToEndOfDay(fechaFinal);

            Empleado empleado = empleadoRepo.findById(idEmpleado).orElseThrow(()-> new RuntimeException("No se encontro al empleado con el identificador dado"));
            List<RegistroAsistencia> listAsistencia = asistenciaRepo.buscarPorPeriodo(fechaInicio, fechaFinal, idEmpleado, null);

            RegistroAsisDTO empleadoDTO = new RegistroAsisDTO();
            empleadoDTO.setId(idEmpleado);
            empleadoDTO.setNombre(empleado.getNombre());
            empleadoDTO.setPrimerAp(empleado.getPrimeroAp());
            empleadoDTO.setSegundoAp(empleado.getSegundoAp());

            List<RegistroAsistenciaDTO> listAsistenciaDTO = new ArrayList();
            for(RegistroAsistencia registro : listAsistencia) {
                RegistroAsistenciaDTO asistenciaDTO = new RegistroAsistenciaDTO();
                asistenciaDTO.setId(registro.getId());
                asistenciaDTO.setFechaEntrada(registro.getFechaEntrada());
                asistenciaDTO.setCodigoRegistro(registro.getStatus().getCodigo());
                listAsistenciaDTO.add(asistenciaDTO);
            }
            empleadoDTO.setAsistencia(listAsistenciaDTO);

            return empleadoDTO;
        }

	public RegistroDetalleDTO obtenerRegistoPorId(Integer id) throws Exception {

		RegistroAsistencia registro = asistenciaRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("No existe registro con ese identificador"));

		RegistroDetalleDTO registroCompletoDTO = registroCompletoMapper.toDTO(registro);

		return registroCompletoDTO;

	}

	public RegistroDetalleDTO actualizarEstatusRegistro(Integer id, RegistroDetalleDTO body) {

		RegistroAsistencia registro = asistenciaRepo.findById(id)
				.orElseThrow(() -> new RuntimeException("No existe registro con ese identificador"));

		registro.setStatus(estadoRegistroRepo.findByCodigo(body.getCodigoRegistro())
				.orElseThrow(() -> new RuntimeException("No existe registro con el codigo " + body.getCodigoRegistro()) ));

		asistenciaRepo.save(registro);

		return registroCompletoMapper.toDTO(registro);

	}
        
        public RegistroAsistencia buscarPorFechaEstatus(Integer idEmp, OffsetDateTime fecha, String codigo)
        {
            RegistroAsistencia registro = asistenciaRepo.buscarPorFecha(fecha, idEmp, codigo)
                    .orElseThrow(() -> new RuntimeException("No existe registro con ese identificador y fechas"));
            return registro;
        }
        
        public List<RegistroAsistencia> buscarPorEmpPeriodoSolicitud (Integer idEmp, String codigo, OffsetDateTime fechaInicial, OffsetDateTime fechaFin)
        {
            return asistenciaRepo.buscarPorPeriodo(fechaInicial, fechaFin, idEmp, codigo);
        }

	public RegistroDTO convertir(RegistroAsistencia registroAsistencia) {
		return registroParcialMapper.toDTO(registroAsistencia);
	}
        
        public RegistroAsisDTO convertirEmpleadoAsis(Empleado empleado) {
            return empleadoAsisMapper.toDTO(empleado);
        }

        public RegistroAsistenciaDTO convertirRegistroAsistencia(RegistroAsistencia registro) {
            return registroAsistenciaMapper.toDTO(registro);
        }
}