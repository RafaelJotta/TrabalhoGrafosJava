package com.example.trabalhografos;

import java.util.ArrayList;
import java.util.Collection;

public interface AlgoritmosEmGrafos {

    public Grafo carregarGrafo(String path, TipoDeRepresentacao t) throws Exception;

    // --- MODIFICADO ---
    // Agora aceita um vértice inicial 's' e retorna uma String com os resultados formatados
    public String buscaEmProfundidade(Grafo g, Vertice s) throws Exception;

    // Métodos para retornar as arestas classificadas (preenchidos pelo DFS)
    public Collection<Aresta> arestasDeArvore(Grafo g);
    public Collection<Aresta> arestasDeRetorno(Grafo g);
    public Collection<Aresta> arestasDeAvanco(Grafo g);
    public Collection<Aresta> arestasDeCruzamento(Grafo g);

    // --- MODIFICADO ---
    // Também já vamos atualizar o BFS para aceitar um vértice inicial 's'
    public String buscaEmLargura(Grafo g, Vertice s) throws Exception;

    public boolean existeCiclo(Grafo g);

    public Grafo componentesFortementeConexos(Grafo g);

    public Collection<Aresta> arvoreGeradoraMinima(Grafo g);

    public double custoDaArvoreGeradora(Grafo g, Collection<Aresta> arestas) throws Exception;

    public ArrayList<Aresta> caminhoMinimo(Grafo g, Vertice origem, Vertice destino );

    public double custoDoCaminhoMinimo (Grafo g, ArrayList<Aresta> arestas, Vertice origem, Vertice destino ) throws Exception;

    public double fluxoMaximo (Grafo g);
}