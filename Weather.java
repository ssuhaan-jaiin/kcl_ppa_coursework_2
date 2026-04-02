/*
 *  _____  _               _____                              _          
 * |  __ \(_)             |  __ \                            (_)         
 * | |  | |_ _ __   ___   | |  | |_   _ _ __   __ _ _ __ ___  _  ___ ___ 
 * | |  | | | '_ \ / _ \  | |  | | | | | '_ \ / _` | '_ ` _ \| |/ __/ __|
 * |__|  | | | | | (_) |  | |__| | |_| | | | (_| | | | | | | | (__\__ \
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
 *             purujit.aggarwal@kcl.ac.uk (k25001897)
 *
 */

import java.util.Random;

/**
 * Handles the weather system for the simulation.
 * Weather influences:
 * - Plant growth rates (rain increases, draught decreases)
 * - Visibility in fog (may block dinosaurs from seeing/eating/breeding)
 * 
 * @authors Purujit Aggarwal & Ssuhaan Jainn
 * Date: 17/02/2026
 */
public class Weather
{
    public enum WeatherType
    {
        PLEASANT,
        RAIN,
        DRAUGHT,
        FOG
    }

    private static final Random rand = Randomizer.getRandom();

    private WeatherType currentWeather;
    private boolean fogBlockedThisHour;

    // Chance that vision is blocked during fog
    private static final double FOG_VISION_FAILURE_CHANCE = 0.40;

    /**
     * Default constructor.
     * Starts with pleasant weather.
     */
    public Weather()
    {
        currentWeather = WeatherType.PLEASANT;
        fogBlockedThisHour = false;
    }

    /**
     * Randomly updates weather each simulation step.
     * Assigns probabilities for rain, draught, fog, and pleasant weather.
     * Updates fogBlockedThisHour for vision effects.
     */
    public void updateWeather()
    {
        int chance = rand.nextInt(100); 

        if(chance < 15)
        {
            // 15%
            currentWeather = WeatherType.RAIN;       
        }
        else if(chance < 25)
        {
            // 10%
            currentWeather = WeatherType.DRAUGHT;    
        }
        else if(chance < 35)
        {
            // 10%
            currentWeather = WeatherType.FOG;        
        }
        else
        {
            // 65%
            currentWeather = WeatherType.PLEASANT;   
        }

        // During fog, 40% chance vision is obstructed
        if(currentWeather == WeatherType.FOG)
        {
            fogBlockedThisHour = (rand.nextDouble() < FOG_VISION_FAILURE_CHANCE);
        }
        else
        {
            fogBlockedThisHour = false;
        }
    }

    /**
     * Returns the current weather type.
     */
    public WeatherType getCurrentWeather()
    {
        return currentWeather;
    }

    /**
     * Returns true if vision is obstructed (fog + chance).
     */
    public boolean visionObstructed()
    {
        return fogBlockedThisHour;
    }

    /**
     * Returns true if it is currently raining.
     */
    public boolean isRain()
    {
        if(currentWeather == WeatherType.RAIN)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    /**
     * Returns true if it is currently draught.
     */
    public boolean isDraught()
    {
        if(currentWeather == WeatherType.DRAUGHT)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    /**
     * Returns true if it is currently foggy.
     */
    public boolean isFog()
    {
        if(currentWeather == WeatherType.FOG)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    @Override
    public String toString()
    {
        return currentWeather.toString();
    }
}