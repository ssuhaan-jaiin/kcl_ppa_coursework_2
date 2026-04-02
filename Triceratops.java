
/*
 *  _____  _               _____                              _          
 * |  __ \(_)             |  __ \                            (_)         
 * | |  | |_ _ __   ___   | |  | |_   _ _ __   __ _ _ __ ___  _  ___ ___ 
 * | |  | | | '_ \ / _ \  | |  | | | | | '_ \ / _` | '_ ` _ \| |/ __/ __|
 *  |__|  | | | | | (_) | | |__| | |_| | | | (_| | | | | | | | (__\__ \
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
 * Triceratops is a herbivore (prey) dinosaur.
 * Handles feeding on plants, breeding, moving, and death according to Prey base class rules.
 */
public class Triceratops extends Prey {

    // Species-specific constants
    private static final int BREEDING_AGE = 22;
    private static final int MAX_AGE = 4000;             
    private static final double BREEDING_PROBABILITY = 0.325;
    private static final int MAX_LITTER_SIZE = 3;
    private static final int FOOD_VALUE = 310;

    /**
     * Constructor for Triceratops.
     * Sets species-specific parameters including breeding, hunger, activity hours, and plant diet.
     */
    public Triceratops(Location location) {
        super(location);

        // Set food value
        setFoodValue(FOOD_VALUE);

        // Set life history parameters
        breedingAge = BREEDING_AGE;
        maxAge = MAX_AGE;
        breedingProbability = BREEDING_PROBABILITY;
        maxLitterSize = MAX_LITTER_SIZE;

        // Active hours for Triceratops (11am to 11pm)
        startHour = 11;
        endHour = 23;

        // Starting food level
        foodLevel = 320;

        // Add plants Triceratops can eat
        foodList.addAll(Arrays.asList(
            "TallGrass",
            "Tree"
        ));
    }

    /**
     * Create an offspring of this species.
     */
    @Override
    protected Dinosaur createOffspring(Location loc) {
        return new Triceratops(loc);
    }

    /**
     * Return a readable string representation of this Triceratops.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(gender=" + getGender() +
               ", food=" + foodLevel +
               ", loc=" + getLocation() + ")";
    }
}