/*
 *  _____  _               _____                              _          
 * |  __ \(_)             |  __ \                            (_)         
 * | |  | |_ _ __   ___   | |  | |_   _ _ __   __ _ _ __ ___  _  ___ ___ 
 * | |  | | | '_ \ / _ \  | |  | | | | | '_ \ / _` | '_ ` _ \| |/ __/ __|
 * | |__| | | | | | (_) | | |__| | |_| | | | | (_| | | | | | | (__\__ \
 * |_____/|_|_| |_|\___/  |_____/ \__, |_| |_|\__,_|_| |_| |_|_|\___|___/
 *                                 __/ |                                 
 *                                |___/                                  
 *
 *                      DINO DYNAMICS
 *
 * -----------------------------------------------------
 *
 * Authors : Ssuhaan Jaiin and Purujit Aggarwal
 * Project : PPA Coursework 2
 * Date    : 17 Feb 2026
 *
 * Emails  : ssuhaan.jaiin@kcl.ac.uk   (k25057493)
 *           purujit.aggarwal@kcl.ac.uk (25001897)
 */



import java.util.Random;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all dinosaurs in the simulation.
 * Provides core state, biological properties, activity behavior, and age logic.
 */
public abstract class Dinosaur {

    // Indicates if the dinosaur is alive
    private boolean alive;

    // Current location of the dinosaur in the field
    private Location location;

    // Age of the dinosaur in days
    private int ageInDays;

    // Gender of the dinosaur
    private Gender gender;

    // Minimum age at which dinosaur can breed
    protected int breedingAge;

    // Maximum age before the dinosaur dies
    protected int maxAge;

    // Probability of successfully breeding 
    protected double breedingProbability;

    // Maximum number of offspring per breeding
    protected int maxLitterSize;

    // List of food items the dinosaur can consume
    protected ArrayList<String> foodList;

    // Energy/food value of this dinosaur if eaten
    protected int foodValue;

    // Activity period for the dinosaur
    protected int startHour;  
    protected int endHour;    

    // Indicates if the dinosaur is diseased
    protected boolean diseased;

    // Random number generator 
    private static final Random rand = Randomizer.getRandom();

    /**
     * Constructor: create a dinosaur at a given location.
     * Randomly assigns gender and initial age; disease chance applied.
     */
    public Dinosaur(Location location) {

        // Initially alive
        this.alive = true;

        // Set starting location
        this.location = location;

        // Random initial age (0–9 days)
        this.ageInDays = 6 + rand.nextInt(15);

        // Assign gender randomly (50/50)
        int randomNumber = rand.nextInt(2);
        if (randomNumber == 0) {
            this.gender = Gender.MALE;
        } else {
            this.gender = Gender.FEMALE;
        }
        
        // Determine disease status (5% chance)
        double diseaseRoll = rand.nextDouble();
        if (diseaseRoll < 0.02) {
            this.diseased = true;
        } else {
            this.diseased = false;
        }

        // Initialize empty food list
        this.foodList = new ArrayList<>();
    }

    // Set the food value of the dinosaur
    protected void setFoodValue(int foodValue) {
        this.foodValue = foodValue;
    }

    // Get the food value
    public int getFoodValue() {
        return foodValue;
    }

    /**
     * Abstract method defining dinosaur behavior per simulation step.
     * Must be implemented by subclasses.
     */
    abstract public void act(Field currentField, Field nextFieldState, Weather weather);

    /**
     * Increment age of dinosaur by one day.
     * Kills dinosaur if max age reached.
     */
    public void incrementAge() {
        if (!alive) return;

        ageInDays++; 

        // Die if maximum age reached
        if (ageInDays >= maxAge) {
            setDead();
        }
    }

    // Get the age in days
    public int getAgeInDays() {
        return ageInDays;
    }

    /**
     * Check if the dinosaur is active at the given hour.
     * Supports overnight activity (startHour > endHour).
     */
    public boolean isActive(int currentHour) {
        if (startHour <= endHour) {
            return currentHour >= startHour && currentHour <= endHour;
        } else {
            return currentHour >= startHour || currentHour <= endHour;
        }
    }

    // Check if dinosaur is alive
    public boolean isAlive() {
        return alive;
    }

    // Check if dinosaur is diseased
    public boolean isDiseased() {
        return diseased;
    }

    /**
     * Kill the dinosaur and remove it from the field.
     */
    public void setDead() {
        if (!alive) return;

        alive = false;

        // Clear location reference
        if (location != null) {
            location = null;
        }
    }

    // Get current location
    public Location getLocation() {
        return location;
    }

    // Set a new location
    protected void setLocation(Location location) {
        this.location = location;
    }

    // Get gender
    public Gender getGender() {
        return gender;
    }

    // Get list of food items
    public ArrayList<String> getFoodList() {
        return foodList;
    }

    // Get minimum breeding age
    public int getBreedingAge() {
        return breedingAge;
    }

    // Get breeding probability
    public double getBreedingProbability() {
        return breedingProbability;
    }

    // Get maximum litter size
    public int getMaxLitterSize() {
        return maxLitterSize;
    }

    // Get start hour of activity
    public int getStartHour() {
        return startHour;
    }

    // Get end hour of activity
    public int getEndHour() {
        return endHour;
    }

    
    /**
     * Spread disease to adjacent dinosaurs with 30% chance.
     */
    protected void spreadDisease(Field currentField) {
        if (!diseased) return;

        // Get adjacent locations
        List<Location> adjacent = currentField.getAdjacentLocations(getLocation());

        // Infect adjacent dinosaurs
        for (Location loc : adjacent) {
            Object obj = currentField.getObjectAt(loc);

            if (obj instanceof Dinosaur) {
                Dinosaur other = (Dinosaur) obj;

                if (other.isAlive() && !other.isDiseased()) {
                    if (rand.nextDouble() < 0.05) {
                        other.diseased = true;
                    }
                }
            }
        }
    }
    
    /**
     * Gender enum for dinosaurs
     */
    public enum Gender {
        MALE,
        FEMALE
    }

}