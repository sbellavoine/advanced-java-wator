package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;

class SimulationTest {

    @Test
    void countsAlwaysAddUpToTheNumberOfCells() {
        Simulation simulation = new Simulation(40, 60, new Random(1));
        for (int i = 0; i < 300; i++) {
            simulation.step();
            Census census = simulation.getCurrentCensus();
            assertEquals(40 * 60, census.tuna() + census.sharks() + census.empty());
        }
    }

    @Test
    void neverTwoAnimalsInTheSameCell() {
        Simulation simulation = new Simulation(40, 60, new Random(2));
        for (int i = 0; i < 300; i++) {
            simulation.step();
            List<Animal> animals = simulation.getOcean().getAnimals();
            Set<Position> positions = new HashSet<>();
            for (Animal animal : animals) {
                assertTrue(positions.add(animal.getPosition()));
                assertTrue(animal.isAlive());
            }
        }
    }

    @Test
    void tunaFillTheOceanWithoutSharks() {
        Simulation simulation = new Simulation(20, 20, 0.30, 0, new Random(3));
        for (int i = 0; i < 500; i++) {
            simulation.step();
        }
        assertEquals(0, simulation.getCurrentCensus().empty());
    }

    @Test
    void sharksDieAfterThreeTurnsWithoutTuna() {
        Simulation simulation = new Simulation(20, 20, 0, 0.03, new Random(4));
        simulation.step();
        simulation.step();
        assertTrue(simulation.getCurrentCensus().sharks() > 0);
        simulation.step();
        assertEquals(0, simulation.getCurrentCensus().sharks());
    }

    @Test
    void animalGoingOutOnTheRightComesBackOnTheLeft() {
        Ocean ocean = new Ocean(5, 5, new Random(5));
        List<Position> neighbors = ocean.neighbors(new Position(2, 4));
        assertTrue(neighbors.contains(new Position(2, 0)));
        neighbors = ocean.neighbors(new Position(0, 1));
        assertTrue(neighbors.contains(new Position(4, 1)));
    }

    @Test
    void sharkEatsANeighborTuna() {
        Ocean ocean = new Ocean(5, 5, new Random(6));
        Shark shark = new Shark();
        Tuna tuna = new Tuna();
        ocean.add(shark, new Position(2, 2));
        ocean.add(tuna, new Position(2, 3));

        shark.act(ocean);

        assertEquals(new Position(2, 3), shark.getPosition());
        assertTrue(!tuna.isAlive());
        assertEquals(1, ocean.getAnimals().size());
    }

    @Test
    void pausedSimulationDoesNotChange() {
        Simulation simulation = new Simulation(10, 10, new Random(7));
        simulation.togglePause();
        simulation.step();
        assertEquals(0, simulation.getTurn());
    }
}
