package model;

public class Tuna extends Animal {

    private static final int BREEDING_TIME = 3;

    @Override
    protected Position chooseTarget(Ocean ocean) {
        return ocean.randomEmptyNeighbor(getPosition());
    }

    @Override
    protected int getBreedingTime() {
        return BREEDING_TIME;
    }

    @Override
    protected Animal createBaby() {
        return new Tuna();
    }

    @Override
    public Species getSpecies() {
        return Species.TUNA;
    }

    @Override
    public boolean isPrey() {
        return true;
    }
}
