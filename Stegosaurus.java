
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
 * Stegosaurus is a herbivore (prey) dinosaur.
 * Handles feeding on plants, breeding, moving, and death according to Prey base class rules.
 */
public class Stegosaurus extends Prey {

    // Species-specific constants
    private static final int BREEDING_AGE = 22;         
    private static final int MAX_AGE = 4000;          
    private static final double BREEDING_PROBABILITY = 0.372;
    private static final int MAX_LITTER_SIZE = 2;
    private static final int FOOD_VALUE = 310;

    /**
     * Constructor for Stegosaurus.
     * Sets species-specific parameters including breeding, hunger, activity hours, and plant diet.
     */
    public Stegosaurus(Location location) {
        super(location);

        // Set food value
        setFoodValue(FOOD_VALUE);

        // Set life history parameters
        breedingAge = BREEDING_AGE;
        maxAge = MAX_AGE;
        breedingProbability = BREEDING_PROBABILITY;
        maxLitterSize = MAX_LITTER_SIZE;

        // Active hours for Stegosaurus (10am to 11pm)
        startHour = 10;
        endHour = 23;

        // Starting food level
        foodLevel = 300;

        // Add plants Stegosaurus can eat
        foodList.addAll(Arrays.asList(
            "TallGrass"
        ));
    }

    /**
     * Create an offspring of this species.
     */
    @Override
    protected Dinosaur createOffspring(Location loc) {
        return new Stegosaurus(loc);
    }

    /**
     * Return a readable string representation of this Stegosaurus.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() +
               "(gender=" + getGender() +
               ", food=" + foodLevel +
               ", loc=" + getLocation() + ")";
    }
}