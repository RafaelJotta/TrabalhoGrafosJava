package com.example.trabalhografos;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.ArrayList; // Importar ArrayList
import java.util.Collection;
import java.util.List;
import java.util.Objects; // Importar Objects
import java.util.stream.Collectors;

public class MainController {

    // --- Lógica Principal e UI ---
    // Usamos a classe concreta para poder chamar o getComponentesFortementeConexos()
    private final MeuAlgoritmosEmGrafos algoritmos = new MeuAlgoritmosEmGrafos();
    private File arquivoSelecionado; private Grafo grafoCarregado;
    @FXML private Button btnSelecionarArquivo; @FXML private Label lblCaminhoArquivo;
    @FXML private ComboBox<TipoDeRepresentacao> comboRepresentacao; @FXML private Button btnCarregarGrafo;
    @FXML private ComboBox<String> comboAlgoritmos; @FXML private Button btnExecutar;
    @FXML private TextArea txtAreaResultados; @FXML private HBox boxInputsAlgoritmo;
    @FXML private Label lblVerticeInicial; @FXML private TextField txtVerticeInicial;
    @FXML private Label lblVerticeFinal; @FXML private TextField txtVerticeFinal; // Agora vamos usar este
    private final String DFS = "Busca em Profundidade (DFS)"; private final String BFS = "Busca em Largura (BFS)";
    private final String EXISTE_CICLO = "Existe Ciclo"; private final String COMPONENTES_FORTEMENTE_CONEXOS = "Componentes Fortemente Conexos";
    private final String AGM = "Árvore Geradora Mínima (AGM)"; private final String CAMINHO_MINIMO = "Caminho Mínimo (Dijkstra)";
    private final String FLUXO_MAXIMO = "Fluxo Máximo";

    @FXML
    public void initialize() {
        // Configuração Inicial
        comboRepresentacao.getItems().setAll(TipoDeRepresentacao.values()); comboRepresentacao.getSelectionModel().selectFirst();
        btnCarregarGrafo.setDisable(true); btnExecutar.setDisable(true);
        comboAlgoritmos.getItems().setAll( DFS, BFS, EXISTE_CICLO, COMPONENTES_FORTEMENTE_CONEXOS, AGM, CAMINHO_MINIMO, FLUXO_MAXIMO );
        comboAlgoritmos.getSelectionModel().selectFirst();
        btnSelecionarArquivo.setOnAction(event -> onSelecionarArquivoClick()); btnCarregarGrafo.setOnAction(event -> onCarregarGrafoClick());
        btnExecutar.setOnAction(event -> onExecutarClick());
        comboAlgoritmos.getSelectionModel().selectedItemProperty().addListener( (observable, oldValue, newValue) -> onAlgoritmoSelecionado(newValue) );
        onAlgoritmoSelecionado(DFS); // Ajusta a visibilidade inicial dos inputs
    }

    private void onAlgoritmoSelecionado(String algoritmo) {
        // Lógica para mostrar/esconder inputs
        if (algoritmo == null) return;
        boolean precisaInicial = algoritmo.equals(DFS) || algoritmo.equals(BFS); boolean precisaAmbos = algoritmo.equals(CAMINHO_MINIMO);
        if (precisaAmbos) {
            boxInputsAlgoritmo.setVisible(true); boxInputsAlgoritmo.setManaged(true); lblVerticeInicial.setVisible(true);
            txtVerticeInicial.setVisible(true); lblVerticeFinal.setVisible(true); txtVerticeFinal.setVisible(true);
        } else if (precisaInicial) {
            boxInputsAlgoritmo.setVisible(true); boxInputsAlgoritmo.setManaged(true); lblVerticeInicial.setVisible(true);
            txtVerticeInicial.setVisible(true); lblVerticeFinal.setVisible(false); txtVerticeFinal.setVisible(false);
        } else {
            boxInputsAlgoritmo.setVisible(false); boxInputsAlgoritmo.setManaged(false);
        }
    }

    private void onSelecionarArquivoClick() {
        // Código para selecionar arquivo
        FileChooser fileChooser = new FileChooser(); fileChooser.setTitle("Selecione o Arquivo do Grafo");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivos de Texto", "*.txt"));
        Stage stage = (Stage) lblCaminhoArquivo.getScene().getWindow(); arquivoSelecionado = fileChooser.showOpenDialog(stage);
        if (arquivoSelecionado != null) {
            lblCaminhoArquivo.setText(arquivoSelecionado.getName()); btnCarregarGrafo.setDisable(false);
            txtAreaResultados.setText("Arquivo selecionado: " + arquivoSelecionado.getName() + "\nPronto para carregar.");
            grafoCarregado = null; btnExecutar.setDisable(true); // Reseta grafo e botão executar
        } else {
            lblCaminhoArquivo.setText("Nenhum arquivo selecionado"); btnCarregarGrafo.setDisable(true);
        }
    }

    private void onCarregarGrafoClick() {
        // Código para carregar grafo
        if (arquivoSelecionado == null) { exibirErro("Nenhum arquivo selecionado."); return; }
        try {
            String path = arquivoSelecionado.getAbsolutePath(); TipoDeRepresentacao tipo = comboRepresentacao.getValue();
            txtAreaResultados.setText("Carregando grafo de " + path + " como " + tipo + "...");
            grafoCarregado = algoritmos.carregarGrafo(path, tipo);
            txtAreaResultados.appendText("\n\nGrafo carregado com sucesso!");
            txtAreaResultados.appendText("\n - Vértices: " + grafoCarregado.numeroDeVertices());
            txtAreaResultados.appendText("\n - Arestas: " + grafoCarregado.numeroDeArestas());
            btnExecutar.setDisable(false); // Habilita executar após carregar
        } catch (Exception e) {
            exibirErro("ERRO AO CARREGAR O GRAFO:\n" + e.getMessage());
            e.printStackTrace(); // Para debug no console
            grafoCarregado = null; btnExecutar.setDisable(true);
        }
    }

    private void onExecutarClick() {
        // Código principal do botão executar
        if (grafoCarregado == null) { exibirErro("Nenhum grafo carregado."); return; }
        String algoritmoSelecionado = comboAlgoritmos.getValue();
        txtAreaResultados.setText("Executando " + algoritmoSelecionado + "...\n\n");
        try {
            switch (algoritmoSelecionado) {
                case DFS:
                    Vertice sDFS = getVerticeInicial(); if (sDFS == null) return; // Erro já exibido
                    String resultadoDFS = algoritmos.buscaEmProfundidade(grafoCarregado, sDFS);
                    txtAreaResultados.setText(resultadoDFS);
                    txtAreaResultados.appendText("\n\n--- Classificação das Arestas ---");
                    txtAreaResultados.appendText("\nÁrvore: " + formatarArestas(algoritmos.arestasDeArvore(grafoCarregado)));
                    txtAreaResultados.appendText("\nRetorno: " + formatarArestas(algoritmos.arestasDeRetorno(grafoCarregado)));
                    txtAreaResultados.appendText("\nAvanço: " + formatarArestas(algoritmos.arestasDeAvanco(grafoCarregado)));
                    txtAreaResultados.appendText("\nCruzamento: " + formatarArestas(algoritmos.arestasDeCruzamento(grafoCarregado)));
                    break;
                case BFS:
                    Vertice sBFS = getVerticeInicial(); if (sBFS == null) return;
                    String resultadoBFS = algoritmos.buscaEmLargura(grafoCarregado, sBFS);
                    txtAreaResultados.setText(resultadoBFS);
                    break;
                case EXISTE_CICLO:
                    boolean temCiclo = algoritmos.existeCiclo(grafoCarregado);
                    if (temCiclo) {
                        txtAreaResultados.appendText("Resultado: Verdadeiro (Existe pelo menos um ciclo no grafo).");
                        txtAreaResultados.appendText("\nArestas de Retorno encontradas: " + formatarArestas(algoritmos.arestasDeRetorno(grafoCarregado)));
                    } else {
                        txtAreaResultados.appendText("Resultado: Falso (Não existem ciclos no grafo).");
                    }
                    break;
                case COMPONENTES_FORTEMENTE_CONEXOS:
                    algoritmos.componentesFortementeConexos(grafoCarregado); // Chama o método
                    List<List<Vertice>> componentes = algoritmos.getComponentesFortementeConexos(); // Pega o resultado
                    if (componentes == null || componentes.isEmpty()) {
                        txtAreaResultados.appendText("Nenhum componente fortemente conexo encontrado ou erro na execução.");
                    } else {
                        txtAreaResultados.appendText("Componentes Fortemente Conexos Encontrados (" + componentes.size() + "):\n");
                        int i = 1;
                        for (List<Vertice> scc : componentes) {
                            String verticesStr = scc.stream().filter(Objects::nonNull).map(v -> String.valueOf(v.id())).collect(Collectors.joining(", "));
                            txtAreaResultados.appendText("Componente " + i + ": { " + verticesStr + " }\n");
                            i++;
                        }
                    }
                    break;
                case AGM:
                    Collection<Aresta> agm = algoritmos.arvoreGeradoraMinima(grafoCarregado);
                    if (agm == null || agm.isEmpty()) {
                        txtAreaResultados.appendText("Não foi possível gerar a AGM (grafo vazio, erro ou desconexo?).");
                    } else {
                        double custoAgm = algoritmos.custoDaArvoreGeradora(grafoCarregado, agm);
                        txtAreaResultados.appendText("Árvore Geradora Mínima (AGM) - Algoritmo de Kruskal:\n");
                        txtAreaResultados.appendText("Custo Total: " + custoAgm + "\n");
                        txtAreaResultados.appendText("Arestas da AGM: " + formatarArestasComPeso(agm));
                        // Verifica se é uma árvore (V-1 arestas) ou floresta
                        if (grafoCarregado.numeroDeVertices() > 0 && agm.size() != grafoCarregado.numeroDeVertices() - 1) {
                            txtAreaResultados.appendText("\n\nAviso: O grafo pode ser desconexo. Foi encontrada uma Floresta Geradora Mínima com " + agm.size() + " arestas.");
                        }
                    }
                    break;
                case CAMINHO_MINIMO:
                    Vertice sDijkstra = getVerticeInicial();
                    Vertice tDijkstra = getVerticeFinal(); // Pega o vértice final
                    if (sDijkstra == null || tDijkstra == null) return; // Erro já foi exibido

                    ArrayList<Aresta> caminho = algoritmos.caminhoMinimo(grafoCarregado, sDijkstra, tDijkstra);

                    if (caminho == null) { // Checa null explicitamente (erro no algoritmo)
                        exibirErro("Ocorreu um erro ao calcular o caminho mínimo.");
                    } else if (caminho.isEmpty()) {
                        // Verifica se são o mesmo nó
                        if (sDijkstra.equals(tDijkstra)) {
                            txtAreaResultados.appendText("Caminho Mínimo (Dijkstra) de " + sDijkstra.id() + " para " + tDijkstra.id() + ":\n");
                            txtAreaResultados.appendText("Origem e Destino são iguais.\n");
                            txtAreaResultados.appendText("Custo Total: 0.0");
                        } else {
                            // Tenta obter o custo (pode ser infinito se rodou Dijkstra)
                            double custoInalcancavel = algoritmos.custoDoCaminhoMinimo(grafoCarregado, caminho, sDijkstra, tDijkstra);
                            txtAreaResultados.appendText("Não foi encontrado um caminho entre os vértices " + sDijkstra.id() + " e " + tDijkstra.id() + ".");
                            if (custoInalcancavel == Double.POSITIVE_INFINITY) {
                                txtAreaResultados.appendText("\nCusto: ∞ (Vértice inalcançável)");
                            } else if (Double.isNaN(custoInalcancavel)){
                                // Trata caso de NaN se custoDoCaminhoMinimo retornar isso
                                txtAreaResultados.appendText("\nCusto: Indefinido (não calculado)");
                            }
                        }
                    } else {
                        double custo = algoritmos.custoDoCaminhoMinimo(grafoCarregado, caminho, sDijkstra, tDijkstra);
                        txtAreaResultados.appendText("Caminho Mínimo (Dijkstra) de " + sDijkstra.id() + " para " + tDijkstra.id() + ":\n");
                        // Verifica se o custo retornado é infinito (caso de erro na soma vs. Dijkstra)
                        if(custo == Double.POSITIVE_INFINITY){
                            txtAreaResultados.appendText("Custo Total: ∞ (Erro no cálculo ou inalcançável)\n");
                        } else {
                            txtAreaResultados.appendText("Custo Total: " + custo + "\n");
                        }
                        txtAreaResultados.appendText("Arestas do Caminho: " + formatarArestasComPeso(caminho));
                    }
                    break;
                case FLUXO_MAXIMO:
                    double fluxo = algoritmos.fluxoMaximo(grafoCarregado);
                    int numVertices = grafoCarregado.numeroDeVertices();
                    if (numVertices < 2) {
                        txtAreaResultados.appendText("Fluxo Máximo (Edmonds-Karp):\n");
                        txtAreaResultados.appendText("Grafo precisa de pelo menos 2 vértices (fonte e sorvedouro).");
                    } else {
                        txtAreaResultados.appendText("Fluxo Máximo (Edmonds-Karp) - Fonte (s)=0, Sorvedouro (t)=" + (numVertices - 1) + ":\n");
                        txtAreaResultados.appendText("Valor do Fluxo Máximo: " + fluxo);
                    }
                    break;
                default: exibirErro("Algoritmo não reconhecido.");
            }
        } catch (Exception e) {
            exibirErro("ERRO NA EXECUÇÃO DO ALGORITMO:\n" + e.getMessage());
            e.printStackTrace(); // Para debug no console
        }
    }

    // --- MÉTODOS AUXILIARES ---

    /**
     * Lê, valida e retorna o Vértice Inicial do campo de texto.
     * Exibe um erro na tela se for inválido.
     */
    private Vertice getVerticeInicial() {
        try {
            int id = Integer.parseInt(txtVerticeInicial.getText().trim()); // .trim() remove espaços extras
            return encontrarVerticePorId(id);
        } catch (NumberFormatException e) {
            exibirErro("Vértice Inicial inválido. Por favor, insira um número inteiro.");
            return null;
        } catch (Exception e) {
            exibirErro(e.getMessage());
            return null;
        }
    }

    /**
     * Lê, valida e retorna o Vértice Final do campo de texto.
     * Exibe um erro na tela se for inválido.
     */
    private Vertice getVerticeFinal() {
        try {
            int id = Integer.parseInt(txtVerticeFinal.getText().trim());
            return encontrarVerticePorId(id);
        } catch (NumberFormatException e) {
            exibirErro("Vértice Final inválido. Por favor, insira um número inteiro.");
            return null;
        } catch (Exception e) {
            exibirErro(e.getMessage());
            return null;
        }
    }

    /**
     * Procura um vértice na lista de vértices do grafo carregado pelo seu ID.
     */
    private Vertice encontrarVerticePorId(int id) throws Exception {
        if (grafoCarregado == null) {
            throw new Exception("Grafo não carregado.");
        }
        if (grafoCarregado.vertices() == null) {
            throw new Exception("Lista de vértices do grafo é nula.");
        }
        for (Vertice v : grafoCarregado.vertices()) {
            if (v != null && v.id() == id) { // Checa se v não é nulo
                return v;
            }
        }
        // Mensagem de erro mais clara sobre o intervalo válido
        throw new Exception("Vértice com ID " + id + " não encontrado no grafo (IDs válidos: 0 a " + (grafoCarregado.numeroDeVertices() - 1) + ").");
    }

    /**
     * Formata uma coleção de arestas para exibição amigável.
     * Ex: (0 -> 1), (1 -> 2)
     */
    private String formatarArestas(Collection<Aresta> arestas) {
        if (arestas == null || arestas.isEmpty()) {
            return "Nenhuma";
        }
        // Usa Stream API para formatar de forma mais concisa
        return arestas.stream()
                .filter(Objects::nonNull) // Filtra arestas nulas
                .map(a -> {
                    // Adiciona verificação para origem e destino nulos dentro da aresta
                    if (a.origem() != null && a.destino() != null) {
                        return String.format("(%d -> %d)", a.origem().id(), a.destino().id());
                    }
                    return "(Aresta Inválida)"; // Caso a aresta tenha vértices nulos
                })
                .collect(Collectors.joining(", "));
    }

    /**
     * Formata uma coleção de arestas COM PESO para exibição amigável.
     * Ex: (0 -5-> 1), (1 -10-> 2)
     */
    private String formatarArestasComPeso(Collection<Aresta> arestas) {
        if (arestas == null || arestas.isEmpty()) {
            return "Nenhuma";
        }
        return arestas.stream()
                .filter(Objects::nonNull) // Filtra arestas nulas
                .map(a -> {
                    // Adiciona verificação para origem e destino nulos dentro da aresta
                    if (a.origem() != null && a.destino() != null) {
                        // Usa %.1f para mostrar uma casa decimal no peso, se houver
                        return String.format("(%d -%.1f-> %d)", a.origem().id(), a.peso(), a.destino().id());
                    }
                    return "(Aresta Inválida)";
                })
                .collect(Collectors.joining(", "));
    }

    /**
     * Exibe uma mensagem de erro formatada na área de texto.
     */
    private void exibirErro(String mensagem) {
        txtAreaResultados.setText("--- ERRO ---\n" + mensagem);
    }
} // FIM DA CLASSE MainController