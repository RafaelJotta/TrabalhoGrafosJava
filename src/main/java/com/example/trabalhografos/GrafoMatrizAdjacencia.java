package com.example.trabalhografos;

import java.util.ArrayList;

public class GrafoMatrizAdjacencia implements Grafo {

    private final ArrayList<Vertice> vertices;
    private boolean[][] matrizAdjacencia; // true se existe aresta i -> j
    private double[][] matrizPesos;       // peso da aresta i -> j
    private int numVertices;
    private int numArestas;

    /**
     * Construtor para inicializar o grafo com um número fixo de vértices.
     * @param numVertices Número total de vértices no grafo.
     */
    public GrafoMatrizAdjacencia(int numVertices) {
        this.numVertices = numVertices;
        this.numArestas = 0;
        this.vertices = new ArrayList<>(numVertices);
        this.matrizAdjacencia = new boolean[numVertices][numVertices]; // Inicializa com false
        this.matrizPesos = new double[numVertices][numVertices];    // Inicializa com 0.0

        // Cria os objetos Vertice
        for (int i = 0; i < numVertices; i++) {
            this.vertices.add(new Vertice(i));
        }
    }

    /**
     * Valida se o ID de um vértice está dentro dos limites da matriz.
     * @param v Vértice a ser validado.
     * @throws Exception Se o ID for inválido.
     */
    private void validarVertice(Vertice v) throws Exception {
        if (v == null || v.id() < 0 || v.id() >= numVertices) {
            throw new Exception("Vértice inválido ou fora dos limites da matriz: " + (v == null ? "null" : v.id()));
        }
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception {
        adicionarAresta(origem, destino, 1.0); // Peso padrão 1
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception {
        validarVertice(origem);
        validarVertice(destino);
        int idOrigem = origem.id();
        int idDestino = destino.id();

        // Se a aresta ainda não existe, incrementa o contador
        if (!matrizAdjacencia[idOrigem][idDestino]) {
            numArestas++;
        }
        matrizAdjacencia[idOrigem][idDestino] = true;
        matrizPesos[idOrigem][idDestino] = peso;
    }

    @Override
    public boolean existeAresta(Vertice origem, Vertice destino) {
        try {
            validarVertice(origem);
            validarVertice(destino);
            return matrizAdjacencia[origem.id()][destino.id()];
        } catch (Exception e) {
            // Se o vértice for inválido, a aresta não existe
            return false;
        }
    }

    @Override
    public int grauDoVertice(Vertice vertice) throws Exception {
        validarVertice(vertice);
        int idVertice = vertice.id();
        int grau = 0;
        // Para grafos direcionados, grau (de saída) é a soma das arestas saindo dele
        for (int j = 0; j < numVertices; j++) {
            if (matrizAdjacencia[idVertice][j]) {
                grau++;
            }
        }
        // Se fosse não direcionado, somaria a coluna também (ou só uma metade da matriz)
        // E dividiria por 2 laços no grau total
        return grau;
    }

    @Override
    public int numeroDeVertices() {
        return numVertices;
    }

    @Override
    public int numeroDeArestas() {
        // Poderia recalcular contando os 'true' na matriz, mas usar a variável é mais rápido
        return numArestas;
    }

    @Override
    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception {
        validarVertice(vertice);
        int idVertice = vertice.id();
        ArrayList<Vertice> adj = new ArrayList<>();
        for (int j = 0; j < numVertices; j++) {
            if (matrizAdjacencia[idVertice][j]) {
                adj.add(vertices.get(j)); // Pega o objeto Vertice correspondente ao ID j
            }
        }
        return adj;
    }

    @Override
    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception {
        validarVertice(origem);
        validarVertice(destino);
        int idOrigem = origem.id();
        int idDestino = destino.id();

        if (!matrizAdjacencia[idOrigem][idDestino]) {
            throw new Exception("Aresta (" + idOrigem + " -> " + idDestino + ") não existe para setar o peso.");
        }
        matrizPesos[idOrigem][idDestino] = peso;
    }

    @Override
    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception {
        validarVertice(origem);
        validarVertice(destino);
        ArrayList<Aresta> arestas = new ArrayList<>();
        int idOrigem = origem.id();
        int idDestino = destino.id();

        if (matrizAdjacencia[idOrigem][idDestino]) {
            // Cria um novo objeto Aresta com os vértices originais e o peso da matriz
            arestas.add(new Aresta(origem, destino, matrizPesos[idOrigem][idDestino]));
        }
        // Matriz de adjacência não suporta arestas paralelas, então a lista terá 0 ou 1 aresta.
        return arestas;
    }

    @Override
    public ArrayList<Vertice> vertices() {
        return vertices; // Retorna a lista de vértices criada no construtor
    }
}