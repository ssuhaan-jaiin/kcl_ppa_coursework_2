/*
 *  _____  _               _____                              _          
 * |  __ \(_)             |  __ \                            (_)         
 * | |  | |_ _ __   ___   | |  | |_   _ _ __   __ _ _ __ ___  _  ___ ___ 
 * | |  | | | '_ \ / _ \  | |  | | | | | '_ \ / _` | '_ ` _ \| |/ __/ __|
 * |__ |  | | | | | (_) | | |__| | |_| | | | (_| | | | | | | | (__\__ \
 * |_____/|_|_| |_|\___/  |_____/ \__, |_| |_|\__,_|_| |_| |_|_|\___|___/
 *                                 __/ |                                 
 *                                |___/                                  
 *
 *                  DINO DYNAMICS
 *
 *  -----------------------------------------------------
 *
 *   Authors : Ssuhaan Jaiin and Purujit Aggarwal
 *   Project  : PPA Coursework 2
 *   Date    : 17 Feb 2026
 *
 *   Emails  : ssuhaan.jaiin@kcl.ac.uk   (k25057493)
 *             purujit.aggarwal@kcl.ac.uk (25001897)
 *
 */



import java.util.Random;

/**
 * Abstract base class for all plants.
 * Plants can age, die, and be consumed by herbivores (prey).
 * Movement is not applicable; survival is tracked via Field placement.
 */
public abstract class Plant {

    // Shared random generator
    protected static final Random rand = Randomizer.getRandom();

    // Whether the plant is alive
    private boolean alive;

    // Plant's current location in the field
    private Location location;

    // Food value provided to herbivores when eaten
    protected int foodValue;

    // Age tracking
    private int age = 0;
    protected int maxAge;

    /**
     * Constructor for a plant.
     *
     * @param location The location of the plant in the field
     * @param foodValue How much food the plant provides when eaten
     * @param maxAge Maximum age before plant dies naturally
     */
    public Plant(Location location, int foodValue, int maxAge) {
        this.location = location;
        this.alive = true;
        this.foodValue = foodValue;
        this.maxAge = maxAge;
    }

    /**
     * Plant behaviour each simulation step:
     * 1. Age the plant
     * 2. If still alive, place it in the next field if the location is free
     */
    public void act(Field currentField, Field nextFieldState, Weather weather) {
        if (!alive) {
            return;
        }

        // Increment age
        incrementAge();

        if (!alive) {
            return;
        }

        // Place plant in next field if the location is free
        Location currentLocation = this.location;
        if (currentLocation != null && nextFieldState.isLocationFree(currentLocation)) {
            nextFieldState.placePlant(this, currentLocation);
        }
    }

    /**
     * Check if the plant is alive
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Kill the plant
     */
    public void setDead() {
        alive = false;
        location = null;
    }

    /**
     * Get the plant's current location
     */
    public Location getLocation() {
        return location;
    }

    /**
     * Get the food value of the plant
     */
    public int getFoodValue() {
        return foodValue;
    }

    /**
     * Increment the plant's age and kill it if it exceeds maxAge
     */
    public void incrementAge() {
        age++;
        if (age >= maxAge) {
            setDead();
        }
    }

    /**
     * Return a string representation of the plant
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(alive=" + alive +
               ", loc=" + location + ")";
    }
}