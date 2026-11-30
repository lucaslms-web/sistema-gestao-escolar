package org.example.interfacegrafica.painel;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class GraficosSwing {

    private GraficosSwing() {
    }

    public static class ItemGrafico {
        public final String rotulo;
        public final double valor;
        public final Color cor;
        public final String detalheTooltip;

        public ItemGrafico(String rotulo, double valor, Color cor, String detalheTooltip) {
            this.rotulo = rotulo;
            this.valor = valor;
            this.cor = cor;
            this.detalheTooltip = detalheTooltip;
        }
    }

    public static class PontoDispersao {
        public final double x;
        public final double y;
        public final Color cor;
        public final String tooltip;

        public PontoDispersao(double x, double y, Color cor, String tooltip) {
            this.x = x;
            this.y = y;
            this.cor = cor;
            this.tooltip = tooltip;
        }
    }

    // =========================================================================
    // 1. GRÁFICO DE BARRAS INTERATIVO (HORIZONTAL OU VERTICAL)
    // =========================================================================
    public static class GraficoBarrasPanel extends JPanel {
        private String titulo;
        private String unidade = "";
        private boolean horizontal;
        private List<ItemGrafico> itens = new ArrayList<>();
        private final List<Shape> areasInterativas = new ArrayList<>();
        private int indiceHover = -1;

        public GraficoBarrasPanel(String titulo, boolean horizontal) {
            this.titulo = titulo;
            this.horizontal = horizontal;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
            setToolTipText("");

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int novoHover = -1;
                    for (int i = 0; i < areasInterativas.size(); i++) {
                        if (areasInterativas.get(i).contains(e.getPoint())) {
                            novoHover = i;
                            break;
                        }
                    }
                    if (novoHover != indiceHover) {
                        indiceHover = novoHover;
                        if (indiceHover >= 0 && indiceHover < itens.size()) {
                            setToolTipText(itens.get(indiceHover).detalheTooltip);
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });
        }

        public void atualizarDados(String novoTitulo, String unidade, List<ItemGrafico> novosItens) {
            this.titulo = novoTitulo;
            this.unidade = (unidade == null) ? "" : unidade;
            this.itens = (novosItens == null) ? new ArrayList<>() : novosItens;
            this.indiceHover = -1;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            areasInterativas.clear();
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(30, 41, 59));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(titulo, 16, 24);

            if (itens.isEmpty()) {
                desenharEstadoVazio(g2, w, h, "Sem dados para exibir neste gráfico.");
                g2.dispose();
                return;
            }

            double maxValor = itens.stream().mapToDouble(i -> i.valor).max().orElse(1.0);
            if (maxValor <= 0) maxValor = 1.0;

            if (horizontal) {
                desenharBarrasHorizontais(g2, w, h, maxValor);
            } else {
                desenharBarrasVerticais(g2, w, h, maxValor);
            }

            g2.dispose();
        }

        private void desenharBarrasHorizontais(Graphics2D g2, int w, int h, double maxValor) {
            int margemEsq = 155;
            int margemDir = 85;
            int margemSup = 42;
            int margemInf = 20;

            int areaW = Math.max(60, w - margemEsq - margemDir);
            int areaH = Math.max(40, h - margemSup - margemInf);
            int n = itens.size();
            int passo = Math.max(24, areaH / Math.max(1, n));
            int alturaBarra = Math.max(12, Math.min(28, (int) (passo * 0.65)));

            FontMetrics fm = g2.getFontMetrics(new Font("SansSerif", Font.PLAIN, 11));

            for (int i = 0; i < n; i++) {
                ItemGrafico item = itens.get(i);
                int y = margemSup + i * passo + (passo - alturaBarra) / 2;
                if (y + alturaBarra > h - 8) break;

                g2.setColor(new Color(241, 245, 249));
                g2.fillRoundRect(margemEsq, y, areaW, alturaBarra, 6, 6);

                int larguraBarra = (int) Math.round((item.valor / maxValor) * areaW);
                larguraBarra = Math.max(larguraBarra, item.valor > 0 ? 4 : 0);

                Color corBarra = (i == indiceHover) ? item.cor.darker() : item.cor;
                g2.setColor(corBarra);
                Rectangle2D rect = new Rectangle2D.Double(margemEsq, y, larguraBarra, alturaBarra);
                g2.fillRoundRect(margemEsq, y, larguraBarra, alturaBarra, 6, 6);
                areasInterativas.add(new Rectangle2D.Double(margemEsq, y, areaW, alturaBarra));

                // Rótulo à esquerda
                g2.setColor(new Color(51, 65, 85));
                g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                String rotulo = truncarTexto(item.rotulo, fm, margemEsq - 22);
                g2.drawString(rotulo, 16, y + alturaBarra / 2 + 4);

                // Valor à direita
                g2.setColor(new Color(15, 23, 42));
                g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
                String textoValor = formatarNumero(item.valor) + (unidade.isEmpty() ? "" : " " + unidade);
                g2.drawString(textoValor, margemEsq + larguraBarra + 8, y + alturaBarra / 2 + 4);
            }
        }

        private void desenharBarrasVerticais(Graphics2D g2, int w, int h, double maxValor) {
            int margemEsq = 52;
            int margemDir = 20;
            int margemSup = 46;
            int margemInf = 48;

            int areaW = Math.max(80, w - margemEsq - margemDir);
            int areaH = Math.max(60, h - margemSup - margemInf);

            // Linhas de grade horizontais
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            for (int step = 0; step <= 4; step++) {
                int yGrid = margemSup + areaH - (step * areaH / 4);
                g2.setColor(new Color(226, 232, 240));
                g2.drawLine(margemEsq, yGrid, margemEsq + areaW, yGrid);

                double valGrid = (maxValor * step) / 4.0;
                g2.setColor(new Color(100, 116, 139));
                g2.drawString(formatarNumero(valGrid), 10, yGrid + 4);
            }

            int n = itens.size();
            int slotW = Math.max(20, areaW / Math.max(1, n));
            int barraW = Math.max(14, Math.min(46, (int) (slotW * 0.6)));
            FontMetrics fm = g2.getFontMetrics();

            for (int i = 0; i < n; i++) {
                ItemGrafico item = itens.get(i);
                int xCentro = margemEsq + i * slotW + slotW / 2;
                int xBarra = xCentro - barraW / 2;
                int alturaBarra = (int) Math.round((item.valor / maxValor) * areaH);
                int yBarra = margemSup + areaH - alturaBarra;

                Color corBarra = (i == indiceHover) ? item.cor.darker() : item.cor;
                g2.setColor(corBarra);
                g2.fillRoundRect(xBarra, yBarra, barraW, alturaBarra, 6, 6);
                areasInterativas.add(new Rectangle2D.Double(xBarra, margemSup, barraW, areaH));

                // Valor no topo da barra
                g2.setColor(new Color(15, 23, 42));
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                String valStr = formatarNumero(item.valor);
                int valW = fm.stringWidth(valStr);
                g2.drawString(valStr, xCentro - valW / 2, Math.max(margemSup - 4, yBarra - 4));

                // Rótulo no eixo X
                g2.setColor(new Color(51, 65, 85));
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                String rot = truncarTexto(item.rotulo, fm, slotW - 4);
                int rotW = fm.stringWidth(rot);
                g2.drawString(rot, xCentro - rotW / 2, margemSup + areaH + 16);
            }
        }
    }

    // =========================================================================
    // 2. GRÁFICO DE ROSCA INTERATIVO (DISTRIBUIÇÃO POR CATEGORIA)
    // =========================================================================
    public static class GraficoRoscaPanel extends JPanel {
        private String titulo;
        private List<ItemGrafico> itens = new ArrayList<>();
        private final List<Shape> fatias = new ArrayList<>();
        private int indiceHover = -1;

        public GraficoRoscaPanel(String titulo) {
            this.titulo = titulo;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
            setToolTipText("");

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int novo = -1;
                    for (int i = 0; i < fatias.size(); i++) {
                        if (fatias.get(i).contains(e.getPoint())) {
                            novo = i;
                            break;
                        }
                    }
                    if (novo != indiceHover) {
                        indiceHover = novo;
                        if (indiceHover >= 0 && indiceHover < itens.size()) {
                            setToolTipText(itens.get(indiceHover).detalheTooltip);
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });
        }

        public void atualizarDados(String novoTitulo, List<ItemGrafico> novosItens) {
            this.titulo = novoTitulo;
            this.itens = (novosItens == null) ? new ArrayList<>() : novosItens;
            this.indiceHover = -1;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            fatias.clear();
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(30, 41, 59));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(titulo, 16, 24);

            double total = itens.stream().mapToDouble(i -> i.valor).sum();
            if (itens.isEmpty() || total <= 0) {
                desenharEstadoVazio(g2, w, h, "Sem registros para calcular proporção.");
                g2.dispose();
                return;
            }

            int diametro = Math.max(90, Math.min(h - 70, w / 2 - 20));
            int xRosca = 24;
            int yRosca = 42 + Math.max(0, (h - 56 - diametro) / 2);

            double anguloInicial = 90.0;
            for (int i = 0; i < itens.size(); i++) {
                ItemGrafico item = itens.get(i);
                double extensao = -(item.valor / total) * 360.0;
                int offset = (i == indiceHover) ? 4 : 0;

                Arc2D.Double arco = new Arc2D.Double(
                        xRosca - offset, yRosca - offset,
                        diametro + offset * 2, diametro + offset * 2,
                        anguloInicial, extensao, Arc2D.PIE
                );
                g2.setColor(item.cor);
                g2.fill(arco);
                fatias.add(arco);

                anguloInicial += extensao;
            }

            // Círculo interno para formar a rosca
            int furo = (int) (diametro * 0.56);
            int xFuro = xRosca + (diametro - furo) / 2;
            int yFuro = yRosca + (diametro - furo) / 2;
            g2.setColor(Color.WHITE);
            g2.fillOval(xFuro, yFuro, furo, furo);

            // Total central
            g2.setColor(new Color(15, 23, 42));
            g2.setFont(new Font("SansSerif", Font.BOLD, 16));
            String totalStr = String.valueOf((long) total);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(totalStr, xRosca + (diametro - fm.stringWidth(totalStr)) / 2, yRosca + diametro / 2 + 4);

            // Legenda lateral
            int xLegenda = xRosca + diametro + 22;
            int yLegenda = yRosca + 12;
            for (int i = 0; i < itens.size(); i++) {
                ItemGrafico item = itens.get(i);
                double pct = (item.valor / total) * 100.0;

                g2.setColor(item.cor);
                g2.fillRoundRect(xLegenda, yLegenda - 10, 12, 12, 4, 4);

                g2.setColor(i == indiceHover ? new Color(15, 23, 42) : new Color(51, 65, 85));
                g2.setFont(new Font("SansSerif", i == indiceHover ? Font.BOLD : Font.PLAIN, 11));
                String linha = String.format(Locale.US, "%s: %.0f (%.1f%%)", item.rotulo, item.valor, pct);
                g2.drawString(linha, xLegenda + 18, yLegenda);

                yLegenda += 24;
            }

            g2.dispose();
        }
    }

    // =========================================================================
    // 3. GRÁFICO DE DISPERSÃO INTERATIVO (NOTA x FREQUÊNCIA COM LINHAS DE CORTE)
    // =========================================================================
    public static class GraficoDispersaoPanel extends JPanel {
        private String titulo;
        private List<PontoDispersao> pontos = new ArrayList<>();
        private final List<Shape> circulos = new ArrayList<>();
        private int indiceHover = -1;

        public GraficoDispersaoPanel(String titulo) {
            this.titulo = titulo;
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
            setToolTipText("");

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int novo = -1;
                    for (int i = 0; i < circulos.size(); i++) {
                        if (circulos.get(i).contains(e.getPoint())) {
                            novo = i;
                            break;
                        }
                    }
                    if (novo != indiceHover) {
                        indiceHover = novo;
                        if (indiceHover >= 0 && indiceHover < pontos.size()) {
                            setToolTipText(pontos.get(indiceHover).tooltip);
                        } else {
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });
        }

        public void atualizarDados(String novoTitulo, List<PontoDispersao> novosPontos) {
            this.titulo = novoTitulo;
            this.pontos = (novosPontos == null) ? new ArrayList<>() : novosPontos;
            this.indiceHover = -1;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            circulos.clear();
            int w = getWidth();
            int h = getHeight();

            g2.setColor(new Color(30, 41, 59));
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString(titulo, 16, 24);

            if (pontos.isEmpty()) {
                desenharEstadoVazio(g2, w, h, "Sem alunos para exibir no gráfico de dispersão.");
                g2.dispose();
                return;
            }

            int margemEsq = 48;
            int margemDir = 24;
            int margemSup = 42;
            int margemInf = 38;

            int areaW = Math.max(80, w - margemEsq - margemDir);
            int areaH = Math.max(60, h - margemSup - margemInf);

            // Fundo da área plotável
            g2.setColor(new Color(248, 250, 252));
            g2.fillRect(margemEsq, margemSup, areaW, areaH);
            g2.setColor(new Color(203, 213, 225));
            g2.drawRect(margemEsq, margemSup, areaW, areaH);

            // Linhas de corte do BoletimService (Frequência 75%, Nota 7.0 e Nota 5.0)
            BasicStroke tracejado = new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5}, 0);
            g2.setStroke(tracejado);

            int xFreq75 = margemEsq + (int) Math.round(0.75 * areaW);
            g2.setColor(new Color(220, 38, 38, 150));
            g2.drawLine(xFreq75, margemSup, xFreq75, margemSup + areaH);

            int yNota7 = margemSup + areaH - (int) Math.round((7.0 / 10.0) * areaH);
            g2.setColor(new Color(22, 163, 74, 150));
            g2.drawLine(margemEsq, yNota7, margemEsq + areaW, yNota7);

            int yNota5 = margemSup + areaH - (int) Math.round((5.0 / 10.0) * areaH);
            g2.setColor(new Color(217, 119, 6, 150));
            g2.drawLine(margemEsq, yNota5, margemEsq + areaW, yNota5);

            g2.setStroke(new BasicStroke(1.0f));
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.setColor(new Color(100, 116, 139));
            g2.drawString("Freq. 75%", Math.min(w - 55, xFreq75 + 4), margemSup + 12);
            g2.drawString("Nota 7.0", margemEsq + 4, yNota7 - 3);
            g2.drawString("Nota 5.0", margemEsq + 4, yNota5 - 3);
            g2.drawString("Frequência (0% a 100%)", margemEsq + areaW / 2 - 55, h - 10);
            g2.drawString("10.0", 14, margemSup + 10);
            g2.drawString("0.0", 20, margemSup + areaH);

            // Plotar pontos
            for (int i = 0; i < pontos.size(); i++) {
                PontoDispersao p = pontos.get(i);
                int px = margemEsq + (int) Math.round((p.x / 100.0) * areaW);
                int py = margemSup + areaH - (int) Math.round((p.y / 10.0) * areaH);
                int raio = (i == indiceHover) ? 6 : 4;

                Ellipse2D.Double circulo = new Ellipse2D.Double(px - raio, py - raio, raio * 2, raio * 2);
                g2.setColor(p.cor);
                g2.fill(circulo);
                if (i == indiceHover) {
                    g2.setColor(Color.BLACK);
                    g2.draw(circulo);
                }
                circulos.add(new Ellipse2D.Double(px - 6, py - 6, 12, 12));
            }

            g2.dispose();
        }
    }

    private static void desenharEstadoVazio(Graphics2D g2, int w, int h, String mensagem) {
        g2.setColor(new Color(148, 163, 184));
        g2.setFont(new Font("SansSerif", Font.ITALIC, 12));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(mensagem, Math.max(16, (w - fm.stringWidth(mensagem)) / 2), h / 2);
    }

    private static String truncarTexto(String texto, FontMetrics fm, int larguraMax) {
        if (texto == null) return "";
        if (fm.stringWidth(texto) <= larguraMax) return texto;
        String atual = texto;
        while (atual.length() > 3 && fm.stringWidth(atual + "...") > larguraMax) {
            atual = atual.substring(0, atual.length() - 1);
        }
        return atual + "...";
    }

    private static String formatarNumero(double valor) {
        if (valor >= 1_000_000) {
            return String.format(Locale.US, "%.2fM", valor / 1_000_000.0);
        }
        if (valor >= 10_000) {
            return String.format(Locale.US, "%.1fk", valor / 1_000.0);
        }
        if (Math.abs(valor - Math.rint(valor)) < 0.001) {
            return String.format(Locale.US, "%.0f", valor);
        }
        return String.format(Locale.US, "%.2f", valor);
    }
}