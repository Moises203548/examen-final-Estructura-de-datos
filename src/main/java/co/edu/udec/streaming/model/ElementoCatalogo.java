package co.edu.udec.streaming.model;


public class ElementoCatalogo {
    private String nombre;
    private final NivelCatalogo nivel;
    private final Contenido contenido; // solo para nivel CONTENIDO

    public ElementoCatalogo(String nombre, NivelCatalogo nivel) {
        this.nombre = nombre;
        this.nivel = nivel;
        this.contenido = null;
    }

    public ElementoCatalogo(Contenido contenido) {
        this.nombre = contenido.getTitulo();
        this.nivel = NivelCatalogo.CONTENIDO;
        this.contenido = contenido;
    }

    public String getNombre() { return nombre; }

    public void setNombre(String nombre) {
        this.nombre = nombre;
        if (contenido != null) {
            contenido.setTitulo(nombre);
        }
    }

    public NivelCatalogo getNivel() { return nivel; }
    public Contenido getContenido() { return contenido; }

    @Override
    public String toString() {
        return nombre + " [" + nivel.getEtiqueta() + "]";
    }
}
