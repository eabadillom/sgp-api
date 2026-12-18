package com.ferbo.sgp.api.service;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ferbo.sgp.api.auth.JwtUtil;
import com.ferbo.sgp.api.dto.ControlMovilDTO;
import com.ferbo.sgp.api.dto.UsuarioMovilDTO;
import com.ferbo.sgp.api.mapper.ControlMovilMapper;
import com.ferbo.sgp.api.model.ControlMovil;
import com.ferbo.sgp.api.model.Empleado;
import com.ferbo.sgp.api.model.Sistema;
import com.ferbo.sgp.api.repository.ControlMovilRepo;
import com.ferbo.sgp.api.tool.DateUtil;
import com.ferbo.sgp.api.tool.SecurityTool;

import com.ferbo.tools.exception.SystemException;
import com.ferbo.tools.exception.ValidationException;
import com.ferbo.tools.exception.RuleException;

@Service
public class ControlMovilSrv {

    private static Logger log = LogManager.getLogger(ControlMovilSrv.class);
    private static final long DIA = 24L * 60 * 60 * 1000;
    private static final long VIGENCIA = 7 * DIA;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    SistemaSrv sistemaService;

    @Autowired
    private SecurityTool securityTool;

    @Autowired
    private ControlMovilRepo controlMovilRepo;

    @Autowired
    private EmpleadoSrv empleadoService;
    
    @Autowired
    private ControlMovilMapper controlMovilMapper;

    public UsuarioMovilDTO obtenerUsuario(HttpServletRequest request, UsuarioMovilDTO body) {
        UsuarioMovilDTO usuario = new UsuarioMovilDTO();

        String[] credenciales = null;

        String token = null;
        String refreshToken = null;

        Boolean valido = Boolean.TRUE;

        Map<String, String> tokenResponse = new HashMap<String, String>();

        log.info("Inicia proceso de extraccion de credenciales");
        credenciales = securityTool.extractCredentials(request);
        token = jwtUtil.generateToken(credenciales[0]);
        refreshToken = jwtUtil.generateRefreshToken(credenciales[1]);
        log.info("Finaliza proceso de extraccion de credenciales");

        log.info("Inicia proceso de obtencion del sistema");
        Sistema sistemaReferencia = sistemaService.buscarPorNombre(credenciales[0]);
        log.info("Finaliza proceso de obtencion del sistema");

        Date hoy = DateUtil.now();
        DateUtil.resetTime(hoy);

        log.info("Inicia proceso para generar el token");
        tokenResponse.put("access_token", token);
        tokenResponse.put("refresh_token", refreshToken);
        log.info("Finaliza proceso para generar el token");

        Date fechaExpiracion = DateUtil.addDay(hoy, 7);

        ControlMovil nuevoToken = controlMovilRepo.findTopBySistemaOrderByIdDesc(sistemaReferencia);

        if(nuevoToken != null) { 
            Boolean validezToken = estaEnUltimoDia(nuevoToken);
            log.info("El ultimo token del sistema solicitante: {}", nuevoToken);
            if(!validezToken && nuevoToken.getValido()){
                log.info("Ya existe un token valido, se mantiene");
                log.info("Inicia proceso de para notificar del token existente");
                token = nuevoToken.getToken();
                refreshToken = nuevoToken.getToken();
                fechaExpiracion = new Date(System.currentTimeMillis() + VIGENCIA);
                valido = nuevoToken.getValido();
                log.info("Finaliza proceso de para notificar del token existente");
            } else {
                nuevoToken.setValido(Boolean.FALSE);
                controlMovilRepo.save(nuevoToken);
                nuevoToken = new ControlMovil();
            }
        } else {
            nuevoToken = new ControlMovil(); 
        }

        nuevoToken.setSistema(sistemaReferencia);
        nuevoToken.setExpiracion(fechaExpiracion);
        nuevoToken.setToken(token);
        nuevoToken.setValido(valido);

        log.info("Inicia proceso de guardado de  token");
        controlMovilRepo.save(nuevoToken);
        log.info("Finaliza proceso de guardado de  token");

        log.info("Inicia proceso para construir el usurio");

        log.info("Inicia proceso para obtener el empleado por su numero");
        Empleado empleado = empleadoService.buscarPorNumeroEmpleado(body.getNumeroUsuario());
        log.info("Finaliza proceso para obtener el empleado por su numero");

        usuario.setNumeroUsuario(empleado.getNumeroEmpleado());
        usuario.setNombreUsuario(empleado.getNombre());
        usuario.setPrimerApUsuario(empleado.getPrimeroAp());
        usuario.setSegundoApUsuario(empleado.getSegundoAp());
        usuario.setToken(token);
        usuario.setRefreshToken(refreshToken);
        usuario.setPuesto(empleado.getInformacionEmpresa().getPuesto().getDescripcion());

        log.info("Finaliza proceso para construir el usurio");

        return usuario;
    }
    
    public boolean estaEnUltimoDia(ControlMovil t) 
    {
        long inicioUltimoDia = t.getExpiracion().getTime() - DIA;
        return System.currentTimeMillis() >= inicioUltimoDia;
    }

    public String deshabilitarToken(String authHeader){
         String token = authHeader.replace("Bearer ", "");
        
		ControlMovil controlMovil = controlMovilRepo.findByToken(token).orElseThrow(()-> new RuntimeException("No se tiene un sistema asginado"));

        controlMovil.setValido(Boolean.FALSE);

        controlMovilRepo.save(controlMovil);

        return "El proceso finalizo exitosamente";
    }

    public ControlMovil obtenerPorTokenSolicitante(String token) throws  SystemException, ValidationException {

        if (token == null || "".equalsIgnoreCase(token)) {
            throw new ValidationException("El token no puede estar vacío");
        }

        ControlMovil controlMovil = controlMovilRepo.findByToken(token)
                                                    .orElseThrow(() -> new SystemException("No token recibido no existe en el sistema"));

        if (!controlMovil.getValido()) {
            throw new RuleException("El token recibido no es valido");
        }

        return controlMovil;
    }

    public synchronized ControlMovil desahabilitarTokenPorControlMovil(ControlMovil controlMovil) throws ValidationException, SystemException{
        
        if (controlMovil == null) {
            throw new ValidationException("El control movil no puede ser vacío");
        }

        if (controlMovil.getId() == null) {
            throw new ValidationException("El control movil no se encuentra en el sistema");
        }

        if (!controlMovil.getValido()) {
            throw new RuleException("El token ya se encuentra deshabilitado");
        }

    
        controlMovil.setValido(Boolean.FALSE);

        controlMovilRepo.save(controlMovil);

        return controlMovil;
    }
    
    public void validarContrasenia(String password) throws Exception {
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("La contraseña no puede ser vacía, ni se un espacio en blanco.");
        }

        securityTool.checkPassword(password.trim());
    }
    
    public ControlMovilDTO convertirControlMovil(ControlMovil controlMovil) {
        return controlMovilMapper.toDto(controlMovil);
    }
    
}
