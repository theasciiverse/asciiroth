package us.asciiroth.client.core;

/**
 * This is the easiest, but not necessarily the prettiest way to do this
 * and know for a fact that it is working.
 *
 */
public class Fallbacks {

    public static String getFinalEntity(String entity) {
        // No fallbacks to start.
        if (Game.get().getProfile().isIE()) {
            
        }
        return entity;
        
    }
    
}
