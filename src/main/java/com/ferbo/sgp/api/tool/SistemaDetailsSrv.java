package com.ferbo.sgp.api.tool;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.ferbo.sgp.api.model.Sistema;
import com.ferbo.sgp.api.repository.SistemaRepo;

@Service
public class SistemaDetailsSrv implements UserDetailsService {
	
	private static Logger log = LogManager.getLogger(SistemaDetailsSrv.class);
	
	@Autowired
	private SistemaRepo sistemaRepo;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
            log.info("Buscando usuario sistema: {}", username);
            UserDetails user = null;
            Sistema sistema = null;
            
            try {    
                sistema = sistemaRepo.findByNombre(username);

                if (sistema == null) {
                    log.warn("No se encontró el usuario sistema: {}", username);
                    throw new UsernameNotFoundException("Usuario no encontrado: " + username);
                }

                log.info("Se encontro usuario sistema: {}", sistema.getNombre());

                user = User.withUsername(sistema.getNombre())
                    .password(sistema.getPassword())
                    .roles(sistema.getRol())
                    .build();
            
            } catch(UsernameNotFoundException ex) {
                log.error("Problema para extraer el usuario: " + username, ex);
                throw ex;
            } 
            
            return user;
	}
}
