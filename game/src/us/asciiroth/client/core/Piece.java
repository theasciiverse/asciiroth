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
 * An element of the game board. The contractual obligations of pieces:
 * <p>
 * 1. Piece instances are immutable (items, agents and terrain). Represent state by
 * changing between them, not by changing internal state.
 * <p>
 * 2. Implement a public, static, final String variable named <code>KEY</code> that 
 * provides a short name for the type.
 * <p>
 * 3. A <code>Serializer</code> must be provided for each piece type, that reflects 
 * the state that is passed in to that piece's constructor (this is essentially the 
 * extent to which the piece can be parameterized).   
 * <p>
 * 4. The serializer must be registered with the <code>Registry</code> singleton, 
 * which acts as a caching piece factory. This reuse of pieces, given how frequently
 * many of the pieces reappear on the board, is critical to the performance of the 
 * application.
 *
 */
public interface Piece {

    /**
     * The visible name of the piece.
     * @return  the name of the piece as displayed to the user.
     */
    public String getName();
    /**
     * The symbol to display for this piece.
     * @return  the symbol for this piece
     */
    public Symbol getSymbol();
    
}
