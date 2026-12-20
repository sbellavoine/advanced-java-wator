package view;

import java.util.Map;

import model.Animal;
import model.Ocean;
import model.Species;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class OceanRenderer {

    private static final Color WATER = Color.rgb(10, 25, 60);
    private static final Map<Species, Color> COLORS = Map.of(
            Species.TUNA, Color.rgb(70, 210, 150),
            Species.SHARK, Color.rgb(235, 80, 80));

    private final GraphicsContext graphics;
    private final int cellSize;

    public OceanRenderer(GraphicsContext graphics, int cellSize) {
        this.graphics = graphics;
        this.cellSize = cellSize;
    }

    public static Color colorOf(Species species) {
        return COLORS.get(species);
    }

    public void draw(Ocean ocean) {
        graphics.setFill(WATER);
        graphics.fillRect(0, 0, ocean.getCols() * cellSize, ocean.getRows() * cellSize);
        for (Animal animal : ocean.getAnimals()) {
            graphics.setFill(colorOf(animal.getSpecies()));
            graphics.fillRect(animal.getPosition().col() * cellSize, animal.getPosition().row() * cellSize,
                    cellSize - 1, cellSize - 1);
        }
    }
}
