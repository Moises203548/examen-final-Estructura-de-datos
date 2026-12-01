package co.edu.udec.streaming.model;

public class Contenido {
    private final String id;
    private String titulo;
    private int anio;

    public Contenido(String id, String titulo, int anio) {
        this.id = id;
        this.titulo = titulo;
        this.anio = anio;
    }

    public String getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    @Override
    public String toString() {
        return titulo + " (" + anio + ")";
    }
}
