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
 * A piece that has color, an important attribute that is used to tie pieces
 * together in the game through the use of "color events". For example, all 
 * triggers fire a color event, and all pieces on the board of the same color 
 * will have their <code>onTrigger</code> method called when this happens, 
 * allowing the trigger to easy change the board.
 * <p>
 * Color is sometimes reflected in the visual appearance of a piece (e.g. keys 
 * and doors), but often it is not. 
 */
public interface HasColor {
    /** The color of this piece. 
     *  @return a Color instance for the piece's color 
     */
    public Color getColor();
}
