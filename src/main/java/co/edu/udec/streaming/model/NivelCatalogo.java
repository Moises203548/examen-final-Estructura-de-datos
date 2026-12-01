package co.edu.udec.streaming.model;

public enum NivelCatalogo {
    CATALOGO("Catálogo"),
    CATEGORIA("Categoría"),
    GENERO("Género"),
    COLECCION("Colección"),
    CONTENIDO("Contenido");

    private final String etiqueta;

    NivelCatalogo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public NivelCatalogo siguiente() {
        int i = ordinal() + 1;
        return i < values().length ? values()[i] : null;
    }
}
