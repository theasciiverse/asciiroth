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

import us.asciiroth.client.util.Util;

public class Symbol {
    
    protected String entity;
    protected Color color;
    protected Color outsideColor;
    protected Color background;
    protected Color outsideBackground;
    
    public Symbol(String entity, Color color) {
        this(entity, color, null);
    }
    public Symbol(String entity, Color color, Color background) {
        this.entity = entity;
        this.color = color;
        this.background = background;
        setOutside(color, background);
    }
    public Symbol setOutside(Color outsideColor) {
        this.outsideColor = outsideColor;
        return this;
    }
    public Symbol setOutside(Color outsideColor, Color outsideBackground) {
        this.outsideColor = outsideColor;
        this.outsideBackground = outsideBackground;
        return this;
    }
    public String getEntity() {
        return entity;
    }
    public Color getBackground(boolean outside) {
        return (outside) ? outsideBackground : background;
    }
    public Color getColor(boolean outside) {
        return (outside) ? outsideColor : color;
    }
    public String toString() {
        String colorStr = (color != null) ? color.toString() : "";
        String bgcolorStr = (background != null) ? background.toString() : "";
        return Util.renderSymbol(entity, colorStr, bgcolorStr);
    }
}
