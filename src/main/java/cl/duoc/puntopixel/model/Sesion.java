package cl.duoc.puntopixel.model;

public abstract class Sesion {

    private enum Estado {
        REGISTRADA,
        EN_USO,
        FINALIZADA
    }

    private final String codigo;
    private int horas;
    private boolean usaCupon;
    private Estado estado;

    protected Sesion(String codigo, int horas, boolean usaCupon) {
        this.codigo = validacionCodigo(codigo);
        this.horas = horas;
        this.usaCupon = usaCupon;
        this.estado = Estado.REGISTRADA;
    }

    private String validacionCodigo(String codigo) throws IllegalArgumentException {
        if (codigo == null || !codigo.toUpperCase().matches("^SES-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener el formato SES-####.");
        }
        return codigo.trim().toUpperCase();
    }

    public String getCodigo() {
        return codigo;
    }

    public int getHoras() {
        return horas;
    }

    public void setHoras(int horas) {
        if (horas < 0 || horas > 6) {
            throw new IllegalArgumentException("Las horas deben estar entre 1 y 6");
        }
        this.horas = horas;
    }

    public boolean isUsaCupon() {
        return usaCupon;
    }

    public void setUsaCupon(boolean usaCupon) {
        this.usaCupon = usaCupon;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado no puede ser nulo");
        }
        this.estado = estado;
    }

    public abstract int calcularSubtotal();
    public abstract String getTipo();

    @Override
    public String toString() {
        return codigo + " | " + getTipo() + " | " + estado + " | " + horas + " h";
    }
}
