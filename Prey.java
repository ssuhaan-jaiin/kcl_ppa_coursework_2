import java.util.List;
import java.util.Iterator;
import java.util.Random;

/**
 * Abstract base class for all herbivore (prey) dinosaurs.
 * Handles aging, hunger, activity, breeding, eating plants, moving, and death.
 */
public abstract class Prey extends Dinosaur {

    // Shared random generator
    protected static final Random rand = Randomizer.getRandom();

    // Current food level; prey dies if it reaches 0
    protected double foodLevel;


    /**
     * Constructor for a prey dinosaur.
     * Subclasses should set species-specific parameters:
     * breedingAge, maxAge, breedingProbability, maxLitterSize, foodList, startHour, endHour
     */
    public Prey(Location location) {
        super(location);

        // Default starting food level
        this.foodLevel = 100;
    }

    /**
     * Prey behaviour executed each simulation step:
     * 1. Age
     * 2. Hunger
     * 3. Stop if dead
     * 4. Spread disease
     * 5. Check activity period
     * 6. Find free adjacent locations
     * 7. Breed if possible
     * 8. Eat plants
     * 9. Move or die from overcrowding
     */
    @Override
    public void act(Field currentField, Field nextFieldState, Weather weather) {

        // Increment age at start of day
        if (currentField.getCurrentHour() == 0) {
            incrementAge();
        }

        // Reduce food level (hunger)
        incrementHunger();

        // Stop immediately if dead
        if (!isAlive()) {
            return;
        }

        // Spread disease to nearby dinosaurs if infected
        spreadDisease(currentField);

        // Check if prey is active at current hour
        int currentHour = currentField.getCurrentHour();
        if (!isActive(currentHour)) {
            nextFieldState.placeDinosaur(this, getLocation());
            return;
        }

        // Get free adjacent locations
        List<Location> freeLocations = currentField.getFreeAdjacentLocations(getLocation());
        

        // Attempt to breed if space is available
        if (!freeLocations.isEmpty()) {
            giveBirth(currentField, nextFieldState, freeLocations, weather);
        }

        // Attempt to find food
        Location foodLocation = findFood(currentField, weather);

        Location nextLocation = null;

        // Decide next location based on food or free space
        if (foodLocation != null) {
            nextLocation = foodLocation;
        } else {
            if (!freeLocations.isEmpty()) {
                nextLocation = freeLocations.remove(0);
            }
        }

        // Move or die from overcrowding
        if (nextLocation != null) {
            setLocation(nextLocation);
            nextFieldState.placeDinosaur(this, nextLocation);
        } else {
            if (rand.nextDouble() <= 0.02) {
                setDead();
            }
            nextFieldState.placeDinosaur(this, getLocation());
        }
    }

    /**
     * Handle prey births if conditions are met.
     */
    protected void giveBirth(Field currentField, Field nextFieldState, List<Location> freeLocations, Weather weather) {
        int births = breed(currentField, weather);

        for (int i = 0; i < births; i++) {
            if (!freeLocations.isEmpty()) {
                Location loc = freeLocations.remove(0);
                Dinosaur baby = createOffspring(loc);
                nextFieldState.placeDinosaur(baby, loc);
            }
        }
    }

    /**
     * Calculate number of offspring this step.
     * Requires: age, nearby partner, probability success.
     */
    protected int breed(Field currentField, Weather weather) {

        if (getAgeInDays() < breedingAge) {
            return 0;
        }

        if (!hasBreedingPartnerNearby(currentField)) {
            return 0;
        }

        double breedChance = breedingProbability;

        if (weather.isFog()) {
            breedChance = breedChance * 0.5;
        }

        if (isDiseased()) {
            breedChance = breedChance * 0.5;
        }

        if (rand.nextDouble() <= breedChance) {
            return rand.nextInt(maxLitterSize) + 1;
        }

        return 0;
    }

    /**
     * Checks surrounding cells (radius 2) for opposite-gender partner of same species.
     */
    protected boolean hasBreedingPartnerNearby(Field currentField) {
        int myRow = getLocation().row();
        int myCol = getLocation().col();

        for (int rOffset = -2; rOffset <= 2; rOffset++) {
            for (int cOffset = -2; cOffset <= 2; cOffset++) {
                if (rOffset == 0 && cOffset == 0) {
                    continue;
                }

                Location loc = new Location(myRow + rOffset, myCol + cOffset);

                if (!currentField.isInside(loc)) {
                    continue;
                }

                Object obj = currentField.getObjectAt(loc);

                if (obj != null && obj.getClass() == this.getClass()) {
                    Dinosaur other = (Dinosaur) obj;

                    if (other.isAlive() && other.getGender() != getGender()) {
                        if (other.isActive(currentField.getCurrentHour())) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * Find edible plant in adjacent locations.
     * Returns the location if plant is eaten, null otherwise.
     */
    protected Location findFood(Field currentField, Weather weather) {

        if (weather.visionObstructed()) {
            return null;
        }

        List<Location> adjacent = currentField.getAdjacentLocations(getLocation());
        Iterator<Location> it = adjacent.iterator();

        while (it.hasNext()) {
            Location loc = it.next();
            Object obj = currentField.getObjectAt(loc);

            if (obj instanceof Plant) {
                Plant plant = (Plant) obj;

                if (plant.isAlive() && canEatPlant(plant)) {
                    if (foodLevel < 400) {
                        plant.setDead();
                        foodLevel = Math.min(foodLevel + plant.getFoodValue(), 500);
                        return loc;
                    }
                }
            }
        }

        return null;
    }

    /**
     * Check if this prey can eat the given plant.
     */
    protected boolean canEatPlant(Plant plant) {
        if (foodList == null) {
            return false;
        }

        String plantName = plant.getClass().getSimpleName();
        return foodList.contains(plantName);
    }

    /**
     * Reduce hunger each step; death occurs at 0 or below.
     * Diseased prey lose food faster.
     */
    protected void incrementHunger() {
        double hungerLoss = 0.015;

        if (isDiseased()) {
            hungerLoss = hungerLoss * 2;
        }

        foodLevel = foodLevel - hungerLoss;

        if (foodLevel <= 0) {
            setDead();
        }
    }

    /**
     * Each prey subclass must implement its own offspring creation.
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