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

import java.util.Random;

/**
 * Provides controlled randomization for the simulation.
 * Using a shared fixed-seed Random object ensures repeatable
 * simulation runs (useful for testing). Setting 'useShared' 
 * to false generates new random sequences each run.
 * 
 * @authors Ssuhaan Jaiin & Purujit Aggarwal
 */
public class Randomizer
{
    // Default seed for reproducibility
    private static final int SEED = 1111;

    // Shared Random object for controlled randomization
    private static final Random rand = new Random(SEED);

    // Whether to use the shared Random generator
    private static final boolean useShared = true;

    /**
     * Default constructor
     */
    public Randomizer()
    {
    }

    /**
     * Returns a Random object.
     * Uses shared Random if useShared is true; otherwise, returns a new Random.
     *
     * @return a Random object
     */
    public static Random getRandom()
    {
        if(useShared)
        {
            return rand;
        }
        else
        {
            return new Random();
        }
    }

    /**
     * Reset the shared Random generator to the default seed.
     * Has no effect if useShared is false.
     */
    public static void reset()
    {
        if(useShared)
        {
            rand.setSeed(SEED);
        }
    }
}