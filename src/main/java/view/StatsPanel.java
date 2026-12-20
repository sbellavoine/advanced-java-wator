package view;

import model.Census;
import model.Simulation;
import model.Species;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class StatsPanel extends VBox {

    private static final Color TEXT = Color.rgb(200, 200, 210);

    private final Label turnLabel = createLabel(TEXT);
    private final Label tunaLabel = createLabel(OceanRenderer.colorOf(Species.TUNA));
    private final Label sharkLabel = createLabel(OceanRenderer.colorOf(Species.SHARK));
    private final Label emptyLabel = createLabel(TEXT);
    private final NumberAxis turnAxis = new NumberAxis();
    private final NumberAxis populationAxis = new NumberAxis();
    private final XYChart.Series<Number, Number> tunaSeries = new XYChart.Series<>();
    private final XYChart.Series<Number, Number> sharkSeries = new XYChart.Series<>();
    private int lastTurnShown = -1;

    public StatsPanel(double width) {
        super(10);
        setPadding(new Insets(20));
        setPrefWidth(width);
        setStyle("-fx-background-color: #141826;");

        Label title = createLabel(OceanRenderer.colorOf(Species.TUNA));
        title.setText("Wa-Tor");
        title.setFont(Font.font(null, FontWeight.BOLD, 30));

        getChildren().addAll(title, turnLabel, tunaLabel, sharkLabel, emptyLabel, createChart(width - 40));
    }

    private static Label createLabel(Color color) {
        Label label = new Label();
        label.setTextFill(color);
        label.setFont(Font.font(18));
        return label;
    }

    private LineChart<Number, Number> createChart(double width) {
        turnAxis.setLabel("Turn");
        turnAxis.setAutoRanging(false);
        populationAxis.setLabel("Population");
        turnAxis.setTickLabelFill(TEXT);
        populationAxis.setTickLabelFill(TEXT);

        LineChart<Number, Number> chart = new LineChart<>(turnAxis, populationAxis);
        chart.setPrefSize(width, 380);
        chart.setAnimated(false);
        chart.setCreateSymbols(false);
        chart.setLegendVisible(false);
        chart.getData().add(tunaSeries);
        chart.getData().add(sharkSeries);

        setLineColor(tunaSeries, OceanRenderer.colorOf(Species.TUNA));
        setLineColor(sharkSeries, OceanRenderer.colorOf(Species.SHARK));
        Node background = chart.lookup(".chart-plot-background");
        if (background != null) {
            background.setStyle("-fx-background-color: transparent;");
        }
        for (Node label : chart.lookupAll(".axis-label")) {
            label.setStyle("-fx-text-fill: #c8c8d2;");
        }
        return chart;
    }

    private static void setLineColor(XYChart.Series<Number, Number> series, Color color) {
        String css = String.format("rgb(%d, %d, %d)",
                (int) (color.getRed() * 255), (int) (color.getGreen() * 255), (int) (color.getBlue() * 255));
        if (series.getNode() != null) {
            series.getNode().setStyle("-fx-stroke: " + css + "; -fx-stroke-width: 2px;");
        }
    }

    public void update(Simulation simulation) {
        Census census = simulation.getCurrentCensus();
        turnLabel.setText("Turn: " + census.turn() + (simulation.isPaused() ? "  (paused)" : ""));
        tunaLabel.setText("Tuna: " + census.tuna());
        sharkLabel.setText("Sharks: " + census.sharks());
        emptyLabel.setText("Empty cells: " + census.empty());

        if (census.turn() == lastTurnShown) {
            return;
        }
        lastTurnShown = census.turn();
        addPoint(tunaSeries, census.turn(), census.tuna(), simulation.getHistoryLength());
        addPoint(sharkSeries, census.turn(), census.sharks(), simulation.getHistoryLength());

        int start = Math.max(0, census.turn() - simulation.getHistoryLength());
        turnAxis.setLowerBound(start);
        turnAxis.setUpperBound(start + simulation.getHistoryLength());
        turnAxis.setTickUnit(simulation.getHistoryLength() / 6.0);
    }

    private void addPoint(XYChart.Series<Number, Number> series, int turn, long value, int maxPoints) {
        series.getData().add(new XYChart.Data<>(turn, value));
        if (series.getData().size() > maxPoints) {
            series.getData().remove(0);
        }
    }
}
