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

import java.util.ArrayList;
import java.util.List;

import us.asciiroth.client.board.Cell;

/**
 * A matrix that can store more than one value per cell.
 *
 */
public class ListMatrix extends Matrix {
    
    private static final List<String> EMPTY_LIST = new ArrayList<String>();

    public boolean add(Cell cell, String object) {
        return getList(true, cell).add(object);
    }
    public Object remove(Cell cell, String object) {
        if (getList(true, cell).remove(object)) {
            return object;
        }
        return null;
    }
    @Override
    public Object get(Cell cell) {
        // Don't know why I'm using false here
        List list = getList(false, cell);
        return list.get(list.indexOf(cell));
    }
    public List getAll(Cell cell) {
        // Don't know why I'm using true here.
        return getList(true, cell);
    }
    public Object last(Cell cell) {
        List list = getList(false, cell);
        return (list.isEmpty()) ? null : list.get(list.size()-1);
    }
    // Don't know how to fix the generics here... I know I'm storing the right stuff.
    @SuppressWarnings("unchecked")
    private List<String> getList(boolean createIfNecessary, Cell cell) {
        List<String> list = (List<String>)super.get(cell);
        if (list == null && createIfNecessary) {
            list = new ArrayList<String>();
            super.add(cell, list);
        }
        return (list == null) ? EMPTY_LIST : list;
    }
}
