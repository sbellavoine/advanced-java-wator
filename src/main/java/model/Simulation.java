package model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Simulation {

    private static final double INITIAL_TUNA_RATIO = 0.30;
    private static final double INITIAL_SHARK_RATIO = 0.03;
    private static final int HISTORY_LENGTH = 300;

    private final Ocean ocean;
    private final Random random;
    private final Deque<Census> history = new ArrayDeque<>();
    private int turn;
    private boolean paused;

    public Simulation(int rows, int cols, Random random) {
        this(rows, cols, INITIAL_TUNA_RATIO, INITIAL_SHARK_RATIO, random);
    }

    public Simulation(int rows, int cols, double tunaRatio, double sharkRatio, Random random) {
        this.ocean = new Ocean(rows, cols, random);
        this.random = random;
        populate(tunaRatio, sharkRatio);
        record();
    }

    private void populate(double tunaRatio, double sharkRatio) {
        List<Position> positions = new ArrayList<>();
        for (int r = 0; r < ocean.getRows(); r++) {
            for (int c = 0; c < ocean.getCols(); c++) {
                positions.add(new Position(r, c));
            }
        }
        Collections.shuffle(positions, random);

        int tunaCount = (int) Math.round(tunaRatio * positions.size());
        int sharkCount = (int) Math.round(sharkRatio * positions.size());
        for (int i = 0; i < tunaCount; i++) {
            ocean.add(new Tuna(), positions.get(i));
        }
        for (int i = tunaCount; i < tunaCount + sharkCount; i++) {
            ocean.add(new Shark(), positions.get(i));
        }
    }

    public void step() {
        if (paused) {
            return;
        }
        List<Animal> animals = ocean.getAnimals();
        Collections.shuffle(animals, random);
        for (Animal animal : animals) {
            if (animal.isAlive()) {
                animal.act(ocean);
            }
        }
        turn++;
        record();
    }

    private void record() {
        Map<Species, Long> counts = ocean.countBySpecies();
        long tuna = counts.get(Species.TUNA);
        long sharks = counts.get(Species.SHARK);
        history.addLast(new Census(turn, tuna, sharks, ocean.getCellCount() - tuna - sharks));
        if (history.size() > HISTORY_LENGTH) {
            history.removeFirst();
        }
    }

    public void togglePause() {
        paused = !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    public Ocean getOcean() {
        return ocean;
    }

    public int getTurn() {
        return turn;
    }

    public Census getCurrentCensus() {
        return history.getLast();
    }

    public List<Census> getHistory() {
        return List.copyOf(history);
    }

    public int getHistoryLength() {
        return HISTORY_LENGTH;
    }
}
