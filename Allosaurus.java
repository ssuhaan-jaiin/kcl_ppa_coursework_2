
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

import java.util.Arrays;

/**
 * Allosaurus is a predator dinosaur.
 * Handles hunting, breeding, moving, and death according to Predator base class rules.
 */
public class Allosaurus extends Predator {

    // Species-specific constants
    private static final int BREEDING_AGE = 21;
    private static final int MAX_AGE = 4000;            
    private static final double BREEDING_PROBABILITY = 0.72;
    private static final int MAX_LITTER_SIZE = 2;
    private static final int FOOD_VALUE = 300;
    private static final double HUNT_SUCCESS_RATE = 0.5181;

    /**
     * Constructor for Allosaurus.
     * Sets species-specific parameters including breeding, hunger, activity hours, and prey list.
     */
    public Allosaurus(Location location) {
        super(location);

        // Set basic food value
        setFoodValue(FOOD_VALUE);

        // Set life history parameters
        breedingAge = BREEDING_AGE;
        maxAge = MAX_AGE;
        breedingProbability = BREEDING_PROBABILITY;
        maxLitterSize = MAX_LITTER_SIZE;

        // Hunting success rate
        huntSuccessRate = HUNT_SUCCESS_RATE;

        // Active hours for Allosaurus (7am to 8pm)
        startHour = 6;
        endHour = 22;

        // Starting food level
        foodLevel = 380;

        // Add prey species Allosaurus can hunt
        foodList.addAll(Arrays.asList(
            "Diplodocus",
            "Triceratops"
        ));
    }

    /**
     * Create an offspring of this species.
     */
    @Override
    protected Dinosaur createOffspring(Location loc) {
        return new Allosaurus(loc);
    }

    /**
     * Return a readable string representation of this Allosaurus.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(gender=" + getGender() +
               ", food=" + foodLevel +
               ", loc=" + getLocation() + ")";
    }
}