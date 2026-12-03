package Modelo;

import java.math.BigDecimal;

public class DetalleCita {

    private int idDetalle;
    private int idCita;
    private int idServicio;
    private BigDecimal precio;
    private int cantidad;

    public DetalleCita() {
    }

    public DetalleCita(int idDetalle, int idCita, int idServicio,
            BigDecimal precio, int cantidad) {
        this.idDetalle = idDetalle;
        this.idCita = idCita;
        this.idServicio = idServicio;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    public int getIdDetalle() {
        return idDetalle;
    }

    public void setIdDetalle(int idDetalle) {
        this.idDetalle = idDetalle;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
