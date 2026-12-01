package co.edu.udec.streaming.service;

/** Datos de prueba: 31 nodos en el catálogo (altura 4) y una red de 13 contenidos con 20 recomendaciones. */
public final class CargadorDatos {
    private CargadorDatos() { }

    public static void cargar(SistemaStreaming s) {
        // ---- Categorías (nivel 1)
        s.registrarElemento("STREAM", "CAT-PEL", "Películas");
        s.registrarElemento("STREAM", "CAT-SER", "Series");
        s.registrarElemento("STREAM", "CAT-DOC", "Documentales");
        // ---- Géneros (nivel 2)
        s.registrarElemento("CAT-PEL", "GEN-CF-PEL", "Ciencia Ficción");
        s.registrarElemento("CAT-PEL", "GEN-ACC", "Acción");
        s.registrarElemento("CAT-SER", "GEN-DRA", "Drama");
        s.registrarElemento("CAT-SER", "GEN-CF-SER", "Ciencia Ficción y Misterio");
        s.registrarElemento("CAT-DOC", "GEN-NAT", "Naturaleza");
        s.registrarElemento("CAT-DOC", "GEN-CIE", "Ciencia");
        // ---- Colecciones (nivel 3)
        s.registrarElemento("GEN-CF-PEL", "COL-NOLAN", "Colección Christopher Nolan");
        s.registrarElemento("GEN-CF-PEL", "COL-MATRIX", "Saga Matrix");
        s.registrarElemento("GEN-ACC", "COL-BATMAN", "Trilogía del Caballero Oscuro");
        s.registrarElemento("GEN-DRA", "COL-BB", "Universo Breaking Bad");
        s.registrarElemento("GEN-CF-SER", "COL-MUNDOS", "Mundos Inquietantes");
        s.registrarElemento("GEN-NAT", "COL-PLANETA", "Planeta Tierra");
        s.registrarElemento("GEN-CIE", "COL-UNIVERSO", "Universo y Cosmos");
        // ---- Contenidos (nivel 4)
        s.registrarContenido("COL-NOLAN", "CON-001", "Interstellar", 2014);
        s.registrarContenido("COL-NOLAN", "CON-002", "Inception", 2010);
        s.registrarContenido("COL-NOLAN", "CON-003", "Tenet", 2020);
        s.registrarContenido("COL-MATRIX", "CON-004", "Matrix", 1999);
        s.registrarContenido("COL-MATRIX", "CON-005", "Matrix Reloaded", 2003);
        s.registrarContenido("COL-BATMAN", "CON-006", "Batman Begins", 2005);
        s.registrarContenido("COL-BATMAN", "CON-007", "El Caballero de la Noche", 2008);
        s.registrarContenido("COL-BB", "CON-008", "Breaking Bad", 2008);
        s.registrarContenido("COL-BB", "CON-009", "Better Call Saul", 2015);
        s.registrarContenido("COL-MUNDOS", "CON-010", "Stranger Things", 2016);
        s.registrarContenido("COL-MUNDOS", "CON-011", "Black Mirror", 2011);
        s.registrarContenido("COL-PLANETA", "CON-012", "Planeta Tierra", 2006);
        s.registrarContenido("COL-PLANETA", "CON-013", "Nuestro Planeta", 2019);
        s.registrarContenido("COL-UNIVERSO", "CON-014", "Cosmos", 2014);

        // ---- Red de recomendaciones: se registran 13 contenidos (Cosmos queda fuera a propósito)
        for (int i = 1; i <= 13; i++) {
            s.registrarEnRed(String.format("CON-%03d", i));
        }
        // distancia de similitud: 1 = casi idénticos ... 10 = muy distintos
        s.crearRecomendacion("CON-001", "CON-002", 2);
        s.crearRecomendacion("CON-001", "CON-003", 3);
        s.crearRecomendacion("CON-002", "CON-003", 2);
        s.crearRecomendacion("CON-002", "CON-004", 4);
        s.crearRecomendacion("CON-004", "CON-005", 1);
        s.crearRecomendacion("CON-004", "CON-011", 5);
        s.crearRecomendacion("CON-005", "CON-011", 6);
        s.crearRecomendacion("CON-006", "CON-007", 1);
        s.crearRecomendacion("CON-007", "CON-002", 3);
        s.crearRecomendacion("CON-006", "CON-002", 4);
        s.crearRecomendacion("CON-007", "CON-008", 7);
        s.crearRecomendacion("CON-008", "CON-009", 1);
        s.crearRecomendacion("CON-008", "CON-011", 6);
        s.crearRecomendacion("CON-009", "CON-010", 8);
        s.crearRecomendacion("CON-010", "CON-011", 2);
        s.crearRecomendacion("CON-010", "CON-001", 4);
        s.crearRecomendacion("CON-003", "CON-007", 5);
        s.crearRecomendacion("CON-005", "CON-010", 4);
        s.crearRecomendacion("CON-011", "CON-001", 7);
        s.crearRecomendacion("CON-012", "CON-013", 2);
    }
}
