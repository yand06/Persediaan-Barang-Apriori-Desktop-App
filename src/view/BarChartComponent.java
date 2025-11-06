package view;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.data.category.DefaultCategoryDataset;
import javax.swing.JPanel;
import java.awt.Font;
import java.awt.Color;

public class BarChartComponent {

    public static JPanel createChartPanel() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        dataset.addValue(80, "Skor", "PT. Maju Jaya");
        dataset.addValue(65, "Skor", "CV. Sukses");
        dataset.addValue(90, "Skor", "UD. Makmur");
        dataset.addValue(75, "Skor", "Toko Sejahtera");
        dataset.addValue(99, "Skor", "PT. Bahagia");

        JFreeChart chart = ChartFactory.createBarChart(
                "",
                "Nama Supplier",
                "Skor Akhir",
                dataset
        );

        Font bodoni = new Font("Bodoni MT", Font.PLAIN, 14);
        CategoryPlot plot = (CategoryPlot) chart.getPlot();
        CategoryAxis domainAxis = plot.getDomainAxis();
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();

        domainAxis.setTickLabelFont(bodoni);
        domainAxis.setLabelFont(bodoni);
        rangeAxis.setTickLabelFont(bodoni);
        rangeAxis.setLabelFont(bodoni);

        // Mengatur background menjadi putih
        chart.setBackgroundPaint(Color.WHITE);
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setBounds(0, 0, 805, 380);
        chartPanel.setBackground(Color.WHITE);

        return chartPanel;
    }
}
