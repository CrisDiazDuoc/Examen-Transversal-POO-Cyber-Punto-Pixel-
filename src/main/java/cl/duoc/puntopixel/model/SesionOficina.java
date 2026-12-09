package cl.duoc.puntopixel.model;

public class SesionOficina extends Sesion implements Promocionable {

    private int paginasBlancoNegro;
    private int paginasColor;

    public SesionOficina(String codigo, int horas, boolean usaCupon, int paginasBlancoNegro, int paginasColor) {
        super(codigo, horas, usaCupon);
        setPaginasBlancoNegro(paginasBlancoNegro);
        setPaginasColor(paginasColor);
    }

    public int getPaginasBlancoNegro() {
        return paginasBlancoNegro;
    }

    public void setPaginasBlancoNegro(int paginasBlancoNegro) {
        if (paginasBlancoNegro < 0 || paginasBlancoNegro > 100) {
            throw new IllegalArgumentException("Las páginas en blanco y negro deben estar entre 0 y 100.");
        }
        this.paginasBlancoNegro = paginasBlancoNegro;
    }

    public int getPaginasColor() {
        return paginasColor;
    }

    public void setPaginasColor(int paginasColor) {
        if (paginasColor < 0 || paginasColor > 50) {
            throw new IllegalArgumentException("Las páginas a color deben estar entre 0 y 50.");
        }
        this.paginasColor = paginasColor;
    }

    @Override
    public int calcularSubtotal() {
        return (getHoras() * 1000 + (paginasBlancoNegro * 100) + (getPaginasColor() * 300));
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
        return "Pc de oficina";
    }
}
