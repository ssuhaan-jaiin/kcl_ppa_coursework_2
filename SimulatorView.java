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


import java.awt.*;
import javax.swing.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A graphical view of the simulation grid.
 * The view displays a colored rectangle for each location 
 * representing its contents. It uses a default background color.
 * Colors for each type of species can be defined using the
 * setColor method.
 */
public class SimulatorView extends JFrame
{
    // Colors used for empty locations.
    private static final Color EMPTY_COLOR = Color.white;

    // Color used for objects that have no defined color.
    private static final Color UNKNOWN_COLOR = Color.gray;

    private final String STEP_PREFIX = "Step: ";
    private final String POPULATION_PREFIX = "Population: ";
    private final JLabel stepLabel;
    private final JLabel population;
    private final JLabel timeLabel;
    private final FieldView fieldView;
    
    // A map for storing colors for participants in the simulation
    private final Map<Class<?>, Color> colors;
    // A statistics object computing and storing simulation information
    private final FieldStats stats;

    /**
     * Create a view of the given width and height.
     * @param height The simulation's height.
     * @param width  The simulation's width.
     */
    public SimulatorView(int height, int width)
    {
        stats = new FieldStats();
        colors = new LinkedHashMap<>();


        // Predators — Red Shades
        setColor(Trex.class, new Color(255, 69, 0));        
        setColor(Velociraptor.class, new Color(178, 34, 34)); 
        setColor(Allosaurus.class, new Color(255, 140, 0));  
        
        // Prey — Blue Shades
        setColor(Triceratops.class, new Color(135, 206, 250)); 
        setColor(Stegosaurus.class, new Color(65, 105, 225));   
        setColor(Diplodocus.class, new Color(75, 0, 130));      

        //Plants
        setColor(Tree.class, new Color(0, 100, 0));      
        setColor(TallGrass.class, new Color(152, 251, 152));
        
        setTitle("Dino Dynamics");
    
        stepLabel = new JLabel(STEP_PREFIX, JLabel.CENTER);
        timeLabel = new JLabel("Time : 12:00 | Hour: 0 | Day: 0 | Year: 0", JLabel.CENTER);
        population = new JLabel(POPULATION_PREFIX, JLabel.CENTER);
    
        setLocation(100, 50);
        
        fieldView = new FieldView(height, width);
    
        Container contents = getContentPane();
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        topPanel.add(stepLabel);
        topPanel.add(timeLabel);
        contents.add(topPanel, BorderLayout.NORTH);
    
        contents.add(fieldView, BorderLayout.CENTER);
        contents.add(population, BorderLayout.SOUTH);
    
        pack();
        setVisible(true);
    }
    
    /**
     * Define a color to be used for a given class of animal.
     * @param animalClass The animal's Class object.
     * @param color The color to be used for the given class.
     */
    public void setColor(Class<?> dinosaurClass, Color color)
    {
        colors.put(dinosaurClass, color);
    }

    /**
     * @return The color to be used for a given class of animal.
     */
    private Color getColor(Class<?> dinosaurClass)
    {
        Color col = colors.get(dinosaurClass);
        if(col == null) {
            // no color defined for this class
            return UNKNOWN_COLOR;
        }
        else {
            return col;
        }
    }

    /**
     * Show the current status of the field.
     * @param step Which iteration step it is.
     * @param field The field whose status is to be displayed.
     */
    public void showStatus(int step, Field field, int currentHour, int currentDay, int currentYear, Weather weather)
    {
        if(!isVisible()) {
            setVisible(true);
        }
    
        stepLabel.setText(STEP_PREFIX + step);
        stats.reset();
        
        fieldView.preparePaint();
    
        for(int row = 0; row < field.getDepth(); row++) {
            for(int col = 0; col < field.getWidth(); col++) {
                Location loc = new Location(row, col);
                Object obj = field.getObjectAt(loc);  // get any object: dinosaur or plant
                if(obj != null) {
                    stats.incrementCount(obj.getClass());
                    fieldView.drawMark(col, row, getColor(obj.getClass()));
                }
                else {
                    fieldView.drawMark(col, row, EMPTY_COLOR);
                }
            }
        }
        stats.countFinished();
    
        population.setText(POPULATION_PREFIX + stats.getPopulationDetails(field));
    
        //Modified from source code - for the simulator view
        String hourString = String.format("%02d:00", currentHour);
        timeLabel.setText(
            "Time: " + hourString +
            " | Hour: " + currentHour +
            " | Day: " + currentDay +
            " | Year: " + currentYear +
            " | Weather: " + weather.getCurrentWeather()
        );
    
        fieldView.repaint();
    }

    /**
     * Determine whether the simulation should continue to run.
     * @return true If there is more than one species alive.
     */
    public boolean isViable(Field field)
    {
        return stats.isViable(field);
    }
    
    /**
     * Provide a graphical view of a rectangular field. This is 
     * a nested class (a class defined inside a class) which
     * defines a custom component for the user interface. This
     * component displays the field.
     * This is rather advanced GUI stuff - you can ignore this 
     * for your project if you like.
     */
    private class FieldView extends JPanel
    {
        private final int GRID_VIEW_SCALING_FACTOR = 6;

        private final int gridWidth, gridHeight;
        private int xScale, yScale;
        Dimension size;
        private Graphics g;
        private Image fieldImage;

        /**
         * Create a new FieldView component.
         */
        public FieldView(int height, int width)
        {
            gridHeight = height;
            gridWidth = width;
            size = new Dimension(0, 0);
        }

        /**
         * Tell the GUI manager how big we would like to be.
         */
        public Dimension getPreferredSize()
        {
            return new Dimension(gridWidth * GRID_VIEW_SCALING_FACTOR,
                                 gridHeight * GRID_VIEW_SCALING_FACTOR);
        }

        /**
         * Prepare for a new round of painting. Since the component
         * may be resized, compute the scaling factor again.
         */
        public void preparePaint()
        {
            if(! size.equals(getSize())) {  // if the size has changed...
                size = getSize();
                fieldImage = fieldView.createImage(size.width, size.height);
                g = fieldImage.getGraphics();

                xScale = size.width / gridWidth;
                if(xScale < 1) {
                    xScale = GRID_VIEW_SCALING_FACTOR;
                }
                yScale = size.height / gridHeight;
                if(yScale < 1) {
                    yScale = GRID_VIEW_SCALING_FACTOR;
                }
            }
        }
        
        /**
         * Paint on grid location on this field in a given color.
         */
        public void drawMark(int x, int y, Color color)
        {
            g.setColor(color);
            g.fillRect(x * xScale, y * yScale, xScale-1, yScale-1);
        }

        /**
         * The field view component needs to be redisplayed. Copy the
         * internal image to screen.
         */
        public void paintComponent(Graphics g)
        {
            if(fieldImage != null) {
                Dimension currentSize = getSize();
                if(size.equals(currentSize)) {
                    g.drawImage(fieldImage, 0, 0, null);
                }
                else {
                    // Rescale the previous image.
                    g.drawImage(fieldImage, 0, 0, currentSize.width, currentSize.height, null);
                }
            }
        }
    }
}
