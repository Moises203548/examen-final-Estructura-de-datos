package co.edu.udec.streaming.graph;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

/**
 * Grafo con lista de adyacencia (Map vértice -> lista de aristas), implementado a mano.
 * Puede ser dirigido o no dirigido; las aristas siempre llevan peso.
 */
public class Graph<T> {
    private final Map<T, List<Edge<T>>> adyacencias = new LinkedHashMap<>();
    private final boolean dirigido;

    public Graph(boolean dirigido) {
        this.dirigido = dirigido;
    }

    public boolean esDirigido() { return dirigido; }

    // ------------------------------------------------------------------ vértices
    public boolean agregarVertice(T v) {
        if (adyacencias.containsKey(v)) {
            return false;
        }
        adyacencias.put(v, new ArrayList<>());
        return true;
    }

    public boolean existeVertice(T v) {
        return adyacencias.containsKey(v);
    }

    /** Elimina el vértice y también toda arista que llegue a él o salga de él. */
    public boolean eliminarVertice(T v) {
        if (!adyacencias.containsKey(v)) {
            return false;
        }
        adyacencias.remove(v);
        for (List<Edge<T>> lista : adyacencias.values()) {
            lista.removeIf(e -> e.getDestination().equals(v));
        }
        return true;
    }

    public Set<T> vertices() {
        return Collections.unmodifiableSet(adyacencias.keySet());
    }

    public int numeroVertices() {
        return adyacencias.size();
    }


    public void agregarArista(T origen, T destino, double peso) {
        validarVertices(origen, destino);
        if (origen.equals(destino)) {
            throw new IllegalArgumentException("Un contenido no puede recomendarse a sí mismo.");
        }
        if (peso <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        }
        if (existeConexion(origen, destino)) {
            throw new IllegalStateException("La conexión ya existe.");
        }
        adyacencias.get(origen).add(new Edge<>(destino, peso));
        if (!dirigido) {
            adyacencias.get(destino).add(new Edge<>(origen, peso));
        }
    }

    public void eliminarArista(T origen, T destino) {
        validarVertices(origen, destino);
        if (!existeConexion(origen, destino)) {
            throw new IllegalStateException("No existe esa conexión.");
        }
        adyacencias.get(origen).removeIf(e -> e.getDestination().equals(destino));
        if (!dirigido) {
            adyacencias.get(destino).removeIf(e -> e.getDestination().equals(origen));
        }
    }

    public void modificarPeso(T origen, T destino, double nuevoPeso) {
        validarVertices(origen, destino);
        if (nuevoPeso <= 0) {
            throw new IllegalArgumentException("El peso debe ser mayor que cero.");
        }
        if (!existeConexion(origen, destino)) {
            throw new IllegalStateException("No existe esa conexión.");
        }
        reemplazarPeso(origen, destino, nuevoPeso);
        if (!dirigido) {
            reemplazarPeso(destino, origen, nuevoPeso);
        }
    }

    private void reemplazarPeso(T origen, T destino, double peso) {
        List<Edge<T>> lista = adyacencias.get(origen);
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getDestination().equals(destino)) {
                lista.set(i, new Edge<>(destino, peso));
                return;
            }
        }
    }

    public int numeroAristas() {
        int total = 0;
        for (List<Edge<T>> lista : adyacencias.values()) {
            total += lista.size();
        }
        return dirigido ? total : total / 2;
    }



    public List<Edge<T>> vecinos(T v) {
        validarVertice(v);
        return Collections.unmodifiableList(adyacencias.get(v));
    }

    public boolean existeConexion(T origen, T destino) {
        if (!existeVertice(origen) || !existeVertice(destino)) {
            return false;
        }
        for (Edge<T> e : adyacencias.get(origen)) {
            if (e.getDestination().equals(destino)) {
                return true;
            }
        }
        return false;
    }

    public Optional<Double> pesoDe(T origen, T destino) {
        if (!existeVertice(origen)) {
            return Optional.empty();
        }
        for (Edge<T> e : adyacencias.get(origen)) {
            if (e.getDestination().equals(destino)) {
                return Optional.of(e.getWeight());
            }
        }
        return Optional.empty();
    }

    /** Grado (no dirigido) o grado de salida (dirigido). */
    public int gradoSalida(T v) {
        validarVertice(v);
        return adyacencias.get(v).size();
    }

    /** En un grafo dirigido cuenta las aristas que llegan a v; en uno no dirigido equivale al grado. */
    public int gradoEntrada(T v) {
        validarVertice(v);
        if (!dirigido) {
            return adyacencias.get(v).size();
        }
        int total = 0;
        for (List<Edge<T>> lista : adyacencias.values()) {
            for (Edge<T> e : lista) {
                if (e.getDestination().equals(v)) {
                    total++;
                }
            }
        }
        return total;
    }

    // ----------------------------------------------------------------------- BFS

    public Map<T, Integer> bfs(T inicio) {
        validarVertice(inicio);
        Map<T, Integer> niveles = new LinkedHashMap<>();
        Queue<T> cola = new ArrayDeque<>();
        niveles.put(inicio, 0);
        cola.add(inicio);
        while (!cola.isEmpty()) {
            T actual = cola.poll();
            for (Edge<T> e : adyacencias.get(actual)) {
                T vecino = e.getDestination();
                if (!niveles.containsKey(vecino)) {
                    niveles.put(vecino, niveles.get(actual) + 1);
                    cola.add(vecino);
                }
            }
        }
        return niveles;
    }

    // ----------------------------------------------------------------------- DFS

    public List<T> dfs(T inicio) {
        validarVertice(inicio);
        List<T> orden = new ArrayList<>();
        dfsRec(inicio, new HashSet<>(), orden);
        return orden;
    }

    private void dfsRec(T actual, Set<T> visitados, List<T> orden) {
        visitados.add(actual);
        orden.add(actual);
        for (Edge<T> e : adyacencias.get(actual)) {
            if (!visitados.contains(e.getDestination())) {
                dfsRec(e.getDestination(), visitados, orden);
            }
        }
    }

    // ---------------------------------------------------------- camino con menos saltos
    /** BFS con registro del predecesor: reconstruye el camino con menor cantidad de conexiones. */
    public Optional<List<T>> caminoMenosSaltos(T origen, T destino) {
        validarVertices(origen, destino);
        Map<T, T> predecesor = new HashMap<>();
        Set<T> visitados = new LinkedHashSet<>();
        Queue<T> cola = new ArrayDeque<>();
        visitados.add(origen);
        cola.add(origen);
        while (!cola.isEmpty()) {
            T actual = cola.poll();
            if (actual.equals(destino)) {
                break;
            }
            for (Edge<T> e : adyacencias.get(actual)) {
                T vecino = e.getDestination();
                if (visitados.add(vecino)) {
                    predecesor.put(vecino, actual);
                    cola.add(vecino);
                }
            }
        }
        if (!visitados.contains(destino)) {
            return Optional.empty();
        }
        return Optional.of(reconstruir(predecesor, origen, destino));
    }

    // ------------------------------------------------------------------ Dijkstra

    public Optional<RutaMinima<T>> dijkstra(T origen, T destino) {
        validarVertices(origen, destino);
        Map<T, Double> distancia = new HashMap<>();
        Map<T, T> predecesor = new HashMap<>();
        Set<T> definitivos = new HashSet<>();
        PriorityQueue<Map.Entry<T, Double>> cola =
                new PriorityQueue<>(Map.Entry.comparingByValue());
        distancia.put(origen, 0.0);
        cola.add(Map.entry(origen, 0.0));
        while (!cola.isEmpty()) {
            T actual = cola.poll().getKey();
            if (!definitivos.add(actual)) {
                continue; // entrada vieja de la cola
            }
            if (actual.equals(destino)) {
                break;
            }
            for (Edge<T> e : adyacencias.get(actual)) {
                T vecino = e.getDestination();
                double nueva = distancia.get(actual) + e.getWeight();
                if (!definitivos.contains(vecino) && nueva < distancia.getOrDefault(vecino, Double.MAX_VALUE)) {
                    distancia.put(vecino, nueva);
                    predecesor.put(vecino, actual);
                    cola.add(Map.entry(vecino, nueva));
                }
            }
        }
        if (!distancia.containsKey(destino)) {
            return Optional.empty();
        }
        return Optional.of(new RutaMinima<>(reconstruir(predecesor, origen, destino), distancia.get(destino)));
    }

    private List<T> reconstruir(Map<T, T> predecesor, T origen, T destino) {
        Deque<T> pila = new ArrayDeque<>();
        T actual = destino;
        pila.push(actual);
        while (!actual.equals(origen)) {
            actual = predecesor.get(actual);
            pila.push(actual);
        }
        return new ArrayList<>(pila);
    }

    // ---------------------------------------------------------------- validación
    private void validarVertice(T v) {
        if (!existeVertice(v)) {
            throw new IllegalArgumentException("El contenido '" + v + "' no está registrado en la red.");
        }
    }

    private void validarVertices(T a, T b) {
        validarVertice(a);
        validarVertice(b);
    }
}
