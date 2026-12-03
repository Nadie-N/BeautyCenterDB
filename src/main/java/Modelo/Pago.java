package Modelo;

import java.math.BigDecimal;
import java.util.Date;

public class Pago {

    private int idPago;
    private int idCita;
    private Date fechaPago;
    private BigDecimal total;
    private String metodoPago;
    private String estado;

    public Pago() {
    }

    public Pago(int idPago, int idCita, Date fechaPago,
            BigDecimal total, String metodoPago, String estado) {
        this.idPago = idPago;
        this.idCita = idCita;
        this.fechaPago = fechaPago;
        this.total = total;
        this.metodoPago = metodoPago;
        this.estado = estado;
    }

    public int getIdPago() {
        return idPago;
    }

    public void setIdPago(int idPago) {
        this.idPago = idPago;
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public Date getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(Date fechaPago) {
        this.fechaPago = fechaPago;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
