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

import java.util.*;

/**
 * Represents a rectangular field (grid) for the simulation.
 * Each cell can hold either a Dinosaur or a Plant.
 * Provides utilities for placement, adjacency, free spaces, and statistics.
 * 
 * @authors Ssuhaan Jaiin & Purujit Aggarwal
 */
public class Field
{
    // Random generator for locations, shuffling, and probabilistic events
    private static final Random rand = Randomizer.getRandom();

    // Dimensions of the field
    private final int depth;
    private final int width;

    // Map storing objects by their location (Dinosaur or Plant)
    private final Map<Location, Object> field = new HashMap<>();

    // Lists for easy iteration of living objects
    private final List<Dinosaur> dinosaurs = new ArrayList<>();
    private final List<Plant> plants = new ArrayList<>();

    // Current hour of day
    private int currentHour;

    // Maximum fraction of field that can be covered by plants
    public static final double MAX_PLANT_COVERAGE = 0.14;

    /**
     * Construct a field of the given dimensions.
     *
     * @param depth The number of rows in the field
     * @param width The number of columns in the field
     */
    public Field(int depth, int width)
    {
        this.depth = depth;
        this.width = width;
        this.currentHour = 0;
    }

    /**
     * Return the current hour of the day (0–23)
     */
    public int getCurrentHour()
    {
        return currentHour;
    }

    /**
     * Set the current hour of the day (0–23), clamped into range.
     */
    public void setCurrentHour(int hour)
    {
        while(hour < 0)
        {
            hour += 24;
        }

        while(hour >= 24)
        {
            hour -= 24;
        }

        this.currentHour = hour;
    }

    /**
     * Advance the hour by one (wraps at 24)
     */
    public void advanceHour()
    {
        currentHour = (currentHour + 1) % 24;
    }

    /**
     * Place a Dinosaur at a specific location.
     */
    public void placeDinosaur(Dinosaur dino, Location location)
    {
        placeObject(dino, location);
    }

    /**
     * Place a Plant at a specific location.
     */
    public void placePlant(Plant plant, Location location)
    {
        placeObject(plant, location);
    }

    /**
     * Generic object placement.
     * Replaces any existing object at the location.
     */
    public void placeObject(Object obj, Location location)
    {
        if(location == null || obj == null)
        {
            return;
        }

        // Remove old occupant from lists
        Object old = field.get(location);
        if(old != null)
        {
            removeFromLists(old);
        }

        // Place new object
        field.put(location, obj);
        addToLists(obj);
    }

    /**
     * Return the object at a location, if any.
     */
    public Object getObjectAt(Location location)
    {
        return field.get(location);
    }

    /**
     * Return a Dinosaur at a location, or null if none exists.
     */
    public Dinosaur getDinosaurAt(Location location)
    {
        Object obj = field.get(location);
        if(obj instanceof Dinosaur)
        {
            return (Dinosaur) obj;
        }

        return null;
    }

    /**
     * Return a Plant at a location, or null if none exists.
     */
    public Plant getPlantAt(Location location)
    {
        Object obj = field.get(location);
        if(obj instanceof Plant)
        {
            return (Plant) obj;
        }

        return null;
    }

    /**
     * Get a list of free adjacent locations.
     * Free means: no object OR object is dead.
     */
    public List<Location> getFreeAdjacentLocations(Location location)
    {
        List<Location> free = new LinkedList<>();
        List<Location> adjacent = getAdjacentLocations(location);

        for(Location loc : adjacent)
        {
            Object obj = field.get(loc);
            if(obj == null)
            {
                free.add(loc);
            }
            else if(!isObjectAlive(obj))
            {
                free.add(loc);
            }
        }

        return free;
    }

    /**
     * Return a shuffled list of all adjacent locations within bounds.
     * Does not include the location itself.
     */
    public List<Location> getAdjacentLocations(Location location)
    {
        List<Location> locations = new ArrayList<>();

        if(location != null)
        {
            int row = location.row();
            int col = location.col();

            for(int roffset = -1; roffset <= 1; roffset++)
            {
                int nextRow = row + roffset;

                if(nextRow >= 0 && nextRow < depth)
                {
                    for(int coffset = -1; coffset <= 1; coffset++)
                    {
                        int nextCol = col + coffset;

                        if(nextCol >= 0 && nextCol < width)
                        {
                            if(roffset != 0 || coffset != 0)
                            {
                                locations.add(new Location(nextRow, nextCol));
                            }
                        }
                    }
                }
            }

            Collections.shuffle(locations, rand);
        }

        return locations;
    }

    /**
     * Return a random free location in the field
     */
    public Location randomFreeLocation()
    {
        List<Location> free = new ArrayList<>();

        for(int row = 0; row < depth; row++)
        {
            for(int col = 0; col < width; col++)
            {
                Location loc = new Location(row, col);
                Object obj = field.get(loc);

                if(obj == null || !isObjectAlive(obj))
                {
                    free.add(loc);
                }
            }
        }

        if(free.isEmpty())
        {
            return null;
        }

        return free.get(rand.nextInt(free.size()));
    }

    /**
     * Print out field statistics (numbers of dinosaurs and plants by species)
     */
    public void fieldStats(int step, int day, int year, String time)
    {
        Map<String, Integer> counts = new TreeMap<>();

        for(Object obj : field.values())
        {
            if(obj == null)
            {
                continue;
            }

            if(obj instanceof Dinosaur)
            {
                Dinosaur d = (Dinosaur) obj;
                if(d.isAlive())
                {
                    String key = d.getClass().getSimpleName();
                    counts.put(key, counts.getOrDefault(key, 0) + 1);
                }
            }
            else if(obj instanceof Plant)
            {
                Plant p = (Plant) obj;
                if(p.isAlive())
                {
                    String key = p.getClass().getSimpleName();
                    counts.put(key, counts.getOrDefault(key, 0) + 1);
                }
            }
        }

        System.out.println("Step: " + step + " | Day: " + day + " | Year: " + year + " | Time: " + time + " | Populations: " + counts);
    }

    /**
     * Return whether there is at least one predator and one prey alive.
     */
    public boolean isViable()
    {
        boolean predatorFound = false;
        boolean preyFound = false;

        for(Dinosaur d : dinosaurs)
        {
            if(d != null && d.isAlive())
            {
                if(d instanceof Predator)
                {
                    predatorFound = true;
                }
                else if(d instanceof Prey)
                {
                    preyFound = true;
                }
            }

            if(predatorFound && preyFound)
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Return list of dinosaurs
     */
    public List<Dinosaur> getDinosaurs()
    {
        return dinosaurs;
    }

    /**
     * Return list of plants
     */
    public List<Plant> getPlants()
    {
        return plants;
    }

    /**
     * Clear the field (empties grid and lists)
     */
    public void clear()
    {
        field.clear();
        dinosaurs.clear();
        plants.clear();
    }

    /**
     * Return depth of the field
     */
    public int getDepth()
    {
        return depth;
    }

    /**
     * Return width of the field
     */
    public int getWidth()
    {
        return width;
    }

    /* =====================================
     * Internal helpers
     * ===================================== */

    private void addToLists(Object obj)
    {
        if(obj instanceof Dinosaur)
        {
            dinosaurs.add((Dinosaur) obj);
        }
        else if(obj instanceof Plant)
        {
            plants.add((Plant) obj);
        }
    }

    private void removeFromLists(Object obj)
    {
        if(obj instanceof Dinosaur)
        {
            dinosaurs.remove(obj);
        }
        else if(obj instanceof Plant)
        {
            plants.remove(obj);
        }
    }

    /**
     * True if object is alive (Dinosaur or Plant)
     */
    private boolean isObjectAlive(Object obj)
    {
        if(obj instanceof Dinosaur)
        {
            return ((Dinosaur) obj).isAlive();
        }

        if(obj instanceof Plant)
        {
            return ((Plant) obj).isAlive();
        }

        return true;
    }

    /**
     * True if location has no living occupants
     */
    public boolean isLocationFree(Location location)
    {
        if(!isInside(location))
        {
            return false;
        }

        Object obj = field.get(location);

        if(obj == null)
        {
            return true;
        }

        if(obj instanceof Dinosaur)
        {
            Dinosaur dino = (Dinosaur) obj;
            return !dino.isAlive();
        }

        if(obj instanceof Plant)
        {
            Plant plant = (Plant) obj;
            return !plant.isAlive();
        }

        return false;
    }

    /**
     * True if location is inside the field bounds
     */
    public boolean isInside(Location location)
    {
        if(location == null)
        {
            return false;
        }

        return location.row() >= 0 && location.row() < depth
            && location.col() >= 0 && location.col() < width;
    }

    /**
     * Return number of plants of a given class
     */
    public int getPlantCountByClass(Class<?> clazz)
    {
        int count = 0;

        for(Plant p : plants)
        {
            if(p.getClass() == clazz && p.isAlive())
            {
                count++;
            }
        }

        return count;
    }

    /**
     * Return total number of plants
     */
    public int getPlantCount()
    {
        return plants.size();
    }

    /**
     * Grow plants naturally based on weather and random chance
     */
    public void naturalPlantGrowth(Weather weather)
    {
        Random rand = Randomizer.getRandom();

        double multiplier = 1.0;

        switch(weather.getCurrentWeather())
        {
            case RAIN:
                multiplier = 1.1;
                break;
            case DRAUGHT:
                multiplier = 0.3;
                break;
            case PLEASANT:
                multiplier = 1.0;
                break;
            case FOG:
                multiplier = 0.9;
                break;
        }

        double totalCoverage = getPlantCount() / (double)(getWidth() * getDepth());

        if(totalCoverage >= MAX_PLANT_COVERAGE)
        {
            return;
        }

        int attempts = (int)(0.03 * getWidth() * getDepth());

        for(int i = 0; i < attempts; i++)
        {
            if(rand.nextDouble() < 0.09 * multiplier)
            {
                Location loc = randomFreeLocation();

                if(loc == null)
                {
                    continue;
                }

                if(rand.nextBoolean())
                {
                    placePlant(new Tree(loc), loc);
                }
                else
                {
                    placePlant(new TallGrass(loc), loc);
                }
            }
        }
    }
}