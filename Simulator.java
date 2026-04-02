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

import java.util.List;
import java.util.Random;

/**
 * Main simulation controller.
 * Handles time, weather, population updates, and rendering.
 */
public class Simulator {

    // Default grid size if invalid values are provided
    private static final int DEFAULT_WIDTH = 120;
    private static final int DEFAULT_DEPTH = 120;

    private Field field;
    // Total simulation steps elapsed
    private int step;                 
    private final SimulatorView view;

    // Time tracking
    private int currentHour;          
    private int currentDay;           
    private int currentYear;          

    // Global weather system
    private Weather weather;          


    /**
     * Create simulator with default field size.
     */
    public Simulator() {
        this(DEFAULT_DEPTH, DEFAULT_WIDTH);
    }

    /**
     * Create simulator with custom field size.
     */
    public Simulator(int depth, int width) {

        // Validate dimensions before creating the field
        if (width <= 0 || depth <= 0) {
            System.out.println("Dimensions must be greater than zero.");
            System.out.println("Using default values instead.");
            depth = DEFAULT_DEPTH;
            width = DEFAULT_WIDTH;
        }
        // Create simulation grid, GUI, weather system
        field = new Field(depth, width);  
        view = new SimulatorView(depth, width); 
        weather = new Weather();         

        reset();
    }

    /**
     * Run a long simulation (7000 steps).
     */
    public void runLongSimulation() {
        simulate(7000);
    }

    /**
     * Run simulation for a specific number of steps.
     */
    public void simulate(int numSteps) {
        // Show initial stats
        reportStats(); 
        for (int n = 1; n <= numSteps && field.isViable(); n++) {
            simulateOneStep();
        }
    }

    /**
     * Execute one simulation step (1 hour).
     */
    public void simulateOneStep() {

        //Advance the step
        step++; 

        // Prepare a new field for the next state
        Field nextFieldState = new Field(field.getDepth(), field.getWidth());

        // Let all dinosaurs act
        List<Dinosaur> dinosaurs = field.getDinosaurs();
        for (Dinosaur dino : dinosaurs) {
            dino.act(field, nextFieldState, weather);
        }

        // Let all plants act
        for (Plant plant : field.getPlants()) {
            plant.act(field, nextFieldState, weather);
        }

        // Replace old field with updated state
        field = nextFieldState;

        // Remove dead organisms
        field.getDinosaurs().removeIf(d -> !d.isAlive());
        field.getPlants().removeIf(p -> !p.isAlive());

        // Natural plant spreading
        field.naturalPlantGrowth(weather);

        //Time System
        currentHour++;

        if (currentHour >= 24) {
            currentHour = 0;
            currentDay++;

            // Increment year every 365 days
            if (currentDay % 365 == 0) {
                currentYear++;
            }
        }

        // Sync field with current hour
        field.setCurrentHour(currentHour);

        // Update weather each step
        weather.updateWeather();

        // Show updated statistics and GUI
        reportStats();
        view.showStatus(step, field, currentHour, currentDay, currentYear, weather);

        //Small pause
        delay(1);  
    }

    /**
     * Simulate a given number of full days.
     */
    public void simulateDays(int numDays) {
        for (int i = 0; i < numDays * 24; i++) {
            simulateOneStep();
        }
    }

    /**
     * Simulate a given number of full years.
     */
    public void simulateYears(int numYears) {
        simulateDays(numYears * 365);
    }

    /**
     * Reset simulation back to starting state.
     */
    public void reset() {

        step = 0;
        currentHour = 0;
        currentDay = 0;
        currentYear = 0;

        // Create a new empty field
        field = new Field(field.getDepth(), field.getWidth());

        //Adding organisms
        populate();

        view.showStatus(step, field, currentHour, currentDay, currentYear, weather);
    }

    /**
     * Populate field randomly with dinosaurs and plants.
     */
    private void populate() {

        Random rand = Randomizer.getRandom();
        field.clear();

        //Declare the starting grid spawn probabilites
        final double PREDATOR_PROB = 0.03;
        final double HERBIVORE_PROB = 0.2;
        final double TALLGRASS_PROB = 0.10;
        final double TREE_PROB = 0.08;

        for (int row = 0; row < field.getDepth(); row++) {
            for (int col = 0; col < field.getWidth(); col++) {

                Location loc = new Location(row, col);
                double roll = rand.nextDouble();

                // Spawn predators randomly
                if (roll < PREDATOR_PROB) {

                    double predatorRoll = rand.nextDouble();

                    if (predatorRoll < 0.33)
                        field.placeDinosaur(new Trex(loc), loc);
                    else if (predatorRoll < 0.66)
                        field.placeDinosaur(new Velociraptor(loc), loc);
                    else
                        field.placeDinosaur(new Allosaurus(loc), loc);
                }

                // Spawn pret randomly
                else if (roll < PREDATOR_PROB + HERBIVORE_PROB) {

                    double herbRoll = rand.nextDouble();

                    if (herbRoll < 0.33)
                        field.placeDinosaur(new Triceratops(loc), loc);
                    else if (herbRoll < 0.66)
                        field.placeDinosaur(new Stegosaurus(loc), loc);
                    else
                        field.placeDinosaur(new Diplodocus(loc), loc);
                }

                // Spawn grass
                else if (roll < PREDATOR_PROB + HERBIVORE_PROB + TALLGRASS_PROB) {
                    field.placePlant(new TallGrass(loc), loc);
                }

                // Spawn trees
                else if (roll < PREDATOR_PROB + HERBIVORE_PROB + TALLGRASS_PROB + TREE_PROB) {
                    field.placePlant(new Tree(loc), loc);
                }

                // Otherwise leave empty
            }
        }
    }

    /**
     * Display simulation statistics.
     */
    public void reportStats() {

        //String to generate 2 digit padded times
        String hourString = String.format("%02d:00", currentHour);
        field.fieldStats(step, currentDay, currentYear, hourString);
    }

    /**
     * Pause simulation briefly for smoother animation.
     */
    private void delay(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            // Ignore interruption
        }
    }
    
    
    

}