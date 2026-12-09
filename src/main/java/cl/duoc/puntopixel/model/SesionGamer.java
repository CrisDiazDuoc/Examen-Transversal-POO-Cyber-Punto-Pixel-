package cl.duoc.puntopixel.model;

public class SesionGamer extends Sesion implements Promocionable {

    private enum Gama {
        CLASICA,
        PRO
    }

    private Gama gama;
    private boolean arriendaAudifonos;

    public SesionGamer(String codigo, int horas, boolean usaCupon, Gama gama, boolean arriendaAudifonos) {
        super(codigo, horas, usaCupon);
        setGama(gama);
        this.arriendaAudifonos = arriendaAudifonos;
    }

    public Gama getGama() {
        return gama;
    }

    public void setGama(Gama gama) {
        if (gama == null) {
            throw new IllegalArgumentException("Debe seleccionar una gama válida (Clásica o Pro).");
        }
        this.gama = gama;
    }

    public boolean isArriendaAudifonos() {
        return arriendaAudifonos;
    }

    public void setArriendaAudifonos(boolean arriendaAudifonos) {
        this.arriendaAudifonos = arriendaAudifonos;
    }

    @Override
    public int calcularSubtotal() {
        int costeHoras = (gama == Gama.PRO) ? 2000 : 1500;
        int subtotal = getHoras() * costeHoras;
        if (arriendaAudifonos) {
            subtotal += 300;
        }
        return subtotal;
    }

    @Override
    public int aplicarCupon() {
        int subtotal =  calcularSubtotal();
        if (!isUsaCupon()) {
            return subtotal;
        }
        return subtotal - (subtotal * 20) / 100;
    }

    @Override
    public String getTipo() {
        return "PC gamer";
    }
}
