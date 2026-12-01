package co.edu.udec.streaming.graph;

import java.util.List;

/** Resultado de Dijkstra: camino encontrado y su costo total. */
public record RutaMinima<T>(List<T> camino, double costo) { }
