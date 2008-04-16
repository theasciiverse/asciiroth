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
 * A kind of piece that exists on the board above items
 * and terrain, used to handle animation of various kinds
 * like thrown items
 *
 */
public interface Effect extends Piece {
    /**
     * Is this effect transient? If it is not transient, then it must
     * finish before the current board can be saved, either to save the
     * game or to move to a new board (otherwise we do not know what 
     * state to leave the board in).
     *  
     * @return  true if the effect can be ignored when serializing the board,
     *          false if the serialization must wait until this effect is over
     */
    public boolean isTransient();
}
