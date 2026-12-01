package co.edu.udec.streaming.service;

import co.edu.udec.streaming.graph.Graph;
import co.edu.udec.streaming.model.Contenido;
import co.edu.udec.streaming.model.ElementoCatalogo;
import co.edu.udec.streaming.model.NivelCatalogo;
import co.edu.udec.streaming.tree.Tree;
import co.edu.udec.streaming.tree.TreeNode;

import java.util.ArrayList;
import java.util.List;


public class SistemaStreaming {
    public static final String ID_RAIZ = "STREAM";

    private final Tree<ElementoCatalogo> catalogo;
    private final Graph<String> redRecomendaciones = new Graph<>(false); // no dirigido y ponderado

    public SistemaStreaming() {
        this.catalogo = new Tree<>(ID_RAIZ, new ElementoCatalogo("Plataforma de Streaming", NivelCatalogo.CATALOGO));
    }

    public Tree<ElementoCatalogo> getCatalogo() { return catalogo; }
    public Graph<String> getRed() { return redRecomendaciones; }

    // ============================================================ CATÁLOGO (ÁRBOL)

    /** Acepta un id o el nombre exacto del elemento y devuelve el id real del nodo. */
    public String resolverId(String entrada) {
        String texto = entrada.trim();
        if (catalogo.buscar(texto).isPresent()) {
            return catalogo.buscar(texto).get().getId();
        }
        for (TreeNode<ElementoCatalogo> n : catalogo.preorden()) {
            if (n.getData().getNombre().equalsIgnoreCase(texto)) {
                return n.getId();
            }
        }
        throw new IllegalArgumentException("No se encontró ningún elemento con id o nombre '" + texto + "'.");
    }

    /** Registra una categoría, un género o una colección bajo el padre indicado. */
    public TreeNode<ElementoCatalogo> registrarElemento(String idPadre, String id, String nombre) {
        TreeNode<ElementoCatalogo> padre = nodo(idPadre);
        NivelCatalogo nivelHijo = padre.getData().getNivel().siguiente();
        if (nivelHijo == null) {
            throw new IllegalStateException("Un contenido no puede tener elementos dentro.");
        }
        if (nivelHijo == NivelCatalogo.CONTENIDO) {
            throw new IllegalStateException("Dentro de una colección se registran contenidos (película, serie o documental).");
        }
        return catalogo.insertar(idPadre, id, new ElementoCatalogo(nombre, nivelHijo));
    }

    /** Registra una película, serie o documental dentro de una colección. */
    public TreeNode<ElementoCatalogo> registrarContenido(String idColeccion, String id, String titulo, int anio) {
        TreeNode<ElementoCatalogo> padre = nodo(idColeccion);
        if (padre.getData().getNivel() != NivelCatalogo.COLECCION) {
            throw new IllegalStateException("Los contenidos solo pueden registrarse dentro de una colección.");
        }
        return catalogo.insertar(idColeccion, id, new ElementoCatalogo(new Contenido(id, titulo, anio)));
    }

    public void modificarNombre(String id, String nuevoNombre) {
        nodo(id).getData().setNombre(nuevoNombre);
    }

    /** Elimina un elemento SIN hijos; si era un contenido, también sale de la red de recomendaciones. */
    public void eliminarElemento(String id) {
        catalogo.eliminar(id);
        redRecomendaciones.eliminarVertice(id);
    }

    /** Elimina el elemento con todo su subárbol y quita de la red los contenidos eliminados. */
    public List<String> eliminarEnCascada(String id) {
        List<String> eliminados = catalogo.eliminarSubarbol(id);
        for (String eliminado : eliminados) {
            redRecomendaciones.eliminarVertice(eliminado);
        }
        return eliminados;
    }

    /** Mueve un elemento a otro padre, siempre que el nuevo padre sea del mismo nivel que el anterior. */
    public void moverElemento(String id, String idNuevoPadre) {
        TreeNode<ElementoCatalogo> nodo = nodo(id);
        TreeNode<ElementoCatalogo> nuevoPadre = nodo(idNuevoPadre);
        if (nodo.getParent() != null
                && nodo.getParent().getData().getNivel() != nuevoPadre.getData().getNivel()) {
            throw new IllegalStateException("Un " + nodo.getData().getNivel().getEtiqueta().toLowerCase()
                    + " solo puede moverse dentro de un elemento de nivel "
                    + nodo.getParent().getData().getNivel().getEtiqueta() + ".");
        }
        catalogo.mover(id, idNuevoPadre);
    }

    public List<TreeNode<ElementoCatalogo>> contenidosDelCatalogo() {
        List<TreeNode<ElementoCatalogo>> lista = new ArrayList<>();
        for (TreeNode<ElementoCatalogo> n : catalogo.preorden()) {
            if (n.getData().getNivel() == NivelCatalogo.CONTENIDO) {
                lista.add(n);
            }
        }
        return lista;
    }

    public String etiqueta(String id) {
        return catalogo.buscar(id).map(n -> n.getData().getNombre()).orElse(id);
    }

    // ============================================== RECOMENDACIONES (GRAFO)

    /** Un contenido solo puede entrar a la red si ya existe como hoja del catálogo. */
    public void registrarEnRed(String id) {
        TreeNode<ElementoCatalogo> nodo = nodo(id);
        if (nodo.getData().getNivel() != NivelCatalogo.CONTENIDO) {
            throw new IllegalStateException("'" + nodo.getData().getNombre()
                    + "' no es un contenido; solo películas, series o documentales entran a la red.");
        }
        if (!redRecomendaciones.agregarVertice(id)) {
            throw new IllegalStateException("'" + nodo.getData().getNombre() + "' ya está en la red.");
        }
    }

    public void eliminarDeRed(String id) {
        nodo(id);
        if (!redRecomendaciones.eliminarVertice(id)) {
            throw new IllegalStateException("Ese contenido no está en la red.");
        }
    }

    public void crearRecomendacion(String a, String b, double distanciaSimilitud) {
        redRecomendaciones.agregarArista(a, b, distanciaSimilitud);
    }

    public void eliminarRecomendacion(String a, String b) {
        redRecomendaciones.eliminarArista(a, b);
    }

    public void modificarDistancia(String a, String b, double nueva) {
        redRecomendaciones.modificarPeso(a, b, nueva);
    }

    private TreeNode<ElementoCatalogo> nodo(String id) {
        return catalogo.buscar(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe el elemento '" + id + "' en el catálogo."));
    }
}
