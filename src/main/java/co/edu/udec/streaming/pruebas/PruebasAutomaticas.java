package co.edu.udec.streaming.pruebas;

import co.edu.udec.streaming.graph.RutaMinima;
import co.edu.udec.streaming.model.ElementoCatalogo;
import co.edu.udec.streaming.service.CargadorDatos;
import co.edu.udec.streaming.service.SistemaStreaming;
import co.edu.udec.streaming.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class PruebasAutomaticas {
    private static int fallas = 0;
    private static int total = 0;

    public static void main(String[] args) {
        System.out.println("=== PRUEBAS DEL ÁRBOL (catálogo) ===");
        pruebasArbol();
        System.out.println("=== PRUEBAS DEL GRAFO (recomendaciones) ===");
        pruebasGrafo();
        System.out.println("=== PRUEBAS DE INTEGRACIÓN ===");
        pruebasIntegracion();
        System.out.println();
        System.out.println("Total: " + total + " pruebas, fallas: " + fallas);
        if (fallas > 0) {
            System.exit(1);
        }
    }

    private static SistemaStreaming nuevo() {
        SistemaStreaming s = new SistemaStreaming();
        CargadorDatos.cargar(s);
        return s;
    }

    private static void verificar(String id, String operacion, String esperado, String obtenido) {
        total++;
        boolean ok = esperado.equals(obtenido);
        if (!ok) {
            fallas++;
        }
        System.out.println(id + " | " + operacion + " | " + esperado + " | " + obtenido + " | " + (ok ? "OK" : "FALLA"));
    }

    private static String nombres(SistemaStreaming s, List<String> ids) {
        List<String> n = new ArrayList<>();
        ids.forEach(i -> n.add(s.etiqueta(i)));
        return String.join(" > ", n);
    }

    private static String ids(List<TreeNode<ElementoCatalogo>> nodos, int limite) {
        List<String> n = new ArrayList<>();
        for (int i = 0; i < Math.min(limite, nodos.size()); i++) {
            n.add(nodos.get(i).getId());
        }
        return String.join(",", n);
    }

    private static String intentar(Runnable r) {
        try {
            r.run();
            return "operación permitida";
        } catch (RuntimeException e) {
            return "rechazado: " + e.getMessage();
        }
    }

    // ----------------------------------------------------------------------- árbol
    private static void pruebasArbol() {
        SistemaStreaming s = nuevo();
        var t = s.getCatalogo();

        verificar("A01", "Cantidad de nodos del catálogo cargado", "31 nodos", t.tamano() + " nodos");
        verificar("A02", "Altura del catálogo completo", "altura 4", "altura " + t.altura());

        s.registrarContenido("COL-NOLAN", "CON-015", "Oppenheimer", 2023);
        verificar("A03", "Insertar contenido CON-015 bajo la Colección Christopher Nolan (nivel 3)",
                "nivel 4, padre COL-NOLAN",
                "nivel " + t.nivel("CON-015") + ", padre " + t.padre("CON-015").get().getId());
        s.registrarElemento("CAT-DOC", "GEN-HIS", "Historia");
        verificar("A04", "Insertar el género Historia bajo Documentales", "nivel 2, hijos 0",
                "nivel " + t.nivel("GEN-HIS") + ", hijos " + t.hijos("GEN-HIS").size());
        verificar("A05", "Buscar nodo existente CON-007", "El Caballero de la Noche",
                t.buscar("CON-007").map(n -> n.getData().getNombre()).orElse("no existe"));
        verificar("A06", "Buscar nodo inexistente CON-999", "no existe",
                t.buscar("CON-999").map(n -> n.getData().getNombre()).orElse("no existe"));
        verificar("A07", "Consultar hijos de la Colección Christopher Nolan", "4 hijos",
                t.hijos("COL-NOLAN").size() + " hijos");
        s.modificarNombre("CON-015", "Oppenheimer (versión extendida)");
        verificar("A08", "Modificar nombre de CON-015 sin perder su ubicación",
                "Oppenheimer (versión extendida), padre COL-NOLAN",
                t.buscar("CON-015").get().getData().getNombre() + ", padre " + t.padre("CON-015").get().getId());
        verificar("A09", "Eliminar COL-MATRIX que tiene 2 hijos (política: impedir)",
                "rechazado: El nodo 'COL-MATRIX' tiene 2 hijo(s); elimine primero sus hijos o use la eliminación en cascada.",
                intentar(() -> s.eliminarElemento("COL-MATRIX")));
        s.eliminarElemento("CON-015");
        verificar("A10", "Eliminar la hoja CON-015", "ya no existe, Nolan vuelve a 3 hijos",
                (t.buscar("CON-015").isEmpty() ? "ya no existe" : "sigue existiendo") + ", Nolan vuelve a "
                        + t.hijos("COL-NOLAN").size() + " hijos");
        verificar("A11", "Recorrido en preorden (primeros 6 nodos)",
                "STREAM,CAT-PEL,GEN-CF-PEL,COL-NOLAN,CON-001,CON-002", ids(t.preorden(), 6));
        verificar("A12", "Recorrido por niveles (primeros 7 nodos)",
                "STREAM,CAT-PEL,CAT-SER,CAT-DOC,GEN-CF-PEL,GEN-ACC,GEN-DRA", ids(t.porNiveles(), 7));
        verificar("A13", "Recorrido en postorden (primeros 5 nodos)",
                "CON-001,CON-002,CON-003,COL-NOLAN,CON-004", ids(t.postorden(), 5));
        verificar("A14", "Nivel de CAT-PEL, COL-NOLAN y CON-001", "1, 3, 4",
                t.nivel("CAT-PEL") + ", " + t.nivel("COL-NOLAN") + ", " + t.nivel("CON-001"));
        verificar("A15", "Altura de los subárboles CAT-DOC y GEN-ACC", "3, 2",
                t.altura("CAT-DOC") + ", " + t.altura("GEN-ACC"));
        verificar("A16", "Mover CON-001 a GEN-ACC (cambia de nivel)",
                "rechazado: Un contenido solo puede moverse dentro de un elemento de nivel Colección.",
                intentar(() -> s.moverElemento("CON-001", "GEN-ACC")));
        s.moverElemento("CON-003", "COL-MATRIX");
        verificar("A17", "Mover Tenet (CON-003) a la Saga Matrix (mismo nivel de padre)", "padre COL-MATRIX, nivel 4",
                "padre " + t.padre("CON-003").get().getId() + ", nivel " + t.nivel("CON-003"));
        verificar("A18", "Mover CAT-PEL dentro de su propio subárbol (COL-NOLAN)",
                "rechazado: No se puede mover un nodo dentro de su propio subárbol.",
                intentar(() -> t.mover("CAT-PEL", "COL-NOLAN")));
    }

    // ----------------------------------------------------------------------- grafo
    private static void pruebasGrafo() {
        SistemaStreaming s = nuevo();
        var g = s.getRed();

        verificar("G01", "Vértices y aristas de la red cargada", "13 vértices, 20 aristas",
                g.numeroVertices() + " vértices, " + g.numeroAristas() + " aristas");
        List<String> vec = new ArrayList<>();
        g.vecinos("CON-004").forEach(e -> vec.add(s.etiqueta(e.getDestination())));
        verificar("G02", "Vecinos de Matrix", "Inception, Matrix Reloaded, Black Mirror", String.join(", ", vec));
        verificar("G03", "Conexión directa Interstellar-Inception (existente)", "true",
                String.valueOf(g.existeConexion("CON-001", "CON-002")));
        verificar("G04", "Conexión directa Interstellar-Matrix (inexistente)", "false",
                String.valueOf(g.existeConexion("CON-001", "CON-004")));
        verificar("G05", "Grado de Inception y de Nuestro Planeta", "5, 1",
                g.gradoSalida("CON-002") + ", " + g.gradoSalida("CON-013"));

        Map<String, Integer> bfs = g.bfs("CON-004");
        List<String> bfsOrden = new ArrayList<>(bfs.keySet());
        verificar("G06", "BFS desde Matrix: orden de visita",
                "Matrix > Inception > Matrix Reloaded > Black Mirror > Interstellar > Tenet > El Caballero de la Noche > Batman Begins > Stranger Things > Breaking Bad > Better Call Saul",
                nombres(s, bfsOrden));
        verificar("G07", "BFS desde Matrix: niveles de Matrix, Inception, Tenet y Better Call Saul", "0, 1, 2, 3",
                bfs.get("CON-004") + ", " + bfs.get("CON-002") + ", " + bfs.get("CON-003") + ", " + bfs.get("CON-009"));
        List<String> dfs = g.dfs("CON-004");
        verificar("G08", "DFS desde Matrix: orden de visita",
                "Matrix > Inception > Interstellar > Tenet > El Caballero de la Noche > Batman Begins > Breaking Bad > Better Call Saul > Stranger Things > Black Mirror > Matrix Reloaded",
                nombres(s, dfs));
        verificar("G09", "BFS y DFS desde Matrix dan el mismo orden", "false", String.valueOf(bfsOrden.equals(dfs)));
        Optional<List<String>> saltos = g.caminoMenosSaltos("CON-004", "CON-009");
        verificar("G10", "Camino con menos saltos Matrix → Better Call Saul",
                "Matrix > Matrix Reloaded > Stranger Things > Better Call Saul (3 saltos)",
                saltos.map(c -> nombres(s, c) + " (" + (c.size() - 1) + " saltos)").orElse("sin camino"));
        Optional<RutaMinima<String>> dij = g.dijkstra("CON-004", "CON-009");
        verificar("G11", "Dijkstra Matrix → Better Call Saul (distancia mínima)",
                "Matrix > Black Mirror > Breaking Bad > Better Call Saul, costo 12",
                dij.map(r -> nombres(s, r.camino()) + ", costo " + (int) r.costo()).orElse("sin ruta"));
        Optional<RutaMinima<String>> dij2 = g.dijkstra("CON-007", "CON-011");
        verificar("G12", "Dijkstra El Caballero de la Noche → Black Mirror (hay rutas alternativas)",
                "El Caballero de la Noche > Inception > Interstellar > Stranger Things > Black Mirror, costo 11",
                dij2.map(r -> nombres(s, r.camino()) + ", costo " + (int) r.costo()).orElse("sin ruta"));
        verificar("G13", "Camino entre Interstellar y Planeta Tierra (componentes distintos)", "sin camino",
                g.caminoMenosSaltos("CON-001", "CON-012").map(c -> "hay camino").orElse("sin camino"));
        verificar("G14", "BFS desde Planeta Tierra solo alcanza su componente", "2 contenidos",
                g.bfs("CON-012").size() + " contenidos");

        s.crearRecomendacion("CON-002", "CON-009", 2);
        verificar("G15", "Crear conexión nueva Inception-Better Call Saul (distancia 2)", "true, aristas 21",
                g.existeConexion("CON-009", "CON-002") + ", aristas " + g.numeroAristas());
        verificar("G16", "Dijkstra Matrix → Better Call Saul tras la nueva conexión",
                "Matrix > Inception > Better Call Saul, costo 6",
                g.dijkstra("CON-004", "CON-009").map(r -> nombres(s, r.camino()) + ", costo " + (int) r.costo()).orElse("sin ruta"));
        s.modificarDistancia("CON-004", "CON-002", 9);
        verificar("G17", "Subir a 9 la distancia Matrix-Inception y recalcular la ruta a Better Call Saul (la conexión nueva con Inception sigue activa)",
                "Matrix > Inception > Better Call Saul, costo 11",
                g.dijkstra("CON-004", "CON-009").map(r -> nombres(s, r.camino()) + ", costo " + (int) r.costo()).orElse("sin ruta"));
        s.eliminarRecomendacion("CON-002", "CON-009");
        verificar("G18", "Eliminar la conexión Inception-Better Call Saul", "false, aristas 20",
                g.existeConexion("CON-002", "CON-009") + ", aristas " + g.numeroAristas());
        verificar("G19", "Crear una conexión que ya existe",
                "rechazado: La conexión ya existe.", intentar(() -> s.crearRecomendacion("CON-001", "CON-002", 2)));
        verificar("G20", "Crear conexión hacia un contenido que no está en la red (Cosmos)",
                "rechazado: El contenido 'CON-014' no está registrado en la red.",
                intentar(() -> s.crearRecomendacion("CON-001", "CON-014", 2)));
        int gradoBB = g.gradoSalida("CON-008");
        s.eliminarDeRed("CON-008");
        verificar("G21", "Quitar Breaking Bad (3 conexiones) de la red",
                "aristas 17, ninguna arista apunta a Breaking Bad",
                "aristas " + g.numeroAristas() + ", " + (g.existeConexion("CON-009", "CON-008") || g.existeConexion("CON-011", "CON-008")
                        ? "queda una arista colgante" : "ninguna arista apunta a Breaking Bad"));
        verificar("G22", "Grado que tenía Breaking Bad antes de salir", "3", String.valueOf(gradoBB));
    }

    // ----------------------------------------------------------------- integración
    private static void pruebasIntegracion() {
        SistemaStreaming s = nuevo();
        var g = s.getRed();

        verificar("I01", "Registrar en la red un elemento que no es contenido (CAT-PEL)",
                "rechazado: 'Películas' no es un contenido; solo películas, series o documentales entran a la red.",
                intentar(() -> s.registrarEnRed("CAT-PEL")));
        verificar("I02", "Registrar en la red un id que no existe en el catálogo (CON-777)",
                "rechazado: No existe el elemento 'CON-777' en el catálogo.",
                intentar(() -> s.registrarEnRed("CON-777")));
        s.registrarEnRed("CON-014");
        s.crearRecomendacion("CON-014", "CON-001", 3);
        verificar("I03", "Registrar Cosmos (hoja del árbol) en la red y conectarlo con Interstellar",
                "14 vértices, 21 aristas, Cosmos alcanza 12 contenidos con BFS",
                g.numeroVertices() + " vértices, " + g.numeroAristas() + " aristas, Cosmos alcanza "
                        + g.bfs("CON-014").size() + " contenidos con BFS");
        List<String> eliminados = s.eliminarEnCascada("COL-BATMAN");
        verificar("I04", "Eliminar en cascada la Trilogía del Caballero Oscuro (colección con 2 contenidos)",
                "3 nodos eliminados, 12 vértices, 16 aristas",
                eliminados.size() + " nodos eliminados, " + g.numeroVertices() + " vértices, " + g.numeroAristas() + " aristas");
        verificar("I05", "Los contenidos eliminados desaparecen del árbol y de la red",
                "árbol: no existe, red: false",
                "árbol: " + (s.getCatalogo().buscar("CON-006").isEmpty() ? "no existe" : "existe")
                        + ", red: " + g.existeVertice("CON-006"));
        s.eliminarElemento("CON-011");
        verificar("I06", "Eliminar la hoja Black Mirror del catálogo también la quita de la red",
                "red: false, 11 vértices",
                "red: " + g.existeVertice("CON-011") + ", " + g.numeroVertices() + " vértices");
    }
}
