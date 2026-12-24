package com.ferbo.sgp.api.dto;

import java.time.OffsetDateTime;

public class RegistroAsistenciaDTO 
{
    private Integer id;
    private OffsetDateTime fecha;
    private OffsetDateTime horaEntrada;
    private OffsetDateTime horaSalida;
    private String codigoRegistro;

    public RegistroAsistenciaDTO() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public OffsetDateTime getFecha() {
        return fecha;
    }

    public void setFecha(OffsetDateTime fecha) {
        this.fecha = fecha;
    }

    public OffsetDateTime getHoraEntrada() {
        return horaEntrada;
    }

    public void setHoraEntrada(OffsetDateTime horaEntrada) {
        this.horaEntrada = horaEntrada;
    }

    public OffsetDateTime getHoraSalida() {
        return horaSalida;
    }

    public void setHoraSalida(OffsetDateTime horaSalida) {
        this.horaSalida = horaSalida;
    }

    public String getCodigoRegistro() {
        return codigoRegistro;
    }

    public void setCodigoRegistro(String codigoRegistro) {
        this.codigoRegistro = codigoRegistro;
    }

    @Override
    public String toString() {
        return "RegistroAsistenciaDTO[" + "id: " + id + ", fecha: " + fecha + ", horaEntrada: " + horaEntrada + ", horaSalida: " + horaSalida + ", codigoRegistro: " + codigoRegistro + ']';
    }
    
}
