/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

/**
 *
 * @author usuario
 */
public class Reserva {

    private int consecutivo;
    private String documento;
    private String nombre;
    private int personas;
    private int noches;
    private Habitacion habitacion;
    private double total;
    private String estado;

    public Reserva(int consecutivo, String documento, String nombre, int personas, int noches, Habitacion habitacion) {
        this.consecutivo = consecutivo;
        this.documento = documento;
        this.nombre = nombre;
        this.personas = personas;
        this.noches = noches;
        this.habitacion = habitacion;
        this.total = habitacion.getPrecio() * noches;
        this.estado = "ACTIVA";
    }

    public int getConsecutivo() {
        return consecutivo;
    }

    public String getDocumento() {
        return documento;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPersonas() {
        return personas;
    }

    public int getNoches() {
        return noches;
    }

    public Habitacion getHabitacion() {
        return habitacion;
    }

    public void setHabitacion(Habitacion habitacion) {
        this.habitacion = habitacion;
    }

    public double getTotal() {
        return total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

}
