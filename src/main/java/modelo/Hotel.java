package modelo;

import java.util.ArrayList;

/**
 * Clase contenedora del sistema: implemente aqui la logica. Use ArrayList para
 * guardar los objetos. Cree en el paquete modelo las demas clases que necesite.
 * NO cambie el nombre ni los parametros de estos metodos: el controlador los
 * usa tal cual.
 */
public class Hotel {

    private ArrayList<Habitacion> habitaciones;
    private ArrayList<Reserva> reservas;
    private int contadorReservas;

    public Hotel() {
        habitaciones = new ArrayList<>();
        reservas = new ArrayList<>();
        contadorReservas = 1;
    }

    private Habitacion buscarHabitacion(String numero) {
        for (Habitacion h : habitaciones) {
            if (h.getNumero().equalsIgnoreCase(numero)) {
                return h;
            }
        }
        return null;
    }

    private boolean tieneReservaVigente(String documento) {
        for (Reserva r : reservas) {
            if (r.getDocumento().equalsIgnoreCase(documento)
                    && (r.getEstado().equalsIgnoreCase("ACTIVA") || r.getEstado().equalsIgnoreCase("REASIGNADA"))) {
                return true;
            }
        }
        return false;
    }

    private Reserva buscarReservaDeHabitacion(String numeroHabitacion) {
        for (Reserva r : reservas) {
            if (r.getHabitacion().getNumero().equalsIgnoreCase(numeroHabitacion)
                    && (r.getEstado().equalsIgnoreCase("ACTIVA") || r.getEstado().equalsIgnoreCase("REASIGNADA"))) {
                return r;
            }
        }
        return null;
    }

    private Habitacion buscarMasBarataDisponible(String tipo, int personas) {
        Habitacion elegida = null;
        for (Habitacion h : habitaciones) {
            if (h.getEstado().equalsIgnoreCase("DISPONIBLE")
                    && h.getTipo().equalsIgnoreCase(tipo)
                    && h.getCapacidad() >= personas) {
                if (elegida == null || h.getPrecio() < elegida.getPrecio()) {
                    elegida = h;
                }
            }
        }
        return elegida;
    }

    // RF1. Habitaciones - boton "Registrar habitacion"
    public String registrarHabitacion(String numero, String tipo, int capacidad, double precioNoche) {

        if (numero.isEmpty() || tipo.isEmpty()) {
            return "ERROR: El numero y el tipo son obligatorios";
        }
        if (buscarHabitacion(numero) != null) {
            return "ERROR: El numero de habitacion ya existe";
        }
        if (!tipo.equalsIgnoreCase("SENCILLA") && !tipo.equalsIgnoreCase("DOBLE") && !tipo.equalsIgnoreCase("SUITE")) {
            return "ERROR: Tipo de habitacion no valido";
        }
        if (capacidad < 1 || capacidad > 6) {
            return "ERROR: La capacidad debe estar entre 1 y 6 personas";
        }
        if (precioNoche <= 0) {
            return "ERROR: El precio debe ser mayor que cero";
        }

        Habitacion nueva = new Habitacion(numero, tipo.toUpperCase(), capacidad, precioNoche);
        habitaciones.add(nueva);
        return "Habitacion " + numero + " registrada exitosamente";

    }

    // RF1. Habitaciones - boton "Ver estado"
    public String verEstado() {

        if (habitaciones.isEmpty() && reservas.isEmpty()) {
            return "ERROR: No hay habitaciones ni reservas registradas";
        }

        String salida = "--- HABITACIONES ---\n";
        for (Habitacion h : habitaciones) {
            salida += "Hab. " + h.getNumero() + " (" + h.getTipo() + ", cap: " + h.getCapacidad()
                    + ", $" + h.getPrecio() + "/noche) - " + h.getEstado() + "\n";
        }

        salida += "--- RESERVAS ---\n";
        if (reservas.isEmpty()) {
            salida += "No hay reservas registradas";
        } else {
            for (Reserva r : reservas) {
                salida += "Reserva #" + r.getConsecutivo() + " - " + r.getNombre() + " (" + r.getDocumento() + ") | "
                        + "Hab: " + r.getHabitacion().getNumero() + " | " + r.getPersonas() + " pers, "
                        + r.getNoches() + " noches | Total: $" + r.getTotal() + " | Estado: " + r.getEstado() + "\n";
            }
        }
        return salida;
    }

    // RF2. Reservar - boton "Reservar"
    public String reservar(String documento, String nombre, int personas, int noches, String tipo) {
        if (documento.isEmpty() || nombre.isEmpty() || tipo.isEmpty()) {
            return "ERROR: Documento, nombre y tipo son obligatorios";
        }
        if (personas < 1) {
            return "ERROR: Debe haber al menos 1 persona";
        }
        if (noches < 1 || noches > 30) {
            return "ERROR: Las noches deben estar entre 1 y 30";
        }
        if (!tipo.equalsIgnoreCase("SENCILLA") && !tipo.equalsIgnoreCase("DOBLE") && !tipo.equalsIgnoreCase("SUITE")) {
            return "ERROR: Tipo de habitacion no valido";
        }
        if (tieneReservaVigente(documento)) {
            return "ERROR: El huesped ya tiene una reserva vigente";
        }

        Habitacion asignada = buscarMasBarataDisponible(tipo, personas);
        if (asignada == null) {
            return "ERROR: No hay habitaciones disponibles del tipo " + tipo + " con capacidad suficiente";
        }

        Reserva nueva = new Reserva(contadorReservas++, documento, nombre, personas, noches, asignada);
        reservas.add(nueva);
        asignada.setEstado("OCUPADA");

        return "Reserva #" + nueva.getConsecutivo() + " creada para " + nombre
                + " en habitacion " + asignada.getNumero() + ". Total: $" + nueva.getTotal();
    }

    // RF3. Reportar dano - boton "Reportar dano"
    public String reportarDano(String numero) {
        if (numero.isEmpty()) {
            return "ERROR: El numero de habitacion es obligatorio";
        }

        Habitacion danada = buscarHabitacion(numero); // buscar habitacion dañada
        if (danada == null) {
            return "ERROR: La habitacion no existe";
        }
        if (danada.getEstado().equalsIgnoreCase("MANTENIMIENTO")) {
            return "ERROR: La habitacion ya esta en mantenimiento";
        }

        boolean estabaOcupada = danada.getEstado().equalsIgnoreCase("OCUPADA");
        danada.setEstado("MANTENIMIENTO");

        if (!estabaOcupada) {
            return "Habitacion " + numero + " paso a MANTENIMIENTO.";
        }

        Reserva reservaAfectada = buscarReservaDeHabitacion(numero);
        if (reservaAfectada == null) {
            return "Habitacion " + numero + " paso a MANTENIMIENTO.";
        }

        String[] categorias = {"SENCILLA", "DOBLE", "SUITE"}; // creo un arreglo para buscar la categoria
        int indiceInicio = 0;
        for (int i = 0; i < categorias.length; i++) {
            if (categorias[i].equalsIgnoreCase(danada.getTipo())) {
                indiceInicio = i; // guardo la posicion de la categoria
                break;
            }
        }
        Habitacion reemplazo = null;
        for (int i = indiceInicio; i < categorias.length; i++) {
            reemplazo = buscarMasBarataDisponible(categorias[i], reservaAfectada.getPersonas());
            if (reemplazo != null) {
                break;
            }
        }

        if (reemplazo != null) {
            reservaAfectada.setHabitacion(reemplazo);
            reservaAfectada.setEstado("REASIGNADA");
            reemplazo.setEstado("OCUPADA");
            return "Habitacion " + numero + " en MANTENIMIENTO. Reserva #" + reservaAfectada.getConsecutivo()
                    + " reasignada a habitacion " + reemplazo.getNumero() + " (" + reemplazo.getTipo()
                    + "). Total mantenido: $" + reservaAfectada.getTotal();
        } else {
            reservaAfectada.setEstado("CANCELADA");
            return "Habitacion " + numero + " en MANTENIMIENTO. No hay reemplazo disponible; reserva #"
                    + reservaAfectada.getConsecutivo() + " CANCELADA. Valor a devolver: $" + reservaAfectada.getTotal();
        }
    }

}
