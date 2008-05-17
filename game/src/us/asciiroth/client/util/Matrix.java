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
package us.asciiroth.client.util;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import us.asciiroth.client.board.Cell;

/**
 * Sparse matrix implementation, used for storing an object for any given
 * cell of the map.
 *
 * @param <T>
 */
public class Matrix<T> {
    
    /** Data in the matrix mapped to the cell where data is located. */
    protected Map<Cell, T> data;

    /** Constructor. */
    public Matrix() {
        data = new HashMap<Cell, T>();
    }
    public boolean add(Cell cell, T object) {
        if (object == null) {
            throw new RuntimeException("Null added to a matrix");
        }
        if (data.containsKey(cell)) {
            return false;
        }
        return (data.put(cell,object) == null);
    }
    public T remove(Cell cell) {
        return data.remove(cell);
    }
    public T get(Cell cell) {
        return data.get(cell);
    }
    public Collection<Cell> keys() {
        return data.keySet();
    }
    public Collection<T> values() {
        return data.values();
    }
    public void clear() {
        data.clear();
    }
}
