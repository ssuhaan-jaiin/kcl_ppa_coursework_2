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


import java.util.HashMap;
import java.util.Map;

/**
 * This class collects and provides some statistical data on the state 
 * of a field. It is flexible: it will create and maintain a counter 
 * for any class of object that is found within the field.
 * 
 * @author Ssuhaan Jaiin & Purujit Aggarwal
 */
public class FieldStats
{
    //Counters for each type of entity (Trex, Diplodocus, etc.) in the simulation
    private final Map<Class<?>, Counter> counters;
    //Check whether the counters are currently up to date.
    private boolean countsValid;
    
    /**
     * Constructs a FieldStats object.
     */
    public FieldStats()
    {
        //Set up a collection of counters for each type of dinosaur we may find
        counters = new HashMap<>();
        countsValid = true;
        
    }
    
    /**
     * Get details of what is in the field.
     * @return A string describing what is in the field.
     */
    public String getPopulationDetails(Field field)
    {
        StringBuilder details = new StringBuilder();
        if(!countsValid) {
            generateCounts(field);
        }
        for(Class<?> key : counters.keySet()) {
            Counter info = counters.get(key);
            details.append(info.getName())
                   .append(": ")
                   .append(info.getCount())
                   .append(' ');
        }
        return details.toString();
    }
    
    /**
     * Invalidate the current set of statistics; reset all 
     * counts to zero.
     */
    public void reset()
    {
        countsValid = false;
        for(Class<?> key : counters.keySet()) {
            Counter count = counters.get(key);
            count.reset();
        }
    }
    
    
    /**
     * Indicate that an dinosaur count has been completed.
     */
    public void countFinished()
    {
        countsValid = true;
    }

    /**
     * Determine whether the simulation is still viable.
     * I.e., should it continue to run.
     * @return true If there is more than one species alive.
     */
    public boolean isViable(Field field)
    {
        return field.isViable();
    }
    
    /**
     * Generate counts of the number of dinosaurs.
     * These are not kept up to date as dinosaurs
     * are placed in the field, but only when a request
     * is made for the information.
     * @param field The field to generate the stats for.
     */
        private void generateCounts(Field field) {
        reset();
        for (int row = 0; row < field.getDepth(); row++) {
            for (int col = 0; col < field.getWidth(); col++) {
                Object obj = field.getObjectAt(new Location(row, col));
                if (obj instanceof Dinosaur && ((Dinosaur)obj).isAlive()) {
                    incrementCount(obj.getClass());
                }
                else if (obj instanceof Plant && ((Plant)obj).isAlive()) {
                    incrementCount(obj.getClass());
                }
            }
        }
        countsValid = true;
    }
    
    public void incrementCount(Class<?> dinoClass) {
        Counter count = counters.get(dinoClass);
        if (count == null) {
            count = new Counter(dinoClass.getSimpleName());
            counters.put(dinoClass, count);
        }
        count.increment();
    }
    
}
