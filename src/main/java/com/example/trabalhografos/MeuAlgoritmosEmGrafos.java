package com.example.trabalhografos;

import java.util.*;
import java.util.stream.Collectors; // Necessário para AGM e formatar SCC

public class MeuAlgoritmosEmGrafos implements AlgoritmosEmGrafos {

    // --- Variáveis de estado para o DFS ---
    private Map<Vertice, String> corDFS;
    private Map<Vertice, Vertice> paiDFS;
    private Map<Vertice, Integer> dDFS; // Tempo de descoberta
    private Map<Vertice, Integer> fDFS; // Tempo de finalização
    private int tempoDFS;
    private Collection<Aresta> arestasArvoreDFS;
    private Collection<Aresta> arestasRetornoDFS;
    private Collection<Aresta> arestasAvancoDFS;
    private Collection<Aresta> arestasCruzamentoDFS;
    // --- Fim DFS ---

    // --- Variáveis de estado para o BFS ---
    private Map<Vertice, String> corBFS;
    private Map<Vertice, Integer> dBFS; // Distância (tempo de descoberta no BFS)
    private Map<Vertice, Vertice> piBFS; // Pai no BFS
    // --- Fim BFS ---

    // --- Variáveis SCC ---
    private List<Vertice> ordemFinalizacao; // Guarda a ordem decrescente de f[u]
    private List<List<Vertice>> componentes; // Guarda os SCCs encontrados
    // --- Fim SCC ---

    // --- Variáveis AGM ---
    private Collection<Aresta> agmResultante; // Guarda as arestas da AGM calculada
    // --- Fim AGM ---

    // --- Variáveis Caminho Mínimo (Dijkstra) ---
    private Map<Vertice, Double> dist; // Distância da origem até o vértice
    private Map<Vertice, Vertice> pred; // Predecessor do vértice no caminho mínimo
    // --- Fim Caminho Mínimo ---


    @Override
    public Grafo carregarGrafo(String path, TipoDeRepresentacao t) throws Exception {
        FileManager fm = new FileManager();
        ArrayList<String> linhas = fm.stringReader(path);
        if (linhas == null || linhas.isEmpty()) { throw new Exception("Arquivo vazio ou não encontrado."); }

        String primeiraLinha = linhas.get(0);
        if (primeiraLinha.startsWith("\uFEFF")) { primeiraLinha = primeiraLinha.substring(1); }
        int numVertices = Integer.parseInt(primeiraLinha);

        Grafo grafo;
        Map<Integer, Vertice> verticesMap = new HashMap<>();

        // Cria a instância correta do Grafo e os vértices
        switch (t) {
            case LISTA_DE_ADJACENCIA:
                GrafoListaAdjacencia grafoLista = new GrafoListaAdjacencia();
                for (int i = 0; i < numVertices; i++) {
                    Vertice v = new Vertice(i);
                    grafoLista.adicionarVertice(v);
                    verticesMap.put(i, v);
                }
                grafo = grafoLista;
                break;

            case MATRIZ_DE_ADJACENCIA:
                GrafoMatrizAdjacencia grafoMatriz = new GrafoMatrizAdjacencia(numVertices);
                for (Vertice v : grafoMatriz.vertices()) { if (v != null) verticesMap.put(v.id(), v); }
                grafo = grafoMatriz;
                break;

            case MATRIZ_DE_INCIDENCIA: // --- NOVO CASE ---
                // Cria a instância, que já inicializa os vértices
                GrafoMatrizIncidencia grafoIncidencia = new GrafoMatrizIncidencia(numVertices);
                // Popula o mapa de referência para os vértices
                for (Vertice v : grafoIncidencia.vertices()) { if (v != null) verticesMap.put(v.id(), v); }
                grafo = grafoIncidencia;
                break; // --- FIM NOVO CASE ---

            default:
                throw new IllegalArgumentException("Tipo de representação desconhecido: " + t);
        }

        // Código para ler e adicionar as arestas (funciona para todos)
        for (int i = 1; i < linhas.size(); i++) {
            String linha = linhas.get(i); String[] partes = linha.split(" ", 2);
            int idOrigem = Integer.parseInt(partes[0]); Vertice origem = verticesMap.get(idOrigem);
            if (origem == null) { throw new Exception("Vértice de origem inválido..."); } // Msg omitida

            if (partes.length > 1 && !partes[1].trim().isEmpty()) {
                String[] adjacencias = partes[1].split(";");
                for (String adj : adjacencias) {
                    adj = adj.trim(); if (!adj.isEmpty()) {
                        String[] arestaInfo = adj.split("-");
                        if (arestaInfo.length != 2) { throw new Exception("Formato inválido...");} // Msg omitida
                        try {
                            int idDestino = Integer.parseInt(arestaInfo[0]); double peso = Double.parseDouble(arestaInfo[1]);
                            Vertice destino = verticesMap.get(idDestino);
                            if (destino == null) { throw new Exception("Vértice de destino não existe..."); } // Msg omitida
                            grafo.adicionarAresta(origem, destino, peso); // Usa método da interface
                        } catch (NumberFormatException e) { throw new Exception("Erro ao converter número..."); } // Msg omitida
                    }
                }
            }
        }
        return grafo;
    }

    // --- IMPLEMENTAÇÃO DO DFS ---
    @Override
    public String buscaEmProfundidade(Grafo g, Vertice s) throws Exception {
        if (g == null || s == null) throw new IllegalArgumentException("Grafo e vértice inicial não podem ser nulos.");
        if (g.vertices() == null || g.vertices().isEmpty()) return "Grafo vazio."; // Adicionado g.vertices() == null check

        corDFS = new HashMap<>(); paiDFS = new HashMap<>(); dDFS = new HashMap<>(); fDFS = new HashMap<>();
        arestasArvoreDFS = new ArrayList<>(); arestasRetornoDFS = new ArrayList<>();
        arestasAvancoDFS = new ArrayList<>(); arestasCruzamentoDFS = new ArrayList<>();
        tempoDFS = 0;
        ordemFinalizacao = new LinkedList<>();

        for (Vertice v : g.vertices()) { if(v != null) corDFS.put(v, "BRANCO"); paiDFS.put(v, null); } // Check for null vertices

        if (!corDFS.containsKey(s)) throw new Exception("Vértice inicial " + s.id() + " não pertence ao grafo.");
        if (corDFS.get(s).equals("BRANCO")) { dfsVisit(g, s); }

        for (Vertice v : g.vertices()) { if (v!=null && corDFS.containsKey(v) && corDFS.get(v).equals("BRANCO")) { dfsVisit(g, v); } } // Check for null vertices and key existence

        StringBuilder resultado = new StringBuilder("Busca em Profundidade (DFS) Concluída:\n");
        resultado.append("Vértice | (d) Descoberta | (f) Finalização\n");
        resultado.append("------------------------------------------\n");
        List<Vertice> verticesOrdenados = g.vertices().stream().filter(Objects::nonNull).sorted(Comparator.comparingInt(Vertice::id)).collect(Collectors.toList());
        for (Vertice v : verticesOrdenados) {
            resultado.append(String.format("   %d    |       %-10s |       %-10s\n",
                    v.id(),
                    dDFS.getOrDefault(v, -1) != -1 ? String.valueOf(dDFS.get(v)) : "N/A", // Improved N/A check
                    fDFS.getOrDefault(v, -1) != -1 ? String.valueOf(fDFS.get(v)) : "N/A"));
        }
        return resultado.toString();
    }

    private void dfsVisit(Grafo g, Vertice u) throws Exception {
        if (u == null) return; // Segurança
        tempoDFS++; dDFS.put(u, tempoDFS); corDFS.put(u, "CINZA");
        ArrayList<Vertice> adjacentes = g.adjacentesDe(u); // Obter lista uma vez
        if (adjacentes != null) {
            for (Vertice v : adjacentes) {
                if (v == null) continue;
                List<Aresta> arestasUV = g.arestasEntre(u, v);
                if (arestasUV == null || arestasUV.isEmpty()) continue;
                Aresta aresta = arestasUV.get(0); // Assume primeira aresta

                if (!corDFS.containsKey(v)) {
                    System.err.println("Aviso DFS: Vértice adjacente " + v.id() + " não encontrado no mapa de cores.");
                    continue;
                }

                if (corDFS.get(v).equals("BRANCO")) {
                    arestasArvoreDFS.add(aresta); paiDFS.put(v, u); dfsVisit(g, v);
                } else if (corDFS.get(v).equals("CINZA")) { arestasRetornoDFS.add(aresta);
                } else if (corDFS.get(v).equals("PRETO")) {
                    // Verifica se dDFS contém a chave antes de comparar
                    if (dDFS.containsKey(u) && dDFS.containsKey(v) && dDFS.get(u) < dDFS.get(v)) {
                        arestasAvancoDFS.add(aresta);
                    } else {
                        arestasCruzamentoDFS.add(aresta);
                    }
                }
            }
        }
        corDFS.put(u, "PRETO"); tempoDFS++; fDFS.put(u, tempoDFS);
        ((LinkedList<Vertice>) ordemFinalizacao).addFirst(u);
    }

    @Override public Collection<Aresta> arestasDeArvore(Grafo g) { return arestasArvoreDFS; }
    @Override public Collection<Aresta> arestasDeRetorno(Grafo g) { return arestasRetornoDFS; }
    @Override public Collection<Aresta> arestasDeAvanco(Grafo g) { return arestasAvancoDFS; }
    @Override public Collection<Aresta> arestasDeCruzamento(Grafo g) { return arestasCruzamentoDFS; }
    // --- FIM DFS ---


    // --- IMPLEMENTAÇÃO DO BFS ---
    @Override
    public String buscaEmLargura(Grafo g, Vertice s) throws Exception {
        if (g == null || s == null) throw new IllegalArgumentException("Grafo e vértice inicial não podem ser nulos.");
        if (g.vertices() == null || g.vertices().isEmpty()) return "Grafo vazio.";
        if (!g.vertices().contains(s)) throw new Exception("Vértice inicial " + s.id() + " não pertence ao grafo.");

        corBFS = new HashMap<>(); dBFS = new HashMap<>(); piBFS = new HashMap<>();

        for (Vertice v : g.vertices()) {
            if (v != null) { // Check null
                corBFS.put(v, "BRANCO");
                dBFS.put(v, Integer.MAX_VALUE); // Infinito
                piBFS.put(v, null);
            }
        }

        corBFS.put(s, "CINZA"); dBFS.put(s, 0); piBFS.put(s, null);

        Queue<Vertice> fila = new LinkedList<>(); fila.add(s);

        while (!fila.isEmpty()) {
            Vertice u = fila.poll();
            if (u == null) continue; // Segurança
            ArrayList<Vertice> adjacentes = g.adjacentesDe(u); // Obter lista uma vez
            if (adjacentes != null) {
                for (Vertice v : adjacentes) {
                    // Check null for v and existence in map
                    if (v != null && corBFS.containsKey(v) && corBFS.get(v).equals("BRANCO")) {
                        corBFS.put(v, "CINZA"); dBFS.put(v, dBFS.get(u) + 1); piBFS.put(v, u); fila.add(v);
                    }
                }
            }
            corBFS.put(u, "PRETO");
        }

        StringBuilder resultado = new StringBuilder("Busca em Largura (BFS) Concluída:\n");
        resultado.append("Vértice | (d) Distância | Pai (π)\n");
        resultado.append("------------------------------------\n");
        List<Vertice> verticesOrdenados = g.vertices().stream().filter(Objects::nonNull).sorted(Comparator.comparingInt(Vertice::id)).collect(Collectors.toList());
        for (Vertice v : verticesOrdenados) {
            String paiStr = (piBFS.get(v) == null) ? "Nenhum" : String.valueOf(piBFS.get(v).id());
            // Use getOrDefault for dBFS in case some vertices weren't reached/initialized properly
            String distStr = (dBFS.getOrDefault(v, Integer.MAX_VALUE) == Integer.MAX_VALUE) ? "∞" : String.valueOf(dBFS.get(v));
            resultado.append(String.format("   %d    |       %-9s |   %s\n", v.id(), distStr, paiStr));
        }
        return resultado.toString();
    }
    // --- FIM BFS ---


    // --- IMPLEMENTAÇÃO DO EXISTE CICLO ---
    @Override
    public boolean existeCiclo(Grafo g) {
        try {
            if (g == null || g.vertices() == null || g.vertices().isEmpty()) return false;
            // Find the first non-null vertex to start DFS
            Vertice startNode = g.vertices().stream().filter(Objects::nonNull).findFirst().orElse(null);
            if (startNode == null) return false; // No valid vertices

            buscaEmProfundidade(g, startNode);
            // Se arestasRetornoDFS não foi inicializado ou está vazio, não há ciclo
            return arestasRetornoDFS != null && !arestasRetornoDFS.isEmpty();
        } catch (Exception e) {
            System.err.println("Erro ao verificar ciclo: " + e.getMessage());
            e.printStackTrace();
            return false; // Assume que não há ciclo se houve erro? Ou lança exceção?
        }
    }
    // --- FIM EXISTE CICLO ---


    // --- IMPLEMENTAÇÃO DO COMPONENTES FORTEMENTE CONEXOS ---
    @Override
    public Grafo componentesFortementeConexos(Grafo g) {
        try {
            if (g == null || g.vertices() == null || g.vertices().isEmpty()) return null;
            Vertice startNode = g.vertices().stream().filter(Objects::nonNull).findFirst().orElse(null);
            if (startNode == null) return null;

            // 1. Rodar DFS em G para obter ordem de finalização
            buscaEmProfundidade(g, startNode); // Preenche 'ordemFinalizacao'
            if (ordemFinalizacao == null) { // Check se DFS falhou
                System.err.println("Erro SCC: Falha ao obter ordem de finalização do DFS.");
                return null;
            }


            // 2. Calcular o grafo transposto G^T
            Grafo gt = calcularGrafoTransposto(g);
            if (gt == null || gt.vertices() == null) { // Check null from transposto
                System.err.println("Erro SCC: Falha ao calcular grafo transposto.");
                return null;
            }


            Map<Integer, Vertice> verticesGTMap = new HashMap<>();
            for (Vertice v : gt.vertices()) { if(v != null) verticesGTMap.put(v.id(), v); } // Check null

            // 3. Rodar DFS em G^T na ordem decrescente de f[u]
            corDFS = new HashMap<>(); // Reutiliza corDFS
            paiDFS = new HashMap<>(); // Reutiliza paiDFS (opcional)
            componentes = new ArrayList<>(); // Lista para guardar os SCCs

            for (Vertice vGT : gt.vertices()) { if(vGT != null) { corDFS.put(vGT, "BRANCO"); paiDFS.put(vGT, null); } } // Check null

            for (Vertice vOriginal : ordemFinalizacao) {
                if(vOriginal == null) continue; // Check null
                Vertice vGT = verticesGTMap.get(vOriginal.id());
                // Check if vGT exists and its color exists before comparing
                if (vGT != null && corDFS.containsKey(vGT) && corDFS.get(vGT).equals("BRANCO")) {
                    List<Vertice> novoComponente = new ArrayList<>();
                    dfsVisitSCC(gt, vGT, novoComponente);
                    componentes.add(novoComponente);
                }
            }
            return null; // Resultado está na lista 'componentes'

        } catch (Exception e) {
            System.err.println("Erro ao calcular SCC: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private Grafo calcularGrafoTransposto(Grafo g) throws Exception {
        GrafoListaAdjacencia gt = new GrafoListaAdjacencia();
        Map<Integer, Vertice> verticesGTMap = new HashMap<>();
        if (g.vertices() == null) return null; // Segurança
        for (Vertice v : g.vertices()) {
            if (v == null) continue; // Segurança
            Vertice novoV = new Vertice(v.id());
            gt.adicionarVertice(novoV);
            verticesGTMap.put(novoV.id(), novoV);
        }
        for (Vertice u : g.vertices()) {
            if (u == null) continue; // Segurança
            ArrayList<Vertice> adjacentes = g.adjacentesDe(u);
            if(adjacentes == null) continue; // Segurança
            for (Vertice vAdj : adjacentes) {
                if (vAdj == null) continue; // Segurança
                List<Aresta> arestasUV = g.arestasEntre(u, vAdj);
                if (arestasUV == null || arestasUV.isEmpty()) continue; // Segurança
                Aresta aOriginal = arestasUV.get(0);
                if (aOriginal == null) continue; // Segurança
                Vertice origemGT = verticesGTMap.get(vAdj.id());
                Vertice destinoGT = verticesGTMap.get(u.id());
                if (origemGT != null && destinoGT != null) { // Segurança
                    gt.adicionarAresta(origemGT, destinoGT, aOriginal.peso());
                }
            }
        }
        return gt;
    }

    private void dfsVisitSCC(Grafo gt, Vertice u, List<Vertice> componenteAtual) throws Exception {
        if (u == null || componenteAtual == null) return; // Check null parameters
        corDFS.put(u, "CINZA");
        componenteAtual.add(new Vertice(u.id())); // Adiciona cópia com ID

        ArrayList<Vertice> adjacentes = gt.adjacentesDe(u);
        if (adjacentes != null) { // Segurança
            for (Vertice v : adjacentes) {
                // Check null for v and existence in map
                if (v != null && corDFS.containsKey(v) && corDFS.get(v).equals("BRANCO")) {
                    paiDFS.put(v, u); // Guarda pai (opcional)
                    dfsVisitSCC(gt, v, componenteAtual);
                }
            }
        }
        corDFS.put(u, "PRETO");
    }

    public List<List<Vertice>> getComponentesFortementeConexos() {
        return componentes;
    }
    // --- FIM SCC ---


    // --- IMPLEMENTAÇÃO DA ÁRVORE GERADORA MÍNIMA (KRUSKAL) ---
    private static class UnionFind {
        private final Map<Vertice, Vertice> pai = new HashMap<>();

        public void makeSet(Collection<Vertice> vertices) {
            if (vertices == null) return;
            for (Vertice v : vertices) {
                if (v != null) pai.put(v, v);
            }
        }

        public Vertice findSet(Vertice v) {
            if (v == null) return null;
            if (!pai.containsKey(v)) { return v; } // Retorna ele mesmo se não inicializado
            if (pai.get(v).equals(v)) { return v; }
            Vertice raiz = findSet(pai.get(v));
            pai.put(v, raiz); // Path Compression
            return raiz;
        }

        public void union(Vertice u, Vertice v) {
            if (u == null || v == null) return;
            Vertice raizU = findSet(u);
            Vertice raizV = findSet(v);
            if (raizU != null && raizV != null && !raizU.equals(raizV)) {
                pai.put(raizU, raizV);
            }
        }
    }

    @Override
    public Collection<Aresta> arvoreGeradoraMinima(Grafo g) {
        agmResultante = new ArrayList<>();
        if (g == null || g.vertices() == null || g.vertices().isEmpty()) { return agmResultante; }

        List<Aresta> todasArestas = new ArrayList<>();
        try {
            for (Vertice u : g.vertices()) {
                if (u == null) continue;
                ArrayList<Vertice> adjacentes = g.adjacentesDe(u);
                if (adjacentes == null) continue;
                for (Vertice v : adjacentes) {
                    if (v == null) continue;
                    List<Aresta> arestasUV = g.arestasEntre(u, v);
                    if (arestasUV != null) { todasArestas.addAll(arestasUV); }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao coletar arestas para AGM: " + e.getMessage()); e.printStackTrace();
            return new ArrayList<>();
        }

        todasArestas.removeIf(Objects::isNull);
        todasArestas.sort(Comparator.comparingDouble(Aresta::peso));

        UnionFind uf = new UnionFind();
        uf.makeSet(g.vertices());

        for (Aresta aresta : todasArestas) {
            Vertice u = aresta.origem(); Vertice v = aresta.destino();
            if (u == null || v == null) continue;

            Vertice raizU = uf.findSet(u); Vertice raizV = uf.findSet(v);
            if (raizU != null && raizV != null && !raizU.equals(raizV)) {
                agmResultante.add(aresta);
                uf.union(u, v);
                if (g.numeroDeVertices() > 0 && agmResultante.size() == g.numeroDeVertices() - 1) {
                    break;
                }
            }
        }
        return agmResultante;
    }

    @Override
    public double custoDaArvoreGeradora(Grafo g, Collection<Aresta> arestas) throws Exception {
        if (arestas == null) { throw new Exception("A coleção de arestas fornecida é nula."); }
        double custoTotal = 0;
        for (Aresta a : arestas) { if (a != null) custoTotal += a.peso(); }
        return custoTotal;
    }
    // --- FIM AGM ---


    // --- IMPLEMENTAÇÃO DO CAMINHO MÍNIMO (DIJKSTRA) ---
    private void initializeSingleSource(Grafo g, Vertice s) {
        dist = new HashMap<>(); pred = new HashMap<>();
        if (g == null || g.vertices() == null) return;
        for (Vertice v : g.vertices()) { if (v != null) { dist.put(v, Double.POSITIVE_INFINITY); pred.put(v, null); } }
        if (s != null && dist.containsKey(s)) dist.put(s, 0.0);
    }

    private void relax(Vertice u, Vertice v, double pesoUV, PriorityQueue<Vertice> pq) {
        if (u == null || v == null || pq == null || dist == null || pred == null) return;
        if (dist.containsKey(u) && dist.containsKey(v) && dist.get(u) != Double.POSITIVE_INFINITY &&
                dist.get(v) > dist.get(u) + pesoUV) {
            dist.put(v, dist.get(u) + pesoUV);
            pred.put(v, u);
            if(pq.remove(v)) { pq.add(v); }
        }
    }

    @Override
    public ArrayList<Aresta> caminhoMinimo(Grafo g, Vertice origem, Vertice destino) {
        ArrayList<Aresta> caminho = new ArrayList<>();
        if (g == null || g.vertices() == null || origem == null || destino == null || !g.vertices().contains(origem) || !g.vertices().contains(destino)) {
            System.err.println("Erro Dijkstra: Grafo ou vértices inválidos/não pertencem ao grafo.");
            return caminho;
        }

        initializeSingleSource(g, origem);

        PriorityQueue<Vertice> filaPrioridade = new PriorityQueue<>(Comparator.comparingDouble(v -> dist.getOrDefault(v, Double.POSITIVE_INFINITY)));
        g.vertices().stream().filter(Objects::nonNull).forEach(filaPrioridade::add);

        Set<Vertice> visitados = new HashSet<>(); // Para evitar reprocessar vértices já finalizados

        while (!filaPrioridade.isEmpty()) {
            Vertice u = filaPrioridade.poll();
            if (u == null || visitados.contains(u)) continue; // Pula nulos ou já visitados
            visitados.add(u); // Marca como visitado ao tirar da fila

            // Otimização: Se já processamos o destino com distância finita, podemos parar.
            if (u.equals(destino) && dist.getOrDefault(u, Double.POSITIVE_INFINITY) != Double.POSITIVE_INFINITY) break;
            // Se a menor distância é infinita, o resto é inalcançável
            if (dist.getOrDefault(u, Double.POSITIVE_INFINITY) == Double.POSITIVE_INFINITY) break;

            try {
                ArrayList<Vertice> adjacentes = g.adjacentesDe(u);
                if (adjacentes != null) {
                    for (Vertice v : adjacentes) {
                        if (v == null || visitados.contains(v)) continue; // Pula nulos ou já visitados
                        List<Aresta> arestasUV = g.arestasEntre(u, v);
                        if (arestasUV != null && !arestasUV.isEmpty()) {
                            Aresta aresta = arestasUV.stream()
                                    .filter(Objects::nonNull)
                                    .min(Comparator.comparingDouble(Aresta::peso))
                                    .orElse(null);
                            if (aresta != null) {
                                if (aresta.peso() < 0) {
                                    System.err.println("Aviso Dijkstra: Peso negativo encontrado (" + u.id() + " -> " + v.id() + "). Resultado pode ser incorreto.");
                                } else { // Relaxa mesmo se v não está mais na PQ (caso de atualização tardia)
                                    relax(u, v, aresta.peso(), filaPrioridade);
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Erro ao processar adjacentes/arestas em Dijkstra para vértice " + u.id() + ": " + e.getMessage());
                e.printStackTrace();
                return new ArrayList<>();
            }
        }

        // Reconstruir o caminho
        Vertice atual = destino;
        try {
            if (dist.getOrDefault(atual, Double.POSITIVE_INFINITY) == Double.POSITIVE_INFINITY) {
                return caminho; // Destino inalcançável
            }

            while (pred.containsKey(atual) && pred.get(atual) != null) {
                Vertice anterior = pred.get(atual);
                if (anterior == null) break;

                List<Aresta> arestas = g.arestasEntre(anterior, atual);
                if (arestas != null && !arestas.isEmpty()) {
                    final Vertice finalAtual = atual;
                    final Vertice finalAnterior = anterior;
                    Aresta arestaDoCaminho = arestas.stream()
                            .filter(Objects::nonNull)
                            .filter(a -> Math.abs(dist.getOrDefault(finalAtual, Double.POSITIVE_INFINITY) - (dist.getOrDefault(finalAnterior, Double.POSITIVE_INFINITY) + a.peso())) < 1e-9)
                            .findFirst()
                            .orElse(arestas.stream().filter(Objects::nonNull).min(Comparator.comparingDouble(Aresta::peso)).orElse(null));

                    if (arestaDoCaminho != null) {
                        caminho.add(arestaDoCaminho);
                    } else {
                        System.err.println("Erro crítico ao reconstruir caminho Dijkstra: Aresta entre " + anterior.id() + " e " + atual.id() + " que satisfaça a condição não encontrada.");
                        return new ArrayList<>();
                    }
                } else {
                    System.err.println("Erro crítico ao reconstruir caminho Dijkstra: Nenhuma aresta encontrada entre " + anterior.id() + " e " + atual.id());
                    return new ArrayList<>();
                }
                atual = anterior;
            }
            if(!Objects.equals(atual, origem)) { // Usa Objects.equals para tratar null
                System.err.println("Erro na reconstrução do caminho Dijkstra: O caminho não chegou de volta à origem.");
                return new ArrayList<>();
            }

        } catch (Exception e) {
            System.err.println("Erro ao reconstruir o caminho mínimo Dijkstra: " + e.getMessage()); e.printStackTrace();
            return new ArrayList<>();
        }

        Collections.reverse(caminho);
        return caminho;
    }

    @Override
    public double custoDoCaminhoMinimo(Grafo g, ArrayList<Aresta> arestas, Vertice origem, Vertice destino) throws Exception {
        if (origem == null || destino == null) throw new IllegalArgumentException("Origem e destino não podem ser nulos.");
        if (arestas == null) { throw new Exception("A lista de arestas fornecida é nula."); }

        // Se Dijkstra já rodou e encontrou o destino, retorna a distância calculada
        if (dist != null && dist.containsKey(destino)) {
            double d = dist.get(destino);
            if (arestas.isEmpty()) {
                return origem.equals(destino) ? 0.0 : d; // Custo 0 se origem==destino, senão a distância (pode ser Inf)
            } else {
                // Se tem caminho, retorna a distância (mais confiável)
                return d;
            }
        }

        // Fallback: calcula somando os pesos do caminho fornecido
        System.err.println("Aviso: Calculando custo do caminho mínimo por soma. Dijkstra pode não ter sido executado ou falhou.");
        if (arestas.isEmpty()) { return origem.equals(destino) ? 0.0 : Double.POSITIVE_INFINITY; } // Assume infinito

        double custoTotal = 0;
        Vertice current = origem;
        for (int i = 0; i < arestas.size(); i++) {
            Aresta a = arestas.get(i);
            if (a == null || a.origem() == null || a.destino() == null) { System.err.println("Aviso: Aresta nula ou inválida encontrada no índice " + i + "."); continue; }
            if (!a.origem().equals(current)) {
                System.err.println("Aviso: Caminho inválido na aresta " + i + ". Esperado sair de " + (current != null ? current.id() : "null") + ", mas saiu de " + a.origem().id());
            }
            custoTotal += a.peso();
            current = a.destino();
        }
        if (!Objects.equals(current, destino)) { // Usa Objects.equals
            System.err.println("Aviso: Caminho inválido. Terminou em " + (current != null ? current.id() : "null") + " em vez de " + destino.id());
        }
        return custoTotal;
    }
    // --- FIM CAMINHO MÍNIMO ---


    // --- IMPLEMENTAÇÃO DO FLUXO MÁXIMO (EDMONDS-KARP) ---
    @Override
    public double fluxoMaximo(Grafo g) {
        if (g == null || g.vertices() == null || g.vertices().isEmpty() || g.numeroDeVertices() < 2) {
            System.err.println("Fluxo Máximo: Grafo inválido ou com menos de 2 vértices.");
            return 0;
        }

        Vertice s = encontrarVerticePorIdSeExistir(g, 0);
        Vertice t = encontrarVerticePorIdSeExistir(g, g.numeroDeVertices() - 1);

        if (s == null || t == null) {
            System.err.println("Fluxo Máximo: Vértice fonte (0) ou sorvedouro (" + (g.numeroDeVertices() - 1) + ") não encontrado.");
            return 0;
        }
        if (s.equals(t)) {
            System.err.println("Fluxo Máximo: Fonte e Sorvedouro são o mesmo vértice.");
            return Double.POSITIVE_INFINITY; // Ou 0? Infinito se capacidade ilimitada, 0 se não há fluxo. Vamos usar 0.
        }

        Map<Vertice, Map<Vertice, Double>> residualCapacity = new HashMap<>();
        try {
            for (Vertice u : g.vertices()) {
                if (u == null) continue;
                residualCapacity.put(u, new HashMap<>());
                ArrayList<Vertice> adjacentes = g.adjacentesDe(u);
                if (adjacentes != null) {
                    for (Vertice v : adjacentes) {
                        if (v == null) continue;
                        List<Aresta> arestasUV = g.arestasEntre(u, v);
                        if (arestasUV != null && !arestasUV.isEmpty()) {
                            Aresta a = arestasUV.stream().filter(Objects::nonNull).max(Comparator.comparingDouble(Aresta::peso)).orElse(null); // Pega maior capacidade? Ou soma? Ou primeira? Max faz mais sentido.
                            if (a != null && a.peso() > 0) {
                                residualCapacity.get(u).put(v, residualCapacity.get(u).getOrDefault(v, 0.0) + a.peso()); // Soma se paralelas
                                // Garante mapa interno para aresta reversa
                                residualCapacity.computeIfAbsent(v, k -> new HashMap<>());
                            }
                        }
                    }
                }
            }
            for(Vertice v : g.vertices()) { if(v != null) residualCapacity.computeIfAbsent(v, k -> new HashMap<>()); }
        } catch (Exception e) {
            System.err.println("Erro ao inicializar grafo residual para Fluxo Máximo: " + e.getMessage()); e.printStackTrace();
            return 0;
        }

        double maxFlow = 0;

        while (true) {
            Map<Vertice, Vertice> parent = new HashMap<>();
            Queue<Map.Entry<Vertice, Double>> queue = new LinkedList<>();

            queue.add(Map.entry(s, Double.POSITIVE_INFINITY));
            parent.put(s, s);

            double pathFlow = 0;
            Vertice currentSink = null;

            while (!queue.isEmpty()) {
                Map.Entry<Vertice, Double> currentEntry = queue.poll();
                Vertice u = currentEntry.getKey();
                double flowSoFar = currentEntry.getValue();
                if (u == null) continue; // Segurança

                Map<Vertice, Double> neighbors = residualCapacity.get(u);
                if (neighbors != null) {
                    // Itera sobre cópia para evitar ConcurrentModificationException
                    Set<Vertice> neighborVertices = new HashSet<>(neighbors.keySet());
                    for (Vertice v : neighborVertices) {
                        if (v == null) continue; // Segurança
                        // Checa se v não foi visitado E tem capacidade residual u->v > 0
                        if (!parent.containsKey(v) && neighbors.getOrDefault(v, 0.0) > 1e-9) { // Usa tolerância para double > 0
                            parent.put(v, u);
                            double newFlow = Math.min(flowSoFar, neighbors.get(v));

                            if (v.equals(t)) {
                                pathFlow = newFlow;
                                currentSink = t;
                                queue.clear();
                                break;
                            }
                            queue.add(Map.entry(v, newFlow));
                        }
                    }
                }
                if (currentSink != null) break;
            }

            if (currentSink == null) { break; } // Não há mais caminhos

            maxFlow += pathFlow;

            Vertice cur = t;
            while (!cur.equals(s)) {
                Vertice prev = parent.get(cur);
                if (prev == null) {
                    System.err.println("Erro crítico no Fluxo Máximo: Quebra na reconstrução do caminho de aumento.");
                    // Retornar fluxo parcial ou 0? 0 é mais seguro.
                    return 0;
                }

                // Diminui capacidade u -> v
                residualCapacity.get(prev).put(cur, residualCapacity.get(prev).getOrDefault(cur, 0.0) - pathFlow);
                // Aumenta capacidade v -> u (aresta reversa)
                residualCapacity.computeIfAbsent(cur, k -> new HashMap<>());
                residualCapacity.get(cur).put(prev, residualCapacity.get(cur).getOrDefault(prev, 0.0) + pathFlow);

                cur = prev;
            }
        }

        return maxFlow;
    }

    /**
     * Método auxiliar seguro para encontrar vértice por ID. Retorna null se não encontrar.
     */
    private Vertice encontrarVerticePorIdSeExistir(Grafo g, int id) {
        if (g == null || g.vertices() == null) return null;
        for (Vertice v : g.vertices()) {
            if (v != null && v.id() == id) {
                return v;
            }
        }
        return null;
    }
    // --- FIM FLUXO MÁXIMO ---

} // <<<=== FIM DA CLASSE MeuAlgoritmosEmGrafos