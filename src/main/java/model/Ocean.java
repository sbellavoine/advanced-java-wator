package model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Predicate;
import java.util.stream.Collectors;

// The ocean, a grid of cells with no edges.
public class Ocean {

    private final int rows;
    private final int cols;
    private final Animal[][] cells;
    private final Random random;

    public Ocean(int rows, int cols, Random random) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Animal[rows][cols];
        this.random = random;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public int getCellCount() {
        return rows * cols;
    }

    public Animal get(Position position) {
        return cells[position.row()][position.col()];
    }

    public boolean isEmpty(Position position) {
        return get(position) == null;
    }

    public void add(Animal animal, Position position) {
        if (!isEmpty(position)) {
            throw new IllegalStateException("Cell already taken: " + position);
        }
        cells[position.row()][position.col()] = animal;
        animal.setPosition(position);
    }

    public void remove(Animal animal) {
        Position position = animal.getPosition();
        cells[position.row()][position.col()] = null;
        animal.die();
    }

    public void moveTo(Animal animal, Position target) {
        Animal eaten = get(target);
        if (eaten != null) {
            eaten.die();
        }
        Position from = animal.getPosition();
        cells[from.row()][from.col()] = null;
        cells[target.row()][target.col()] = animal;
        animal.setPosition(target);
    }

    public List<Position> neighbors(Position position) {
        int r = position.row();
        int c = position.col();
        return List.of(
                new Position((r - 1 + rows) % rows, c),
                new Position((r + 1) % rows, c),
                new Position(r, (c - 1 + cols) % cols),
                new Position(r, (c + 1) % cols));
    }

    public Position randomEmptyNeighbor(Position position) {
        List<Position> empty = neighbors(position).stream()
                .filter(this::isEmpty)
                .toList();
        return randomElement(empty);
    }

    public Position randomNeighbor(Position position, Predicate<Animal> condition) {
        List<Position> matching = neighbors(position).stream()
                .filter(p -> !isEmpty(p) && condition.test(get(p)))
                .toList();
        return randomElement(matching);
    }

    private Position randomElement(List<Position> positions) {
        if (positions.isEmpty()) {
            return null;
        }
        return positions.get(random.nextInt(positions.size()));
    }

    public List<Animal> getAnimals() {
        List<Animal> animals = new ArrayList<>();
        for (Animal[] row : cells) {
            for (Animal animal : row) {
                if (animal != null) {
                    animals.add(animal);
                }
            }
        }
        return animals;
    }

    public Map<Species, Long> countBySpecies() {
        Map<Species, Long> counts = new EnumMap<>(Species.class);
        for (Species species : Species.values()) {
            counts.put(species, 0L);
        }
        counts.putAll(getAnimals().stream()
                .collect(Collectors.groupingBy(Animal::getSpecies, Collectors.counting())));
        return counts;
    }
}
