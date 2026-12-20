package model;

public abstract class Animal {

    private Position position;
    private int turnsSinceBreeding;
    private boolean alive = true;

    public void act(Ocean ocean) {
        turnsSinceBreeding++;
        Position previous = position;
        Position target = chooseTarget(ocean);
        if (target != null) {
            ocean.moveTo(this, target);
        }

        if (isStarving()) {
            ocean.remove(this);
            return;
        }
        if (target != null && turnsSinceBreeding >= getBreedingTime()) {
            ocean.add(createBaby(), previous);
            turnsSinceBreeding = 0;
        }
    }

    protected abstract Position chooseTarget(Ocean ocean);

    protected abstract int getBreedingTime();

    protected abstract Animal createBaby();

    public abstract Species getSpecies();

    public boolean isPrey() {
        return false;
    }

    protected boolean isStarving() {
        return false;
    }

    public Position getPosition() {
        return position;
    }

    void setPosition(Position position) {
        this.position = position;
    }

    public boolean isAlive() {
        return alive;
    }

    void die() {
        alive = false;
    }
}
