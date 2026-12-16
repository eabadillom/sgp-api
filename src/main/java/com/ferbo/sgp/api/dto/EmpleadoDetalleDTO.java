package com.ferbo.sgp.api.dto;

/**
 *
 * @author alberto
 */
public class EmpleadoDetalleDTO extends EmpleadoDTO
{
    private String numero;
    private String puesto;

    public EmpleadoDetalleDTO() {
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    @Override
    public String toString() {
        return "EmpleadoDetalleDTO[" + "numero: " + numero + ", nombre: " + super.getNombre() + ", primerApellido: " + super.getPrimerApellido()
            + ", segundoApellido: " + super.getSegundoApellido() + ", puesto: " + puesto + ']';
    }    
    
}
