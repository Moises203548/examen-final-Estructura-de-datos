package co.edu.udec.streaming.ui;

import co.edu.udec.streaming.graph.Edge;
import co.edu.udec.streaming.graph.RutaMinima;
import co.edu.udec.streaming.model.ElementoCatalogo;
import co.edu.udec.streaming.service.SistemaStreaming;
import co.edu.udec.streaming.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

/** Interacción con el usuario: menú de consola con lenguaje propio de la plataforma de streaming. */
public class MenuConsola {
    private final SistemaStreaming sistema;
    private final Scanner scanner = new Scanner(System.in);

    public MenuConsola(SistemaStreaming sistema) {
        this.sistema = sistema;
    }

    public void iniciar() {
        int opcion;
        do {
            mostrarMenu();
            opcion = leerEntero("Seleccione una opción: ");
            try {
                ejecutar(opcion);
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("  ✘ " + e.getMessage());
            }
        } while (opcion != 0);
        System.out.println("Hasta pronto.");
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("========== PLATAFORMA DE STREAMING ==========");
        System.out.println("--- CATÁLOGO (árbol) ---");
        System.out.println(" 1. Registrar categoría, género o colección");
        System.out.println(" 2. Registrar película, serie o documental");
        System.out.println(" 3. Mostrar catálogo jerárquico");
        System.out.println(" 4. Buscar elemento del catálogo");
        System.out.println(" 5. Mostrar recorrido del catálogo");
        System.out.println(" 6. Consultar nivel y altura");
        System.out.println(" 7. Consultar hijos y padre de un elemento");
        System.out.println(" 8. Modificar nombre de un elemento");
        System.out.println(" 9. Mover elemento a otra ubicación del catálogo");
        System.out.println("10. Eliminar elemento del catálogo");
        System.out.println("--- RECOMENDACIONES (grafo) ---");
        System.out.println("11. Agregar contenido a la red de recomendaciones");
        System.out.println("12. Crear recomendación entre dos contenidos");
        System.out.println("13. Eliminar recomendación");
        System.out.println("14. Modificar distancia de similitud");
        System.out.println("15. Mostrar recomendaciones de un contenido");
        System.out.println("16. Verificar recomendación directa");
        System.out.println("17. Quitar contenido de la red de recomendaciones");
        System.out.println("18. Ejecutar BFS (recomendaciones por niveles)");
        System.out.println("19. Ejecutar DFS (cadena de recomendaciones en profundidad)");
        System.out.println("20. Buscar cadena de recomendaciones con menos saltos");
        System.out.println("21. Buscar ruta de recomendación más afín (Dijkstra)");
        System.out.println("22. Mostrar información completa del sistema");
        System.out.println(" 0. Salir");
    }

    private void ejecutar(int opcion) {
        switch (opcion) {
            case 1 -> registrarElemento();
            case 2 -> registrarContenido();
            case 3 -> System.out.print(sistema.getCatalogo().representacion(this::etiquetaNodo));
            case 4 -> buscarElemento();
            case 5 -> mostrarRecorrido();
            case 6 -> consultarNivelAltura();
            case 7 -> consultarHijosPadre();
            case 8 -> modificarNombre();
            case 9 -> moverElemento();
            case 10 -> eliminarElemento();
            case 11 -> agregarARed();
            case 12 -> crearRecomendacion();
            case 13 -> eliminarRecomendacion();
            case 14 -> modificarDistancia();
            case 15 -> mostrarRecomendaciones();
            case 16 -> verificarRecomendacion();
            case 17 -> quitarDeRed();
            case 18 -> ejecutarBfs();
            case 19 -> ejecutarDfs();
            case 20 -> buscarMenosSaltos();
            case 21 -> buscarMasAfin();
            case 22 -> mostrarInformacionCompleta();
            case 0 -> { }
            default -> System.out.println("  Opción no válida.");
        }
    }

    // =================================================================== catálogo
    private void registrarElemento() {
        String padre = sistema.resolverId(leerTexto("Id o nombre del elemento padre: "));
        String id = leerTexto("Id nuevo (ej. GEN-TER): ");
        String nombre = leerTexto("Nombre: ");
        TreeNode<ElementoCatalogo> n = sistema.registrarElemento(padre, id, nombre);
        System.out.println("  ✔ " + n.getData() + " registrado en el nivel " + sistema.getCatalogo().nivel(id)
                + " bajo '" + sistema.etiqueta(padre) + "'.");
    }

    private void registrarContenido() {
        String coleccion = sistema.resolverId(leerTexto("Id o nombre de la colección: "));
        String id = leerTexto("Id nuevo del contenido (ej. CON-015): ");
        String titulo = leerTexto("Título: ");
        int anio = leerEntero("Año de estreno: ");
        sistema.registrarContenido(coleccion, id, titulo, anio);
        System.out.println("  ✔ '" + titulo + "' registrado en la colección '" + sistema.etiqueta(coleccion)
                + "' (nivel " + sistema.getCatalogo().nivel(id) + ").");
    }

    private void buscarElemento() {
        String entrada = leerTexto("Id del elemento a buscar: ");
        Optional<TreeNode<ElementoCatalogo>> nodo = sistema.getCatalogo().buscar(entrada);
        if (nodo.isEmpty()) {
            System.out.println("  El elemento '" + entrada + "' NO existe en el catálogo.");
            return;
        }
        TreeNode<ElementoCatalogo> n = nodo.get();
        System.out.println("  Encontrado: " + n.getData() + " | id=" + n.getId()
                + " | nivel=" + sistema.getCatalogo().nivel(n.getId())
                + " | padre=" + n.getParent().getData().getNombre());
        if (n.getData().getContenido() != null) {
            System.out.println("  Año de estreno: " + n.getData().getContenido().getAnio()
                    + " | en la red: " + (sistema.getRed().existeVertice(n.getId()) ? "sí" : "no"));
        }
    }

    private void mostrarRecorrido() {
        System.out.println("  1. Preorden (profundidad: padre antes que hijos)");
        System.out.println("  2. Postorden (profundidad: hijos antes que padre)");
        System.out.println("  3. Por niveles (usa cola)");
        int tipo = leerEntero("  Tipo de recorrido: ");
        List<TreeNode<ElementoCatalogo>> recorrido = switch (tipo) {
            case 1 -> sistema.getCatalogo().preorden();
            case 2 -> sistema.getCatalogo().postorden();
            case 3 -> sistema.getCatalogo().porNiveles();
            default -> throw new IllegalArgumentException("Tipo de recorrido no válido.");
        };
        int i = 1;
        for (TreeNode<ElementoCatalogo> n : recorrido) {
            System.out.printf("  %2d. [nivel %d] %s%n", i++, sistema.getCatalogo().nivel(n.getId()), n.getData());
        }
    }

    private void consultarNivelAltura() {
        String id = sistema.resolverId(leerTexto("Id o nombre del elemento: "));
        System.out.println("  '" + sistema.etiqueta(id) + "' está en el nivel " + sistema.getCatalogo().nivel(id)
                + " y la altura de su subárbol es " + sistema.getCatalogo().altura(id) + ".");
        System.out.println("  Altura del catálogo completo: " + sistema.getCatalogo().altura()
                + " | total de nodos: " + sistema.getCatalogo().tamano());
    }

    private void consultarHijosPadre() {
        String id = sistema.resolverId(leerTexto("Id o nombre del elemento: "));
        Optional<TreeNode<ElementoCatalogo>> padre = sistema.getCatalogo().padre(id);
        System.out.println("  Padre: " + (padre.isPresent() ? padre.get().getData() : "ninguno (es la raíz)"));
        List<TreeNode<ElementoCatalogo>> hijos = sistema.getCatalogo().hijos(id);
        if (hijos.isEmpty()) {
            System.out.println("  Hijos: ninguno (es una hoja).");
        } else {
            System.out.println("  Hijos directos (" + hijos.size() + "):");
            for (TreeNode<ElementoCatalogo> h : hijos) {
                System.out.println("   - " + h.getData() + " [" + h.getId() + "]");
            }
        }
    }

    private void modificarNombre() {
        String id = sistema.resolverId(leerTexto("Id o nombre del elemento: "));
        String anterior = sistema.etiqueta(id);
        sistema.modificarNombre(id, leerTexto("Nuevo nombre: "));
        System.out.println("  ✔ '" + anterior + "' ahora se llama '" + sistema.etiqueta(id) + "'. Sus relaciones no cambian.");
    }

    private void moverElemento() {
        String id = sistema.resolverId(leerTexto("Elemento a mover: "));
        String destino = sistema.resolverId(leerTexto("Nuevo padre: "));
        sistema.moverElemento(id, destino);
        System.out.println("  ✔ '" + sistema.etiqueta(id) + "' ahora está bajo '" + sistema.etiqueta(destino)
                + "' (nivel " + sistema.getCatalogo().nivel(id) + ").");
    }

    private void eliminarElemento() {
        String id = sistema.resolverId(leerTexto("Elemento a eliminar: "));
        String nombre = sistema.etiqueta(id);
        if (!sistema.getCatalogo().hijos(id).isEmpty()) {
            int cuantos = sistema.getCatalogo().preorden(sistema.getCatalogo().buscar(id).get()).size() - 1;
            System.out.println("  '" + nombre + "' contiene " + cuantos + " elemento(s) descendiente(s).");
            String r = leerTexto("  ¿Eliminar también todo su contenido? (s/n): ");
            if (!r.equalsIgnoreCase("s")) {
                System.out.println("  Eliminación cancelada: no se borran elementos con hijos sin confirmación.");
                return;
            }
            List<String> eliminados = sistema.eliminarEnCascada(id);
            System.out.println("  ✔ Se eliminaron " + eliminados.size() + " elemento(s): " + eliminados);
            System.out.println("  Los contenidos eliminados también salieron de la red de recomendaciones.");
            return;
        }
        boolean estabaEnRed = sistema.getRed().existeVertice(id);
        sistema.eliminarElemento(id);
        System.out.println("  ✔ '" + nombre + "' eliminado del catálogo"
                + (estabaEnRed ? " y de la red de recomendaciones." : "."));
    }

    // ==================================================================== grafo
    private void agregarARed() {
        String id = sistema.resolverId(leerTexto("Id o título del contenido: "));
        sistema.registrarEnRed(id);
        System.out.println("  ✔ '" + sistema.etiqueta(id) + "' ya participa en la red de recomendaciones.");
    }

    private void crearRecomendacion() {
        String a = sistema.resolverId(leerTexto("Primer contenido: "));
        String b = sistema.resolverId(leerTexto("Segundo contenido: "));
        double peso = leerDecimal("Distancia de similitud (1 = muy parecidos, 10 = muy distintos): ");
        sistema.crearRecomendacion(a, b, peso);
        System.out.println("  ✔ Recomendación creada: " + sistema.etiqueta(a) + " ↔ " + sistema.etiqueta(b)
                + " (distancia " + formato(peso) + ").");
    }

    private void eliminarRecomendacion() {
        String a = sistema.resolverId(leerTexto("Primer contenido: "));
        String b = sistema.resolverId(leerTexto("Segundo contenido: "));
        sistema.eliminarRecomendacion(a, b);
        System.out.println("  ✔ Recomendación eliminada entre " + sistema.etiqueta(a) + " y " + sistema.etiqueta(b) + ".");
    }

    private void modificarDistancia() {
        String a = sistema.resolverId(leerTexto("Primer contenido: "));
        String b = sistema.resolverId(leerTexto("Segundo contenido: "));
        double peso = leerDecimal("Nueva distancia de similitud: ");
        sistema.modificarDistancia(a, b, peso);
        System.out.println("  ✔ Nueva distancia entre " + sistema.etiqueta(a) + " y " + sistema.etiqueta(b)
                + ": " + formato(peso));
    }

    private void mostrarRecomendaciones() {
        String id = sistema.resolverId(leerTexto("Id o título del contenido: "));
        List<Edge<String>> vecinos = sistema.getRed().vecinos(id);
        System.out.println("  Recomendaciones de '" + sistema.etiqueta(id) + "' (grado "
                + sistema.getRed().gradoSalida(id) + "):");
        if (vecinos.isEmpty()) {
            System.out.println("   (sin recomendaciones)");
        }
        for (Edge<String> e : vecinos) {
            System.out.println("   - " + sistema.etiqueta(e.getDestination()) + " (distancia " + formato(e.getWeight()) + ")");
        }
    }

    private void verificarRecomendacion() {
        String a = sistema.resolverId(leerTexto("Primer contenido: "));
        String b = sistema.resolverId(leerTexto("Segundo contenido: "));
        boolean existe = sistema.getRed().existeConexion(a, b);
        System.out.println("  " + sistema.etiqueta(a) + " y " + sistema.etiqueta(b)
                + (existe ? " SÍ se recomiendan directamente (distancia "
                + formato(sistema.getRed().pesoDe(a, b).get()) + ")." : " NO tienen recomendación directa."));
    }

    private void quitarDeRed() {
        String id = sistema.resolverId(leerTexto("Id o título del contenido: "));
        int grado = sistema.getRed().existeVertice(id) ? sistema.getRed().gradoSalida(id) : 0;
        sistema.eliminarDeRed(id);
        System.out.println("  ✔ '" + sistema.etiqueta(id) + "' salió de la red; se eliminaron sus " + grado
                + " recomendación(es). Sigue existiendo en el catálogo.");
    }

    private void ejecutarBfs() {
        String inicio = sistema.resolverId(leerTexto("Contenido de inicio: "));
        Map<String, Integer> niveles = sistema.getRed().bfs(inicio);
        System.out.println("  BFS desde '" + sistema.etiqueta(inicio) + "':");
        int max = niveles.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (int nivel = 0; nivel <= max; nivel++) {
            List<String> nombres = new ArrayList<>();
            for (Map.Entry<String, Integer> e : niveles.entrySet()) {
                if (e.getValue() == nivel) {
                    nombres.add(sistema.etiqueta(e.getKey()));
                }
            }
            System.out.println("   Nivel " + nivel + ": " + String.join(", ", nombres));
        }
        List<String> orden = new ArrayList<>();
        niveles.keySet().forEach(k -> orden.add(sistema.etiqueta(k)));
        System.out.println("  Orden de visita: " + String.join(" → ", orden));
        System.out.println("  Contenidos alcanzados: " + niveles.size() + " de " + sistema.getRed().numeroVertices());
    }

    private void ejecutarDfs() {
        String inicio = sistema.resolverId(leerTexto("Contenido de inicio: "));
        List<String> orden = new ArrayList<>();
        sistema.getRed().dfs(inicio).forEach(k -> orden.add(sistema.etiqueta(k)));
        System.out.println("  DFS desde '" + sistema.etiqueta(inicio) + "':");
        System.out.println("  Orden de visita: " + String.join(" → ", orden));
        System.out.println("  Contenidos alcanzados: " + orden.size() + " de " + sistema.getRed().numeroVertices());
    }

    private void buscarMenosSaltos() {
        String a = sistema.resolverId(leerTexto("Contenido de origen: "));
        String b = sistema.resolverId(leerTexto("Contenido de destino: "));
        Optional<List<String>> camino = sistema.getRed().caminoMenosSaltos(a, b);
        if (camino.isEmpty()) {
            System.out.println("  No existe ninguna cadena de recomendaciones entre " + sistema.etiqueta(a)
                    + " y " + sistema.etiqueta(b) + ".");
            return;
        }
        System.out.println("  Cadena con menos saltos (" + (camino.get().size() - 1) + "): " + describir(camino.get()));
    }

    private void buscarMasAfin() {
        String a = sistema.resolverId(leerTexto("Contenido de origen: "));
        String b = sistema.resolverId(leerTexto("Contenido de destino: "));
        Optional<RutaMinima<String>> ruta = sistema.getRed().dijkstra(a, b);
        if (ruta.isEmpty()) {
            System.out.println("  No existe ruta de recomendación entre " + sistema.etiqueta(a)
                    + " y " + sistema.etiqueta(b) + ".");
            return;
        }
        System.out.println("  Ruta más afín (distancia total " + formato(ruta.get().costo()) + "): "
                + describir(ruta.get().camino()));
    }

    private void mostrarInformacionCompleta() {
        System.out.println("---- CATÁLOGO ----");
        System.out.print(sistema.getCatalogo().representacion(this::etiquetaNodo));
        System.out.println("Nodos: " + sistema.getCatalogo().tamano() + " | Altura: " + sistema.getCatalogo().altura());
        System.out.println("---- RED DE RECOMENDACIONES (lista de adyacencia) ----");
        for (String v : sistema.getRed().vertices()) {
            List<String> partes = new ArrayList<>();
            for (Edge<String> e : sistema.getRed().vecinos(v)) {
                partes.add(sistema.etiqueta(e.getDestination()) + "(" + formato(e.getWeight()) + ")");
            }
            System.out.println(" " + sistema.etiqueta(v) + " [" + v + "] → " + (partes.isEmpty() ? "-" : String.join(", ", partes)));
        }
        System.out.println("Contenidos en la red: " + sistema.getRed().numeroVertices()
                + " | Recomendaciones: " + sistema.getRed().numeroAristas());
        List<String> fuera = new ArrayList<>();
        for (TreeNode<ElementoCatalogo> c : sistema.contenidosDelCatalogo()) {
            if (!sistema.getRed().existeVertice(c.getId())) {
                fuera.add(c.getData().getNombre());
            }
        }
        System.out.println("Contenidos del catálogo que aún no están en la red: " + (fuera.isEmpty() ? "ninguno" : fuera));
    }

    // =================================================================== apoyo
    private String etiquetaNodo(ElementoCatalogo e) {
        return e.getNombre() + (e.getContenido() != null ? " (" + e.getContenido().getAnio() + ")" : "")
                + " [" + e.getNivel().getEtiqueta() + "]";
    }

    private String describir(List<String> ids) {
        List<String> nombres = new ArrayList<>();
        ids.forEach(i -> nombres.add(sistema.etiqueta(i)));
        return String.join(" → ", nombres);
    }

    private String formato(double d) {
        return d == Math.floor(d) ? String.valueOf((int) d) : String.valueOf(d);
    }

    private String leerTexto(String mensaje) {
        System.out.print(mensaje);
        return scanner.nextLine().trim();
    }

    private int leerEntero(String mensaje) {
        while (true) {
            try {
                return Integer.parseInt(leerTexto(mensaje));
            } catch (NumberFormatException e) {
                System.out.println("  Ingrese un número entero válido.");
            }
        }
    }

    private double leerDecimal(String mensaje) {
        while (true) {
            try {
                return Double.parseDouble(leerTexto(mensaje).replace(',', '.'));
            } catch (NumberFormatException e) {
                System.out.println("  Ingrese un número válido.");
            }
        }
    }
}
