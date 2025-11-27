package ModuloFinanzas;

public class Egreso extends MovimientoFinanciero {

    private String categoria;

    public Egreso(double monto, String descripcion, String categoria, String fecha) {
        super(monto, descripcion, fecha);
        this.categoria = categoria;
    }

    public String getCategoria() { return categoria; }

    public void setCategoria(String nuevaCat) {
        if (nuevaCat != null && !nuevaCat.isEmpty()) {
            this.categoria = nuevaCat;
        }
    }

    public String getTipo() {
        return "Egreso";
    }

    public String toString() {
        String base = super.toString();
        return base + " (Tipo: " + getTipo() + " | Categoría: " + getCategoria() + ")";
    }
}