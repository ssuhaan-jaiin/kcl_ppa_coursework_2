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



/**
 * Represents Tall Grass in the simulation.
 * Provides food to herbivores (prey) and ages naturally.
 */
public class TallGrass extends Plant {

    // Food value provided to herbivores
    private static final int GRASS_FOOD_VALUE = 80;

    // Maximum lifespan of the grass in simulation steps
    private static final int GRASS_LIFESPAN = 250;

    /**
     * Constructor for Tall Grass.
     *
     * @param location The location of the grass in the field
     */
    public TallGrass(Location location) {
        super(location, GRASS_FOOD_VALUE, GRASS_LIFESPAN);
    }
}