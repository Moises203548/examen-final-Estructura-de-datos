# Plataforma de Streaming — Árbol y Grafo (Estructuras de datos, Unidad 4)

Aplicación Java de consola que integra en un solo sistema:

- **Árbol general** (implementación propia): catálogo `Plataforma > Categoría > Género > Colección > Contenido`.
- **Grafo no dirigido y ponderado** (lista de adyacencia propia): recomendaciones por similitud entre contenidos.
  Cada vértice es el id de un contenido que también es hoja del árbol.

Algoritmos: recorridos del árbol (preorden, postorden, por niveles), BFS, DFS, camino con menos saltos (BFS con predecesores) y
**Dijkstra** (ruta de recomendación más afín).

## Estructura
```
src/main/java/co/edu/udec/streaming/
├── model/     NivelCatalogo, Contenido, ElementoCatalogo
├── tree/      TreeNode, Tree
├── graph/     Edge, Graph, RutaMinima
├── service/   SistemaStreaming, CargadorDatos
├── ui/        MenuConsola
├── pruebas/   PruebasAutomaticas
└── Main.java
```

## Ejecutar
Con Maven / IntelliJ (Java 21): ejecutar `co.edu.udec.streaming.Main`.

Desde la terminal:
```
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out co.edu.udec.streaming.Main
java -cp out co.edu.udec.streaming.pruebas.PruebasAutomaticas
```

## Datos de prueba
31 nodos en el árbol (altura 4), 14 contenidos; 13 contenidos en la red con 20 recomendaciones
(Cosmos queda fuera de la red a propósito para registrarlo durante la sustentación).
