package org.example.interfacegrafica.painel;

import org.example.BenchmarkRunner.Estatisticas;
import org.example.BenchmarkRunner.ResultadoBenchmarkCompleto;
import org.example.dominio.Aluno;
import org.example.dominio.Pessoa;
import org.example.dominio.Professor;
import org.example.interfacegrafica.componentes.MenuLateral;
import org.example.interfacegrafica.controlador.GerenciadorRepositorio;
import org.example.interfacegrafica.painel.GraficosSwing.GraficoBarrasPanel;
import org.example.interfacegrafica.painel.GraficosSwing.GraficoDispersaoPanel;
import org.example.interfacegrafica.painel.GraficosSwing.GraficoRoscaPanel;
import org.example.interfacegrafica.painel.GraficosSwing.ItemGrafico;
import org.example.interfacegrafica.painel.GraficosSwing.PontoDispersao;
import org.example.repositorio.BoletimService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;

public class PainelDashboards extends JPanel {

    private static final Color COR_APROVADO = new Color(16, 185, 129);
    private static final Color COR_RECUPERACAO = new Color(245, 158, 11);
    private static final Color COR_REPROV_NOTA = new Color(239, 68, 68);
    private static final Color COR_REPROV_FALTA = new Color(139, 92, 246);

    private final GerenciadorRepositorio gerenciador;
    private final BoletimService boletimService = new BoletimService();
    private final Consumer<String> onNavegar;

    // Componentes Aba Acadêmica
    private final JComboBox<String> comboTurma;
    private final JComboBox<String> comboSituacao;
    private final JLabel lblKpiAlunos;
    private final JLabel lblKpiTaxaAprovacao;
    private final JLabel lblKpiMediaNota;
    private final JLabel lblKpiMediaFreq;
    private final JLabel lblKpiSalarioProf;
    private final GraficoRoscaPanel graficoSituacao;
    private final GraficoBarrasPanel graficoMediaTurmas;
    private final GraficoDispersaoPanel graficoDispersao;
    private boolean atualizandoFiltros = false;

    // Componentes Aba Benchmarks
    private ResultadoBenchmarkCompleto ultimoBenchmark;
    private final JComboBox<String> comboEtapaBench;
    private final JComboBox<String> comboCenarioBench;
    private final JComboBox<String> comboMetricaBench;
    private final JLabel lblBenchMelhorModo;
    private final JLabel lblBenchMaiorVazao;
    private final JLabel lblBenchMenorMediana;
    private final JLabel lblBenchMaxSpeedup;
    private final JLabel lblInsightBench;
    private final GraficoBarrasPanel graficoBenchPrincipal;
    private final GraficoBarrasPanel graficoBenchSpeedup;
    private boolean atualizandoCombosBench = false;

    public PainelDashboards(GerenciadorRepositorio gerenciador, Consumer<String> onNavegar) {
        this.gerenciador = gerenciador;
        this.onNavegar = onNavegar;

        setLayout(new BorderLayout());
        setBackground(new Color(248, 250, 252));

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(new Font("SansSerif", Font.BOLD, 12));

        // =====================================================================
        // ABA 1: DASHBOARD ACADÊMICO
        // =====================================================================
        JPanel abaAcademica = new JPanel(new BorderLayout(12, 12));
        abaAcademica.setBackground(new Color(248, 250, 252));
        abaAcademica.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barraFiltros.setBackground(Color.WHITE);
        barraFiltros.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        comboTurma = new JComboBox<>(new String[]{"Todas as Turmas"});
        comboSituacao = new JComboBox<>(new String[]{
                "Todas as Situações", "APROVADO", "RECUPERACAO", "REPROVADO POR NOTA", "REPROVADO POR FALTA"
        });
        JButton btnAtualizarAcad = new JButton("Atualizar Análise");
        btnAtualizarAcad.addActionListener(e -> atualizarDadosAcademicos());

        comboTurma.addActionListener(e -> {
            if (!atualizandoFiltros) atualizarDadosAcademicos();
        });
        comboSituacao.addActionListener(e -> {
            if (!atualizandoFiltros) atualizarDadosAcademicos();
        });

        barraFiltros.add(new JLabel("Turma:"));
        barraFiltros.add(comboTurma);
        barraFiltros.add(new JLabel("Situação:"));
        barraFiltros.add(comboSituacao);
        barraFiltros.add(btnAtualizarAcad);

        JPanel gridKpisAcad = new JPanel(new GridLayout(1, 5, 10, 0));
        gridKpisAcad.setOpaque(false);

        lblKpiAlunos = new JLabel("0");
        lblKpiTaxaAprovacao = new JLabel("—");
        lblKpiMediaNota = new JLabel("—");
        lblKpiMediaFreq = new JLabel("—");
        lblKpiSalarioProf = new JLabel("—");

        gridKpisAcad.add(criarKpiCard("Alunos Filtrados", lblKpiAlunos, new Color(37, 99, 235)));
        gridKpisAcad.add(criarKpiCard("Taxa de Aprovação", lblKpiTaxaAprovacao, COR_APROVADO));
        gridKpisAcad.add(criarKpiCard("Média das Notas", lblKpiMediaNota, COR_RECUPERACAO));
        gridKpisAcad.add(criarKpiCard("Frequência Média", lblKpiMediaFreq, new Color(14, 165, 233)));
        gridKpisAcad.add(criarKpiCard("Média Salarial Docentes", lblKpiSalarioProf, COR_REPROV_FALTA));

        JPanel topoAcademico = new JPanel(new BorderLayout(0, 10));
        topoAcademico.setOpaque(false);
        topoAcademico.add(barraFiltros, BorderLayout.NORTH);
        topoAcademico.add(gridKpisAcad, BorderLayout.SOUTH);

        JPanel gridGraficosAcad = new JPanel(new GridLayout(1, 3, 12, 0));
        gridGraficosAcad.setOpaque(false);

        graficoSituacao = new GraficoRoscaPanel("Distribuição por Situação (BoletimService)");
        graficoMediaTurmas = new GraficoBarrasPanel("Média de Notas por Turma", true);
        graficoDispersao = new GraficoDispersaoPanel("Correlação: Nota × Frequência");

        gridGraficosAcad.add(graficoSituacao);
        gridGraficosAcad.add(graficoMediaTurmas);
        gridGraficosAcad.add(graficoDispersao);

        abaAcademica.add(topoAcademico, BorderLayout.NORTH);
        abaAcademica.add(gridGraficosAcad, BorderLayout.CENTER);

        // =====================================================================
        // ABA 2: DASHBOARD DE BENCHMARKS (SEQUENCIAL vs LOCKS vs PEKKO ATORES)
        // =====================================================================
        JPanel abaBench = new JPanel(new BorderLayout(12, 12));
        abaBench.setBackground(new Color(248, 250, 252));
        abaBench.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel barraBench = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        barraBench.setBackground(Color.WHITE);
        barraBench.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        comboEtapaBench = new JComboBox<>(new String[]{
                "Etapa 3 — Repositório (Locks vs. Atores)",
                "Etapa 1 — Geração de CSV",
                "Etapa 2 — Leitura e Parsing CSV"
        });
        comboCenarioBench = new JComboBox<>(new String[]{"Execute o Benchmark primeiro"});
        comboMetricaBench = new JComboBox<>(new String[]{
                "Vazão (ops/s ou linhas/s)",
                "Tempo Mediano (ms) — menor é melhor",
                "Speedup (x vs. Sequencial)",
                "Eficiência Paralela (%)"
        });

        JButton btnIrBenchmark = new JButton("Ir para Execução de Benchmarks");
        btnIrBenchmark.setBackground(new Color(37, 99, 235));
        btnIrBenchmark.setForeground(Color.WHITE);
        btnIrBenchmark.addActionListener(e -> {
            if (onNavegar != null) onNavegar.accept(MenuLateral.TELA_BENCHMARKS);
        });

        comboEtapaBench.addActionListener(e -> {
            if (!atualizandoCombosBench) atualizarCenariosBenchmark();
        });
        comboCenarioBench.addActionListener(e -> {
            if (!atualizandoCombosBench) atualizarGraficosBenchmark();
        });
        comboMetricaBench.addActionListener(e -> {
            if (!atualizandoCombosBench) atualizarGraficosBenchmark();
        });

        barraBench.add(new JLabel("Etapa:"));
        barraBench.add(comboEtapaBench);
        barraBench.add(new JLabel("Volume:"));
        barraBench.add(comboCenarioBench);
        barraBench.add(new JLabel("Métrica:"));
        barraBench.add(comboMetricaBench);
        barraBench.add(btnIrBenchmark);

        JPanel gridKpisBench = new JPanel(new GridLayout(1, 4, 10, 0));
        gridKpisBench.setOpaque(false);

        lblBenchMelhorModo = new JLabel("—");
        lblBenchMaiorVazao = new JLabel("—");
        lblBenchMenorMediana = new JLabel("—");
        lblBenchMaxSpeedup = new JLabel("—");

        gridKpisBench.add(criarKpiCard("Melhor Execução (Vazão)", lblBenchMelhorModo, new Color(37, 99, 235)));
        gridKpisBench.add(criarKpiCard("Pico de Vazão", lblBenchMaiorVazao, COR_APROVADO));
        gridKpisBench.add(criarKpiCard("Menor Tempo Mediano", lblBenchMenorMediana, new Color(14, 165, 233)));
        gridKpisBench.add(criarKpiCard("Maior Speedup", lblBenchMaxSpeedup, COR_REPROV_FALTA));

        JPanel topoBench = new JPanel(new BorderLayout(0, 10));
        topoBench.setOpaque(false);
        topoBench.add(barraBench, BorderLayout.NORTH);
        topoBench.add(gridKpisBench, BorderLayout.SOUTH);

        JPanel gridGraficosBench = new JPanel(new GridLayout(1, 2, 12, 0));
        gridGraficosBench.setOpaque(false);

        graficoBenchPrincipal = new GraficoBarrasPanel("Comparativo por Configuração de Execução", true);
        graficoBenchSpeedup = new GraficoBarrasPanel("Speedup Relativo ao Sequencial (x)", false);

        gridGraficosBench.add(graficoBenchPrincipal);
        gridGraficosBench.add(graficoBenchSpeedup);

        lblInsightBench = new JLabel("Nenhum benchmark executado ainda nesta sessão. Clique em 'Ir para Execução de Benchmarks' para gerar os gráficos.");
        lblInsightBench.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInsightBench.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        lblInsightBench.setOpaque(true);
        lblInsightBench.setBackground(Color.WHITE);

        abaBench.add(topoBench, BorderLayout.NORTH);
        abaBench.add(gridGraficosBench, BorderLayout.CENTER);
        abaBench.add(lblInsightBench, BorderLayout.SOUTH);

        abas.addTab("Dashboard Acadêmico (CSV)", abaAcademica);
        abas.addTab("Dashboard de Benchmarks (Concorrência)", abaBench);

        add(abas, BorderLayout.CENTER);
    }

    private JPanel criarKpiCard(String titulo, JLabel lblValor, Color corDestaque) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(4, 1, 1, 1, corDestaque),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitulo.setForeground(new Color(100, 116, 139));

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblValor.setForeground(new Color(15, 23, 42));

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public void registrarResultadoBenchmark(ResultadoBenchmarkCompleto resultado) {
        this.ultimoBenchmark = resultado;
        atualizarCenariosBenchmark();
    }

    public void atualizarDadosAcademicos() {
        String turmaSelecionada = (String) comboTurma.getSelectedItem();
        String situacaoSelecionada = (String) comboSituacao.getSelectedItem();

        SwingWorker<DadosAcademicosAgregados, Void> worker = new SwingWorker<>() {
            @Override
            protected DadosAcademicosAgregados doInBackground() {
                List<Pessoa> todos = gerenciador.getRepositorio().listarTodos();
                TreeSet<String> turmasUnicas = new TreeSet<>();
                List<Aluno> alunosFiltrados = new ArrayList<>();
                double somaSalarios = 0.0;
                int qtdProf = 0;

                for (Pessoa p : todos) {
                    if (p instanceof Aluno a) {
                        turmasUnicas.add(a.getTurma());
                        String sit = boletimService.verificarSituacao(a);

                        boolean matchTurma = (turmaSelecionada == null || "Todas as Turmas".equals(turmaSelecionada)
                                || a.getTurma().equals(turmaSelecionada));
                        boolean matchSit = (situacaoSelecionada == null || "Todas as Situações".equals(situacaoSelecionada)
                                || sit.equals(situacaoSelecionada));

                        if (matchTurma && matchSit) {
                            alunosFiltrados.add(a);
                        }
                    } else if (p instanceof Professor prof) {
                        somaSalarios += prof.getSalario();
                        qtdProf++;
                    }
                }

                int aprovados = 0;
                int recuperacao = 0;
                int reprovNota = 0;
                int reprovFalta = 0;
                double somaNotas = 0.0;
                long somaFreq = 0L;

                Map<String, double[]> somaEContagemTurma = new LinkedHashMap<>();

                for (Aluno a : alunosFiltrados) {
                    String sit = boletimService.verificarSituacao(a);
                    switch (sit) {
                        case "APROVADO" -> aprovados++;
                        case "RECUPERACAO" -> recuperacao++;
                        case "REPROVADO POR FALTA" -> reprovFalta++;
                        default -> reprovNota++;
                    }

                    somaNotas += a.getNota();
                    somaFreq += a.getFrequencia();

                    somaEContagemTurma.computeIfAbsent(a.getTurma(), k -> new double[2]);
                    somaEContagemTurma.get(a.getTurma())[0] += a.getNota();
                    somaEContagemTurma.get(a.getTurma())[1] += 1.0;
                }

                // Itens do Gráfico de Rosca
                List<ItemGrafico> itensRosca = new ArrayList<>();
                if (!alunosFiltrados.isEmpty()) {
                    int total = alunosFiltrados.size();
                    itensRosca.add(new ItemGrafico("Aprovado", aprovados, COR_APROVADO,
                            String.format(Locale.US, "APROVADO: %d aluno(s) (%.1f%%)", aprovados, (aprovados * 100.0) / total)));
                    itensRosca.add(new ItemGrafico("Recuperação", recuperacao, COR_RECUPERACAO,
                            String.format(Locale.US, "RECUPERACAO: %d aluno(s) (%.1f%%)", recuperacao, (recuperacao * 100.0) / total)));
                    itensRosca.add(new ItemGrafico("Reprov. Nota", reprovNota, COR_REPROV_NOTA,
                            String.format(Locale.US, "REPROVADO POR NOTA: %d aluno(s) (%.1f%%)", reprovNota, (reprovNota * 100.0) / total)));
                    itensRosca.add(new ItemGrafico("Reprov. Falta", reprovFalta, COR_REPROV_FALTA,
                            String.format(Locale.US, "REPROVADO POR FALTA: %d aluno(s) (%.1f%%)", reprovFalta, (reprovFalta * 100.0) / total)));
                }

                // Top 12 turmas por média no Gráfico de Barras
                List<ItemGrafico> itensTurma = somaEContagemTurma.entrySet().stream()
                        .map(entry -> {
                            double media = entry.getValue()[0] / entry.getValue()[1];
                            int qtd = (int) entry.getValue()[1];
                            Color cor = media >= BoletimService.MEDIA_APROVACAO
                                    ? COR_APROVADO
                                    : (media >= BoletimService.MEDIA_RECUPERACAO ? COR_RECUPERACAO : COR_REPROV_NOTA);
                            return new ItemGrafico(
                                    entry.getKey(),
                                    media,
                                    cor,
                                    String.format(Locale.US, "%s • Média: %.2f (%d aluno(s))", entry.getKey(), media, qtd)
                            );
                        })
                        .sorted(Comparator.comparingDouble((ItemGrafico i) -> i.valor).reversed())
                        .limit(12)
                        .toList();

                // Amostragem até 1.500 pontos para manter o Scatter Plot instantâneo em CSVs grandes
                List<PontoDispersao> pontos = new ArrayList<>();
                int passo = Math.max(1, alunosFiltrados.size() / 1500);
                for (int i = 0; i < alunosFiltrados.size(); i += passo) {
                    Aluno a = alunosFiltrados.get(i);
                    String sit = boletimService.verificarSituacao(a);
                    Color cor = switch (sit) {
                        case "APROVADO" -> COR_APROVADO;
                        case "RECUPERACAO" -> COR_RECUPERACAO;
                        case "REPROVADO POR FALTA" -> COR_REPROV_FALTA;
                        default -> COR_REPROV_NOTA;
                    };
                    String tip = String.format(Locale.US,
                            "%s (ID %d • %s) | Nota: %.2f | Freq: %d%% | %s",
                            a.getNome(), a.getId(), a.getTurma(), a.getNota(), a.getFrequencia(), sit);
                    pontos.add(new PontoDispersao(a.getFrequencia(), a.getNota(), cor, tip));
                }

                DadosAcademicosAgregados res = new DadosAcademicosAgregados();
                res.turmas = new ArrayList<>(turmasUnicas);
                res.totalAlunos = alunosFiltrados.size();
                res.taxaAprovacao = alunosFiltrados.isEmpty() ? 0.0 : (aprovados * 100.0) / alunosFiltrados.size();
                res.mediaNotas = alunosFiltrados.isEmpty() ? 0.0 : somaNotas / alunosFiltrados.size();
                res.mediaFrequencia = alunosFiltrados.isEmpty() ? 0.0 : (double) somaFreq / alunosFiltrados.size();
                res.mediaSalarioProf = (qtdProf == 0) ? -1.0 : somaSalarios / qtdProf;
                res.itensRosca = itensRosca;
                res.itensTurma = itensTurma;
                res.pontosDispersao = pontos;
                return res;
            }

            @Override
            protected void done() {
                try {
                    DadosAcademicosAgregados d = get();

                    atualizandoFiltros = true;
                    String anterior = (String) comboTurma.getSelectedItem();
                    comboTurma.removeAllItems();
                    comboTurma.addItem("Todas as Turmas");
                    for (String t : d.turmas) {
                        comboTurma.addItem(t);
                    }
                    if (anterior != null) {
                        comboTurma.setSelectedItem(anterior);
                    }
                    atualizandoFiltros = false;

                    lblKpiAlunos.setText(String.valueOf(d.totalAlunos));
                    lblKpiTaxaAprovacao.setText(d.totalAlunos == 0 ? "—" : String.format(Locale.US, "%.1f%%", d.taxaAprovacao));
                    lblKpiMediaNota.setText(d.totalAlunos == 0 ? "—" : String.format(Locale.US, "%.2f", d.mediaNotas));
                    lblKpiMediaFreq.setText(d.totalAlunos == 0 ? "—" : String.format(Locale.US, "%.1f%%", d.mediaFrequencia));
                    lblKpiSalarioProf.setText(d.mediaSalarioProf < 0 ? "—" : String.format(Locale.US, "R$ %.2f", d.mediaSalarioProf));

                    graficoSituacao.atualizarDados("Distribuição por Situação (BoletimService)", d.itensRosca);
                    graficoMediaTurmas.atualizarDados("Média de Notas por Turma (Top 12)", "pts", d.itensTurma);
                    graficoDispersao.atualizarDados("Correlação: Nota × Frequência", d.pontosDispersao);
                } catch (Exception ignored) {
                    atualizandoFiltros = false;
                }
            }
        };
        worker.execute();
    }

    private void atualizarCenariosBenchmark() {
        atualizandoCombosBench = true;
        comboCenarioBench.removeAllItems();

        List<Estatisticas> listaEtapa = obterListaEtapaSelecionada();
        if (listaEtapa.isEmpty()) {
            comboCenarioBench.addItem("Sem dados para esta etapa");
            atualizandoCombosBench = false;
            atualizarGraficosBenchmark();
            return;
        }

        TreeSet<String> cenarios = new TreeSet<>();
        for (Estatisticas e : listaEtapa) {
            cenarios.add(e.cenario);
        }
        for (String c : cenarios) {
            comboCenarioBench.addItem(c);
        }
        atualizandoCombosBench = false;
        atualizarGraficosBenchmark();
    }

    private void atualizarGraficosBenchmark() {
        List<Estatisticas> listaEtapa = obterListaEtapaSelecionada();
        String cenarioSelecionado = (String) comboCenarioBench.getSelectedItem();
        int idxMetrica = comboMetricaBench.getSelectedIndex();

        if (listaEtapa.isEmpty() || cenarioSelecionado == null) {
            lblBenchMelhorModo.setText("—");
            lblBenchMaiorVazao.setText("—");
            lblBenchMenorMediana.setText("—");
            lblBenchMaxSpeedup.setText("—");
            graficoBenchPrincipal.atualizarDados("Comparativo por Configuração", "", List.of());
            graficoBenchSpeedup.atualizarDados("Speedup Relativo (x)", "x", List.of());
            return;
        }

        List<Estatisticas> filtrados = listaEtapa.stream()
                .filter(e -> e.cenario.equals(cenarioSelecionado))
                .toList();

        if (filtrados.isEmpty()) return;

        Estatisticas melhorVazao = filtrados.stream()
                .max(Comparator.comparingDouble(e -> e.throughputPorSeg))
                .orElse(filtrados.get(0));
        Estatisticas menorMediana = filtrados.stream()
                .min(Comparator.comparingDouble(e -> e.medianaMs))
                .orElse(filtrados.get(0));
        Estatisticas maiorSpeedup = filtrados.stream()
                .max(Comparator.comparingDouble(e -> e.speedup))
                .orElse(filtrados.get(0));

        lblBenchMelhorModo.setText(melhorVazao.modo);
        lblBenchMaiorVazao.setText(String.format(Locale.US, "%.0f %s", melhorVazao.throughputPorSeg, melhorVazao.unidadeCarga));
        lblBenchMenorMediana.setText(String.format(Locale.US, "%.2f ms (%s)", menorMediana.medianaMs, menorMediana.modo));
        lblBenchMaxSpeedup.setText(String.format(Locale.US, "%.2fx (%s)", maiorSpeedup.speedup, maiorSpeedup.modo));

        List<ItemGrafico> barrasPrincipais = new ArrayList<>();
        List<ItemGrafico> barrasSpeedup = new ArrayList<>();

        for (Estatisticas e : filtrados) {
            Color cor = escolherCorModo(e.modo);
            double valorMetrica = switch (idxMetrica) {
                case 1 -> e.medianaMs;
                case 2 -> e.speedup;
                case 3 -> e.eficienciaPct;
                default -> e.throughputPorSeg;
            };
            String unidade = switch (idxMetrica) {
                case 1 -> "ms";
                case 2 -> "x";
                case 3 -> "%";
                default -> e.unidadeCarga;
            };

            String tip = String.format(Locale.US,
                    "%s | Média: %.2f ms | Mediana: %.2f ms | Vazão: %.0f %s | Speedup: %.2fx (Eficiência: %.1f%%)",
                    e.modo, e.mediaMs, e.medianaMs, e.throughputPorSeg, e.unidadeCarga, e.speedup, e.eficienciaPct);

            barrasPrincipais.add(new ItemGrafico(e.modo, valorMetrica, cor, tip));
            barrasSpeedup.add(new ItemGrafico(e.modo, e.speedup, cor,
                    String.format(Locale.US, "%s: Speedup %.2fx (Eficiência %.1f%%)", e.modo, e.speedup, e.eficienciaPct)));
        }

        String tituloMetrica = (String) comboMetricaBench.getSelectedItem();
        String unidadePrincipal = switch (idxMetrica) {
            case 1 -> "ms";
            case 2 -> "x";
            case 3 -> "%";
            default -> filtrados.get(0).unidadeCarga;
        };

        graficoBenchPrincipal.atualizarDados(cenarioSelecionado + " — " + tituloMetrica, unidadePrincipal, barrasPrincipais);
        graficoBenchSpeedup.atualizarDados("Speedup vs. Baseline Sequencial", "x", barrasSpeedup);

        lblInsightBench.setText(String.format(Locale.US,
                "Resumo (%s): '%s' atingiu o melhor desempenho com %.0f %s (mediana de %.2f ms e speedup de %.2fx frente ao sequencial).",
                cenarioSelecionado, melhorVazao.modo, melhorVazao.throughputPorSeg, melhorVazao.unidadeCarga,
                melhorVazao.medianaMs, melhorVazao.speedup));
    }

    private List<Estatisticas> obterListaEtapaSelecionada() {
        if (ultimoBenchmark == null) return List.of();
        return switch (comboEtapaBench.getSelectedIndex()) {
            case 1 -> ultimoBenchmark.etapa1Geracao;
            case 2 -> ultimoBenchmark.etapa2Leitura;
            default -> ultimoBenchmark.etapa3Repositorio;
        };
    }

    private Color escolherCorModo(String modo) {
        if (modo.startsWith("Sequencial")) return new Color(100, 116, 139);
        if (modo.startsWith("Locks")) return new Color(37, 99, 235);
        if (modo.startsWith("Atores")) return new Color(139, 92, 246);
        return new Color(16, 185, 129);
    }

    private static class DadosAcademicosAgregados {
        List<String> turmas = List.of();
        int totalAlunos;
        double taxaAprovacao;
        double mediaNotas;
        double mediaFrequencia;
        double mediaSalarioProf;
        List<ItemGrafico> itensRosca = List.of();
        List<ItemGrafico> itensTurma = List.of();
        List<PontoDispersao> pontosDispersao = List.of();
    }
}