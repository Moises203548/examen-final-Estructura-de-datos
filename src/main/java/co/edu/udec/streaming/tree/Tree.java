package co.edu.udec.streaming.tree;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.function.Function;


public class Tree<T> {
    private final TreeNode<T> root;

    public Tree(String rootId, T rootData) {
        this.root = new TreeNode<>(rootId, rootData);
    }

    public TreeNode<T> getRoot() { return root; }

    // ---------------------------------------------------------------- insertar
    public TreeNode<T> insertar(String parentId, String id, T data) {
        TreeNode<T> parent = buscar(parentId)
                .orElseThrow(() -> new IllegalArgumentException("No existe el nodo padre '" + parentId + "'."));
        if (buscar(id).isPresent()) {
            throw new IllegalArgumentException("Ya existe un nodo con el id '" + id + "'.");
        }
        TreeNode<T> node = new TreeNode<>(id, data);
        node.setParent(parent);
        parent.childrenInternal().add(node);
        return node;
    }

    // ------------------------------------------------------------------ buscar
    public Optional<TreeNode<T>> buscar(String id) {
        return Optional.ofNullable(buscarDesde(root, id));
    }

    private TreeNode<T> buscarDesde(TreeNode<T> actual, String id) {
        if (actual.getId().equalsIgnoreCase(id)) {
            return actual;
        }
        for (TreeNode<T> hijo : actual.getChildren()) {
            TreeNode<T> encontrado = buscarDesde(hijo, id);
            if (encontrado != null) {
                return encontrado;
            }
        }
        return null;
    }

    // --------------------------------------------------------------- modificar
    public void modificar(String id, T nuevoDato) {
        obtener(id).setData(nuevoDato);
    }

    // ---------------------------------------------------------------- eliminar
    public T eliminar(String id) {
        TreeNode<T> node = obtener(id);
        if (node == root) {
            throw new IllegalStateException("No se puede eliminar la raíz del catálogo.");
        }
        if (!node.isLeaf()) {
            throw new IllegalStateException("El nodo '" + id + "' tiene " + node.getChildren().size()
                    + " hijo(s); elimine primero sus hijos o use la eliminación en cascada.");
        }
        node.getParent().childrenInternal().remove(node);
        node.setParent(null);
        return node.getData();
    }

    public List<String> eliminarSubarbol(String id) {
        TreeNode<T> node = obtener(id);
        if (node == root) {
            throw new IllegalStateException("No se puede eliminar la raíz del catálogo.");
        }
        List<String> eliminados = new ArrayList<>();
        for (TreeNode<T> n : preorden(node)) {
            eliminados.add(n.getId());
        }
        node.getParent().childrenInternal().remove(node);
        node.setParent(null);
        return eliminados;
    }

    // ------------------------------------------------------------------- mover
    public void mover(String id, String nuevoPadreId) {
        TreeNode<T> node = obtener(id);
        TreeNode<T> nuevoPadre = obtener(nuevoPadreId);
        if (node == root) {
            throw new IllegalStateException("No se puede mover la raíz.");
        }
        for (TreeNode<T> n : preorden(node)) {
            if (n == nuevoPadre) {
                throw new IllegalStateException("No se puede mover un nodo dentro de su propio subárbol.");
            }
        }
        node.getParent().childrenInternal().remove(node);
        node.setParent(nuevoPadre);
        nuevoPadre.childrenInternal().add(node);
    }

    // --------------------------------------------------------------- consultas
    public List<TreeNode<T>> hijos(String id) {
        return obtener(id).getChildren();
    }

    public Optional<TreeNode<T>> padre(String id) {
        return Optional.ofNullable(obtener(id).getParent());
    }

    public int nivel(String id) {
        int nivel = 0;
        TreeNode<T> actual = obtener(id);
        while (actual.getParent() != null) {
            actual = actual.getParent();
            nivel++;
        }
        return nivel;
    }

    public int altura() {
        return alturaDesde(root);
    }

    public int altura(String id) {
        return alturaDesde(obtener(id));
    }

    private int alturaDesde(TreeNode<T> node) {
        int max = -1;
        for (TreeNode<T> hijo : node.getChildren()) {
            max = Math.max(max, alturaDesde(hijo));
        }
        return max + 1; // una hoja tiene altura 0
    }

    public int tamano() {
        return preorden(root).size();
    }

    // ---------------------------------------------------------------- recorridos
    public List<TreeNode<T>> preorden() {
        return preorden(root);
    }

    public List<TreeNode<T>> preorden(TreeNode<T> inicio) {
        List<TreeNode<T>> resultado = new ArrayList<>();
        preordenRec(inicio, resultado);
        return resultado;
    }

    private void preordenRec(TreeNode<T> node, List<TreeNode<T>> out) {
        out.add(node);
        for (TreeNode<T> hijo : node.getChildren()) {
            preordenRec(hijo, out);
        }
    }

    public List<TreeNode<T>> postorden() {
        List<TreeNode<T>> resultado = new ArrayList<>();
        postordenRec(root, resultado);
        return resultado;
    }

    private void postordenRec(TreeNode<T> node, List<TreeNode<T>> out) {
        for (TreeNode<T> hijo : node.getChildren()) {
            postordenRec(hijo, out);
        }
        out.add(node);
    }

    public List<TreeNode<T>> porNiveles() {
        List<TreeNode<T>> resultado = new ArrayList<>();
        Queue<TreeNode<T>> cola = new ArrayDeque<>();
        cola.add(root);
        while (!cola.isEmpty()) {
            TreeNode<T> actual = cola.poll();
            resultado.add(actual);
            cola.addAll(actual.getChildren());
        }
        return resultado;
    }

    // ------------------------------------------------------------ representación
    public String representacion(Function<T, String> etiqueta) {
        StringBuilder sb = new StringBuilder();
        sb.append(etiqueta.apply(root.getData())).append('\n');
        dibujarHijos(root, "", sb, etiqueta);
        return sb.toString();
    }

    private void dibujarHijos(TreeNode<T> node, String prefijo, StringBuilder sb, Function<T, String> etiqueta) {
        List<TreeNode<T>> hijos = node.getChildren();
        for (int i = 0; i < hijos.size(); i++) {
            boolean ultimo = i == hijos.size() - 1;
            sb.append(prefijo).append(ultimo ? "└── " : "├── ")
              .append(etiqueta.apply(hijos.get(i).getData())).append('\n');
            dibujarHijos(hijos.get(i), prefijo + (ultimo ? "    " : "│   "), sb, etiqueta);
        }
    }

    private TreeNode<T> obtener(String id) {
        return buscar(id).orElseThrow(() -> new IllegalArgumentException("No existe el nodo '" + id + "'."));
    }
}
