package com.kds.consenso;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.Color;
import java.awt.Font;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Gráfica de acuerdo y decisión correcta frente al número de nodos bizantinos. */
public final class GraficaResultados {

    private GraficaResultados() {
    }

    public static void guardar(List<ResultadoRonda> rondas, Path destino) throws IOException {
        DefaultCategoryDataset datos = new DefaultCategoryDataset();
        for (int fallas = 0; fallas <= 2; fallas++) {
            final int f = fallas;
            int total = contar(rondas, f);
            int acuerdo = (int) rondas.stream()
                    .filter(ronda -> ronda.fallasBizantinas() == f && ronda.honestosCoinciden())
                    .count();
            int correctas = (int) rondas.stream()
                    .filter(ronda -> ronda.fallasBizantinas() == f && ronda.decisionCorrecta())
                    .count();
            String categoria = fallas + " bizantinos";
            datos.addValue(acuerdo, "Honestos de acuerdo", categoria);
            datos.addValue(correctas, "Decisión correcta (SI)", categoria);
            datos.addValue(total, "Rondas", categoria);
        }

        JFreeChart grafica = ChartFactory.createBarChart(
                "Consenso al aprobar una transacción en el KDS",
                "Nodos bizantinos (N = 4)",
                "Rondas",
                datos,
                PlotOrientation.VERTICAL,
                true,
                false,
                false);
        grafica.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = grafica.getCategoryPlot();
        plot.setBackgroundPaint(new Color(248, 249, 251));
        plot.setRangeGridlinePaint(new Color(210, 214, 220));
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(31, 111, 84));
        renderer.setSeriesPaint(1, new Color(26, 95, 158));
        renderer.setSeriesPaint(2, new Color(180, 186, 194));
        grafica.getTitle().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        ChartUtils.saveChartAsPNG(destino.toFile(), grafica, 960, 540);
    }

    private static int contar(List<ResultadoRonda> rondas, int fallas) {
        return (int) rondas.stream().filter(ronda -> ronda.fallasBizantinas() == fallas).count();
    }
}
