package model;

public class Shark extends Animal {

    private static final int BREEDING_TIME = 10;
    private static final int STARVATION_TIME = 3;

    private int turnsWithoutFood;

    @Override
    protected Position chooseTarget(Ocean ocean) {
        turnsWithoutFood++;
        Position prey = ocean.randomNeighbor(getPosition(), Animal::isPrey);
        if (prey != null) {
            turnsWithoutFood = 0;
            return prey;
        }
        return ocean.randomEmptyNeighbor(getPosition());
    }

    @Override
    protected boolean isStarving() {
        return turnsWithoutFood >= STARVATION_TIME;
    }

    @Override
    protected int getBreedingTime() {
        return BREEDING_TIME;
    }

    @Override
    protected Animal createBaby() {
        return new Shark();
    }

    @Override
    public Species getSpecies() {
        return Species.SHARK;
    }
}
