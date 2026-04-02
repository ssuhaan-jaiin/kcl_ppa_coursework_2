
/*
 *  _____  _               _____                              _          
 * |  __ \(_)             |  __ \                            (_)         
 * | |  | |_ _ __   ___   | |  | |_   _ _ __   __ _ _ __ ___  _  ___ ___ 
 * | |  | | | '_ \ / _ \  | |  | | | | | '_ \ / _` | '_ ` _ \| |/ __/ __|
 * |__   |  | | | | | (_) | | |__| | |_| | | | (_| | | | | | | | (__\__ \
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


import java.util.Arrays;

/**
 * Diplodocus is a herbivore (prey) dinosaur.
 * Handles feeding on plants, breeding, moving, and death according to Prey base class rules.
 */
public class Diplodocus extends Prey {

    // Species-specific constants
    private static final int BREEDING_AGE = 22;          
    private static final int MAX_AGE = 4000;           
    private static final double BREEDING_PROBABILITY = 0.37;
    private static final int MAX_LITTER_SIZE = 1;
    private static final int FOOD_VALUE = 315;

    /**
     * Constructor for Diplodocus.
     * Sets species-specific parameters including breeding, hunger, activity hours, and plant diet.
     */
    public Diplodocus(Location location) {
        super(location);

        // Set food value
        setFoodValue(FOOD_VALUE);

        // Set life history parameters
        breedingAge = BREEDING_AGE;
        maxAge = MAX_AGE;
        breedingProbability = BREEDING_PROBABILITY;
        maxLitterSize = MAX_LITTER_SIZE;

        // Active hours for Diplodocus (12pm to 10pm)
        startHour = 12;
        endHour = 22;

        // Starting food level
        foodLevel = 300;

        // Add plants Diplodocus can eat
        foodList.addAll(Arrays.asList(
            "Tree"
        ));
    }

    /**
     * Create an offspring of this species.
     */
    @Override
    protected Dinosaur createOffspring(Location loc) {
        return new Diplodocus(loc);
    }

    /**
     * Return a readable string representation of this Diplodocus.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(gender=" + getGender() +
               ", food=" + foodLevel +
               ", loc=" + getLocation() + ")";
    }
}