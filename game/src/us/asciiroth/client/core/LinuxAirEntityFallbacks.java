/**
 * Copyright 2008 Alx Dark
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 *     
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.    
 */
package us.asciiroth.client.core;

/**
 * AIR is an alpha on Linux and it shows in the font support.
 *
 */
public class LinuxAirEntityFallbacks extends NoEntityFallbacks {
    public LinuxAirEntityFallbacks() {
        fallbacks.put("&#183;", "&bull;"); // Paralysis Bullet
        fallbacks.put("&oplus;", "&Theta;"); // Euclidean Transporter
        fallbacks.put("&otimes;", "&Phi;"); // Euclidean Transporter
        fallbacks.put("&#10048;", "&#969;"); // Flowers
        fallbacks.put("&#1488;", "&Delta;"); // asciiroth
        fallbacks.put("&#8578;", "&copy;"); // well
        fallbacks.put("&#8803;", "&equiv;"); // Bookshelf
        fallbacks.put("&#8852;", "_"); // Empty Chest
        fallbacks.put("&#8864;", "x"); // Chest/Crate
        fallbacks.put("&#8903;", "N"); // Shooter
        fallbacks.put("&#9690;", "&#9572;"); // Throne
        fallbacks.put("&#9691;", "&#9575;"); // Throne
        fallbacks.put("&#9765;", "&rho;"); // Silver Ankh 
        fallbacks.put("&#9768;", "&plusmn;"); // Sign
        fallbacks.put("&and;", "^"); // Impassable Cliffs
        fallbacks.put("&cong;", "&equiv;"); // Bee Hive
        fallbacks.put("&cup;", "U"); // Pit 
        fallbacks.put("&curren;", "&cent;"); // farthapod
        fallbacks.put("&isin;", "E"); // Golden Harp 
        fallbacks.put("&perp;", ","); // stump
        fallbacks.put("&prop;", "&fnof;"); // Fish
        fallbacks.put("&rceil;", "|"); // Fishing Pole
        fallbacks.put("&there4;", ":"); //  Weakray
        fallbacks.put("&upsih;", "Y"); // Willow, etc.
        fallbacks.put("&weierp;", "&lambda;"); // Lightning Lizard        
    }
    @Override
    public String fallback(String entity) {
        String fallback = fallbacks.get(entity);
        return (fallback == null) ? entity : fallback;
    }
}
