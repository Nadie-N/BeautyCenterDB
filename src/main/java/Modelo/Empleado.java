package Modelo;

import java.math.BigDecimal;
import java.util.Date;

public class Empleado {
    private int idEmpleado;
    private String nombre;
    private String apellido;
    private String telefono;
    private String correo;
    private String cargo;
    private BigDecimal salario;
    private Date fechaContratacion;
    private boolean estado;

    public Empleado() {}

    public Empleado(int idEmpleado, String nombre, String apellido, String telefono,
                    String correo, String cargo, BigDecimal salario,
                    Date fechaContratacion, boolean estado) {
        this.idEmpleado = idEmpleado;
        this.nombre = nombre;
        this.apellido = apellido;
        this.telefono = telefono;
        this.correo = correo;
        this.cargo = cargo;
        this.salario = salario;
        this.fechaContratacion = fechaContratacion;
        this.estado = estado;
    }

    public int getIdEmpleado(){
        return idEmpleado; 
    }
    
    public void setIdEmpleado(int idEmpleado){ 
        this.idEmpleado = idEmpleado; 
    }
    
    public String getNombre(){
        return nombre; 
    }
    
    public void setNombre(String nombre){ 
        this.nombre = nombre; 
    }
    
    public String getApellido(){
        return apellido; 
    }
    
    public void setApellido(String apellido){ 
        this.apellido = apellido;
    }
    
    public String getTelefono(){ 
        return telefono; 
    }
    
    public void setTelefono(String telefono) { 
        this.telefono = telefono; }
    
    public String getCorreo(){
        return correo;
    }
    
    public void setCorreo(String correo){ 
        this.correo = correo; 
    }
    
    public String getCargo(){ 
        return cargo; 
    }
    
    public void setCargo(String cargo){ 
        this.cargo = cargo; 
    }
    
    public BigDecimal getSalario() {
        return salario; }
    
    public void setSalario(BigDecimal salario){ 
        this.salario = salario; 
    }
    
    public Date getFechaContratacion(){ 
        return fechaContratacion; 
    }
    
    public void setFechaContratacion(Date fechaContratacion){
        this.fechaContratacion = fechaContratacion; 
    }
    
    public boolean isEstado(){
        return estado; 
    }
    
    public void setEstado(boolean estado){ 
        this.estado = estado;
    }
}
