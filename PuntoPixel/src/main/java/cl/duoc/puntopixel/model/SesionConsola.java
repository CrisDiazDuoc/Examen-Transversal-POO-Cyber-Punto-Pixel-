package cl.duoc.puntopixel.model;

public class SesionConsola extends Sesion implements Promocionable {

    public enum Consola {
        PLAYSTATION,
        XBOX
    }

    private Consola consola;
    private int cantidadControles;

    public SesionConsola(String codigo, int horas, boolean usaCupon, Consola consola, int cantidadControles) {
        super(codigo, horas, usaCupon);
        setConsola(consola);
        setCantidadControles(cantidadControles);
    }

    public Consola getConsola() {
        return consola;
    }

    public void setConsola(Consola consola) {
        if (consola == null) {
            throw new IllegalArgumentException("Debe seleccionar una consola válida");
        }
        this.consola = consola;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setCantidadControles(int cantidadControles) {
        if (cantidadControles < 1 || cantidadControles > 4) {
            throw new IllegalArgumentException("La cantidad de controles debe estar entre 1 y 4.");
        }
        this.cantidadControles = cantidadControles;
    }

    @Override
    public int calcularSubtotal() {
        int controlesAdicionales = cantidadControles - 1;
        return (getHoras() * 2000) + (controlesAdicionales * 500);
    }

    @Override
    public int aplicarCupon() {
        int subtotal = calcularSubtotal();
        if (!isUsaCupon()) {
            return subtotal;
        }
        return subtotal - (subtotal * 20) / 100;
    }

    @Override
    public String getTipo() {
        return "Consola";
    }
}
