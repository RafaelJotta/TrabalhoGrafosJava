package com.example.trabalhografos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class GrafoListaAdjacencia implements Grafo {

    private final Map<Vertice, ArrayList<Aresta>> mapaDeAdjacencia;
    private final ArrayList<Vertice> vertices;

    public GrafoListaAdjacencia() {
        this.mapaDeAdjacencia = new HashMap<>();
        this.vertices = new ArrayList<>();
    }

    public void adicionarVertice(Vertice v) {
        if (!mapaDeAdjacencia.containsKey(v)) {
            vertices.add(v);
            mapaDeAdjacencia.put(v, new ArrayList<>());
        }
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception {
        adicionarAresta(origem, destino, 1.0);
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception {
        if (!mapaDeAdjacencia.containsKey(origem) || !mapaDeAdjacencia.containsKey(destino)) {
            throw new Exception("Vértice de origem ou destino não existe no grafo.");
        }
        Aresta novaAresta = new Aresta(origem, destino, peso);
        mapaDeAdjacencia.get(origem).add(novaAresta);
    }

    @Override
    public boolean existeAresta(Vertice origem, Vertice destino) {
        if (mapaDeAdjacencia.containsKey(origem)) {
            for (Aresta a : mapaDeAdjacencia.get(origem)) {
                if (a.destino().equals(destino)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public int grauDoVertice(Vertice vertice) throws Exception {
        if (!mapaDeAdjacencia.containsKey(vertice)) {
            throw new Exception("Vértice não existe no grafo.");
        }
        return mapaDeAdjacencia.get(vertice).size();
    }

    @Override
    public int numeroDeVertices() {
        return this.vertices.size();
    }

    @Override
    public int numeroDeArestas() {
        int count = 0;
        for (ArrayList<Aresta> arestas : mapaDeAdjacencia.values()) {
            count += arestas.size();
        }
        return count;
    }

    @Override
    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception {
        if (!mapaDeAdjacencia.containsKey(vertice)) {
            throw new Exception("Vértice não existe no grafo.");
        }
        ArrayList<Vertice> adjacentes = new ArrayList<>();
        for (Aresta a : mapaDeAdjacencia.get(vertice)) {
            adjacentes.add(a.destino());
        }
        return adjacentes;
    }

    @Override
    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception {
        if (!mapaDeAdjacencia.containsKey(origem)) {
            throw new Exception("Vértice de origem não existe no grafo.");
        }
        for (Aresta a : mapaDeAdjacencia.get(origem)) {
            if (a.destino().equals(destino)) {
                a.setarPeso(peso);
                return;
            }
        }
        throw new Exception("Aresta não encontrada entre os vértices.");
    }

    @Override
    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception {
        if (!mapaDeAdjacencia.containsKey(origem) || !mapaDeAdjacencia.containsKey(destino)) {
            throw new Exception("Vértice de origem ou destino não existe no grafo.");
        }
        ArrayList<Aresta> arestas = new ArrayList<>();
        for(Aresta a : mapaDeAdjacencia.get(origem)){
            if(a.destino().equals(destino)){
                arestas.add(a);
            }
        }
        return arestas;
    }

    @Override
    public ArrayList<Vertice> vertices() {
        return this.vertices;
    }
}