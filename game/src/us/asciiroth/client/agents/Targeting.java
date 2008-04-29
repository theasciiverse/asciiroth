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
package us.asciiroth.client.agents;


public class Targeting {

    // narrow sideways movement... tumbleweeds aren't going to go perpendicular
    // to the wind
    
    private boolean doRandom;
    private boolean doVisited;
    private int range;
    private boolean attackPlayer;
    
    public Targeting() {
    }
    /** 
     * Does this targeting specification only includes moving toward the player?
     * If so, we can use a fast algorythm for this. 
     * @return  true if this targeting specification only includes directly 
     *          moving toward the player and no other targeting strategy
     */
    public boolean targetsPlayerOnly() {
        return (attackPlayer && !doVisited);
    }
    public boolean attackPlayer() {
        return attackPlayer;
    }
    public Targeting setAttackPlayer(boolean attackPlayer) {
        this.attackPlayer = attackPlayer;
        return this;
    }
    public boolean doRandom() {
        return doRandom;
    }
    public Targeting setDoRandom(boolean doRandom) {
        this.doRandom = doRandom;
        return this;
    }
    public boolean doVisited() {
        return doVisited;
    }
    public Targeting setDoVisited(boolean doVisited) {
        this.doVisited = doVisited;
        return this;
    }
    public int getRange() {
        return range;
    }
    public Targeting setRange(int range) {
        this.range = range;
        return this;
    }
}
