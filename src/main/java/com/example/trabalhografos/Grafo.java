package com.example.trabalhografos;

import java.util.ArrayList;

public interface Grafo {

    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception;

    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception;

    public boolean existeAresta(Vertice origem, Vertice destino);

    public int grauDoVertice(Vertice vertice) throws Exception;

    public int numeroDeVertices();

    public int numeroDeArestas();

    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception;

    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception;

    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception;

    public ArrayList<Vertice> vertices();
}