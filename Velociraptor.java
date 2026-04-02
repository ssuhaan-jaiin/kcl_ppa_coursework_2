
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
 * Velociraptor is a predator dinosaur.
 * Handles hunting, breeding, moving, and death according to Predator base class rules.
 */
public class Velociraptor extends Predator {

    // Species-specific constants
    private static final int BREEDING_AGE = 19;
    private static final int MAX_AGE = 4000;            
    private static final double BREEDING_PROBABILITY = 0.675;
    private static final int MAX_LITTER_SIZE = 3;
    private static final int FOOD_VALUE = 400;
    private static final double HUNT_SUCCESS_RATE = 0.431;

    /**
     * Constructor for Velociraptor.
     * Sets species-specific parameters including breeding, hunger, activity hours, and prey list.
     */
    public Velociraptor(Location location) {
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

        // Active hours for Velociraptor (10am to 10pm)
        startHour = 6;
        endHour = 19;

        // Starting food level
        foodLevel = 350;

        // Add prey species Velociraptor can hunt
        foodList.addAll(Arrays.asList(
            "Stegosaurus",
            "Triceratops"
        ));
    }

    /**
     * Create an offspring of this species.
     */
    @Override
    protected Dinosaur createOffspring(Location loc) {
        return new Velociraptor(loc);
    }

    /**
     * Return a readable string representation of this Velociraptor.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(gender=" + getGender() +
               ", food=" + foodLevel +
               ", loc=" + getLocation() + ")";
    }
}