
/*
 *  _____  _               _____                              _          
 * |  __ \(_)             |  __ \                            (_)         
 * | |  | |_ _ __   ___   | |  | |_   _ _ __   __ _ _ __ ___  _  ___ ___ 
 * | |  | | | '_ \ / _ \  | |  | | | | | '_ \ / _` | '_ ` _ \| |/ __/ __|
 * |__|  | | | | | (_) | | |__| | |_| | | | (_| | | | | | | | (__\__ \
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

import java.util.List;
import java.util.Random;

/**
 * Abstract base class for all predator dinosaurs.
 * Handles aging, hunger, activity, breeding, hunting, moving, and death.
 */
public abstract class Predator extends Dinosaur {

    // Shared random generator
    protected static final Random rand = Randomizer.getRandom();

    // Current food level; predator dies if it reaches 0
    protected int foodLevel;

    // Base chance of hunting success
    protected double huntSuccessRate;

    /**
     * Constructor for a predator.
     * Subclasses should set species-specific parameters:
     * breedingAge, maxAge, breedingProbability, maxLitterSize, preyList, startHour, endHour
     */
    public Predator(Location location) {
        super(location);

        // Default starting food level
        this.foodLevel = 120;

        // Default hunt success rate
        this.huntSuccessRate = 0.90;
    }

    /**
     * Predator behaviour executed each simulation step:
     * 1. Age
     * 2. Hunger
     * 3. Stop if dead
     * 4. Spread disease
     * 5. Check activity period
     * 6. Find free adjacent locations
     * 7. Breed if possible
     * 8. Hunt prey
     * 9. Move or die from overcrowding
     */
    @Override
    public void act(Field currentField, Field nextFieldState, Weather weather) {

        //Increment age at start of day
        if (currentField.getCurrentHour() == 0) {
            incrementAge();
        }

        //Reduce food level (hunger)
        incrementHunger();

        //Stop immediately if dead
        if (!isAlive()) {
            return;
        }

        //Spread disease to nearby dinosaurs if infected
        spreadDisease(currentField);

        //Check if predator is active at current hour
        int currentHour = currentField.getCurrentHour();
        if (!isActive(currentHour)) {
            nextFieldState.placeDinosaur(this, getLocation());
            return;
        }

        //Get free adjacent locations
         List<Location> freeLocations = currentField.getFreeAdjacentLocations(getLocation());

        //Attempt to breed if space is available
        if (!freeLocations.isEmpty()) {
            giveBirth(currentField, nextFieldState, freeLocations, weather);
        }

        //Hunt prey
        Location preyLocation = findPrey(currentField, weather);

        //Decide next location (prey or free space)
        Location nextLocation = (preyLocation != null) ? preyLocation :
                                (!freeLocations.isEmpty() ? freeLocations.remove(0) : null);

        //Move or die from overcrowding
        if (nextLocation != null) {
            setLocation(nextLocation);
            nextFieldState.placeDinosaur(this, nextLocation);
        } else {
            // No space — 1% chance to die
            if (rand.nextDouble() <= 0.01) {
                setDead();
            }
            nextFieldState.placeDinosaur(this, getLocation());
        }
    }

    /**
     * Hunt prey in adjacent cells.
     * Returns prey location if successful, null otherwise.
     * Fog may reduce hunting ability.
     */
    protected Location findPrey(Field currentField, Weather weather) {

        // Vision blocked by fog
        if (weather.visionObstructed()) {
            return null;
        }

        List<Location> adjacent = currentField.getAdjacentLocations(getLocation());

        for (Location loc : adjacent) {
            Object obj = currentField.getObjectAt(loc);

            if (obj instanceof Dinosaur) {
                Dinosaur target = (Dinosaur) obj;

                if (target.isAlive() && target.getClass() != this.getClass() && isEdiblePrey(target)) {

                    double effectiveHuntRate = huntSuccessRate;

                    // Diseased predators hunt less efficiently
                    if (isDiseased()) {
                        effectiveHuntRate *= 0.6;
                    }

                    // Attempt hunt if predator is hungry
                    if (rand.nextDouble() <= effectiveHuntRate && foodLevel < 400) {
                        target.setDead();
                        foodLevel += preyFoodValue(target);
                        return loc;
                    }
                }
            }
        }

        return null;
    }

    /**
     * Check if the predator can eat the target dinosaur.
     */
    protected boolean isEdiblePrey(Dinosaur target) {
        if (foodList == null) return false;

        String name = target.getClass().getSimpleName();
        return foodList.contains(name);
    }

    /**
     * Amount of food gained from eating prey.
     * Default: prey's foodValue * 2.
     * Subclasses can override for species-specific behavior.
     */
    protected int preyFoodValue(Dinosaur prey) {
        return prey.getFoodValue();
    }

    /**
     * Handle predator births if conditions are met.
     */
    protected void giveBirth(Field currentField, Field nextFieldState, List<Location> freeLocations, Weather weather) {
        int births = breed(currentField, weather);

        for (int b = 0; b < births && !freeLocations.isEmpty(); b++) {
            Location loc = freeLocations.remove(0);
            Dinosaur baby = createOffspring(loc);
            nextFieldState.placeDinosaur(baby, loc);
        }
    }

    /**
     * Calculate number of offspring this step.
     * Requires: age, nearby partner, probability success.
     */
    protected int breed(Field currentField, Weather weather) {
    
        // Too young to breed
        if (getAgeInDays() < breedingAge) {
            return 0;
        } 
        else {
            // No opposite-gender partner nearby
            if (!hasBreedingPartnerNearby(currentField)) {
                return 0;
            } 
            else {
                // Base breeding chance
                double breedChance = breedingProbability;
    
                // Reduce chance if foggy
                if (weather.isFog()) {
                    breedChance = breedChance * 0.5;
                } 
                
                // Reduce chance if diseased
                if (isDiseased()) {
                    breedChance = breedChance * 0.5;
                }
    
                // Attempt breeding
                if (rand.nextDouble() <= breedChance) {
                    return rand.nextInt(maxLitterSize) + 1;
                } 
                else {
                    return 0;
                }
            }
        }
    }

    /**
     * Checks adjacent cells for opposite-gender partner of same species.
     */
    protected boolean hasBreedingPartnerNearby(Field currentField) {
        List<Location> adjacent = currentField.getAdjacentLocations(getLocation());

        for (Location loc : adjacent) {
            Object obj = currentField.getObjectAt(loc);

            if (obj != null && obj.getClass() == this.getClass()) {
                Dinosaur other = (Dinosaur) obj;

                if (other.isAlive() && other.getGender() != this.getGender()) {
                    if (other.isActive(currentField.getCurrentHour())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    /**
     * Reduce hunger each step; death occurs at 0 or below.
     * Diseased predators lose food faster.
     */
    protected void incrementHunger() {
        double hungerLoss = 0.05;

        if (isDiseased()) {
            hungerLoss *= 2.5;
        }

        foodLevel -= hungerLoss;

        if (foodLevel <= 0) {
            setDead();
        }
    }

    /**
     * Each predator subclass must implement its own offspring creation.
     */
    protected abstract Dinosaur createOffspring(Location loc);

    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(gender=" + getGender() +
               ", food=" + foodLevel +
               ", loc=" + getLocation() + ")";
    }
}