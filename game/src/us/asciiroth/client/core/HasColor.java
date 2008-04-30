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
 * A piece that has color. Color is sometimes reflected in the visual 
 * appearance of a piece (e.g. keys and doors), but it does not have to be.
 * <p>
 * This interface is <em>almost</em> unnecessary... but see <code>ColorConverter</code>, 
 * which does need to differentiate such pieces. 
 */
public interface HasColor {
    /** The color of this piece. 
     *  @return a Color instance for the piece's color 
     */
    public Color getColor();
}
