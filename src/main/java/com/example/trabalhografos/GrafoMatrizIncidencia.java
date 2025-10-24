package com.example.trabalhografos;

import java.util.ArrayList;
import java.util.HashMap; // Usado apenas para mapear IDs no construtor
import java.util.Map;   // Usado apenas para mapear IDs no construtor

public class GrafoMatrizIncidencia implements Grafo {

    private final ArrayList<Vertice> vertices;
    private final ArrayList<Aresta> arestas; // A lista de arestas representa as colunas
    private final int numVertices;

    /**
     * Construtor para inicializar o grafo com vértices.
     * As arestas serão adicionadas dinamicamente.
     * @param numVertices Número total de vértices no grafo.
     */
    public GrafoMatrizIncidencia(int numVertices) {
        this.numVertices = numVertices;
        this.vertices = new ArrayList<>(numVertices);
        this.arestas = new ArrayList<>(); // Lista de arestas começa vazia

        // Cria os objetos Vertice
        for (int i = 0; i < numVertices; i++) {
            this.vertices.add(new Vertice(i));
        }
    }

    /**
     * Valida se o vértice pertence a este grafo (comparando instâncias).
     * Alternativamente, poderíamos validar pelo ID, mas comparar instâncias é mais seguro
     * se houver múltiplos grafos. No nosso caso (só um grafo carregado por vez),
     * validar pelo ID seria suficiente e talvez mais performático. Vamos manter
     * a validação por ID por simplicidade e consistência com MatrizAdjacencia.
     */
    private void validarVertice(Vertice v) throws Exception {
        if (v == null || v.id() < 0 || v.id() >= numVertices) {
            throw new Exception("Vértice inválido ou fora dos limites: " + (v == null ? "null" : v.id()));
        }
        // Opcional: Checar se o objeto v é um dos que estão na nossa lista `vertices`
        // if (!vertices.contains(v)) { ... } // Mais lento
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino) throws Exception {
        adicionarAresta(origem, destino, 1.0);
    }

    @Override
    public void adicionarAresta(Vertice origem, Vertice destino, double peso) throws Exception {
        validarVertice(origem);
        validarVertice(destino);

        // Cria a nova aresta e adiciona à lista (nova "coluna" na matriz conceitual)
        Aresta novaAresta = new Aresta(origem, destino, peso);
        this.arestas.add(novaAresta);
    }

    @Override
    public boolean existeAresta(Vertice origem, Vertice destino) {
        try {
            validarVertice(origem);
            validarVertice(destino);
            // Percorre a lista de arestas procurando pela combinação
            for (Aresta a : arestas) {
                // Verifica se a aresta não é nula e se origem/destino batem
                if (a != null && a.origem() != null && a.destino() != null &&
                        a.origem().equals(origem) && a.destino().equals(destino)) {
                    return true;
                }
            }
            return false; // Não encontrou
        } catch (Exception e) {
            return false; // Vértice inválido
        }
    }

    @Override
    public int grauDoVertice(Vertice vertice) throws Exception {
        validarVertice(vertice);
        int grauSaida = 0;
        // Percorre a lista de arestas contando quantas SAEM do vértice
        for (Aresta a : arestas) {
            if (a != null && a.origem() != null && a.origem().equals(vertice)) {
                grauSaida++;
            }
        }
        // Nota: Grau de entrada seria contar a.destino().equals(vertice)
        // Grau total (não direcionado) seria a soma dos dois
        return grauSaida; // Assumindo grau de saída para grafo direcionado
    }

    @Override
    public int numeroDeVertices() {
        return numVertices;
    }

    @Override
    public int numeroDeArestas() {
        return arestas.size(); // Simplesmente o tamanho da lista de arestas
    }

    @Override
    public ArrayList<Vertice> adjacentesDe(Vertice vertice) throws Exception {
        validarVertice(vertice);
        ArrayList<Vertice> adj = new ArrayList<>();
        // Percorre a lista de arestas
        for (Aresta a : arestas) {
            // Se a aresta sai do 'vertice', adiciona o destino à lista de adjacentes
            if (a != null && a.origem() != null && a.origem().equals(vertice) && a.destino() != null) {
                // Evita adicionar o mesmo adjacente múltiplas vezes se houver arestas paralelas
                if (!adj.contains(a.destino())) {
                    adj.add(a.destino());
                }
            }
        }
        return adj;
    }

    @Override
    public void setarPeso(Vertice origem, Vertice destino, double peso) throws Exception {
        validarVertice(origem);
        validarVertice(destino);
        boolean encontrada = false;
        // Percorre a lista de arestas
        for (Aresta a : arestas) {
            if (a != null && a.origem() != null && a.destino() != null &&
                    a.origem().equals(origem) && a.destino().equals(destino)) {
                a.setarPeso(peso);
                encontrada = true;
                // Continua procurando? Se permitir arestas paralelas,
                // deveria setar o peso de todas ou só da primeira?
                // Vamos setar só da primeira encontrada por simplicidade.
                break;
            }
        }
        if (!encontrada) {
            throw new Exception("Aresta (" + origem.id() + " -> " + destino.id() + ") não encontrada para setar o peso.");
        }
    }

    @Override
    public ArrayList<Aresta> arestasEntre(Vertice origem, Vertice destino) throws Exception {
        validarVertice(origem);
        validarVertice(destino);
        ArrayList<Aresta> encontradas = new ArrayList<>();
        // Percorre a lista de arestas e coleta todas que batem com origem e destino
        for (Aresta a : arestas) {
            if (a != null && a.origem() != null && a.destino() != null &&
                    a.origem().equals(origem) && a.destino().equals(destino)) {
                encontradas.add(a);
            }
        }
        return encontradas; // Pode retornar múltiplas arestas se o grafo permitir
    }

    @Override
    public ArrayList<Vertice> vertices() {
        return vertices; // Retorna a lista criada no construtor
    }

    // --- Métodos específicos desta implementação (se necessário) ---
    // Ex: getArestas() para acesso direto à lista, se útil fora da interface
    public ArrayList<Aresta> getArestas() {
        return arestas;
    }
}