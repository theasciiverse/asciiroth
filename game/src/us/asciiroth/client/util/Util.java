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

import us.asciiroth.client.Registry;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TerrainProxy;
import us.asciiroth.client.ui.ErrorDialog;
import us.asciiroth.client.ui.Log;

import com.google.gwt.core.client.JavaScriptObject;
import com.google.gwt.core.client.GWT.UncaughtExceptionHandler;
import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Element;

/**
 * Static utility methods for the game.
 *
 */
public class Util {
         
    private static final String INSTANCE_PALETTE_FORMAT = 
        "<span class='{0}' style='color: {1}; background-color: {2}'>{3}</span>";
    private static final String TYPE_PALETTE_FORMAT = 
        "<span class='{0}' style='color: {1}; background-color: {2}'>{3}</span>&emsp;{4}";
    
    // This is frickin' insane, but used for performance reasons. Except someplaces we just
    // concatenate them, which is slower than array joins, or use the templates below, which
    // are actually comprehensible.
    private static final String S1 = "<span class='s' style='color: ";
    private static final String S2 = "; background-color: ";
    private static final String S3 = "'>";
    private static final String S4 = "</span>";
    private static final String S5 = "&emsp;";

    private static final String S6 = "<span class='";
    private static final String S7 = "' style='color: ";
    private static final String S8 = "; background-color: ";
    private static final String S9 = "'>";
    private static final String S10 = "</span>";
    
    
    public static String indef(String phrase, Item item) {
        if (item.getName().startsWith("The ")) {
            return format(phrase, item.getName());
        }
        String article = (item.getName().substring(0,1).matches("[aeiou]")) ? "an" : "a";
        String s = format(phrase, article + " " + item.getName());
        return s.substring(0,1).toUpperCase() + s.substring(1).toLowerCase();
        // return format(phrase, article + " " + item.getName().toLowerCase());
    }
    
    public static String def(String phrase, Item item) {
        if (item.getName().startsWith("The ")) {
            return format(phrase, item.getName());
        }
        String s = format(phrase, "the " + item.getName());
        return s.substring(0,1).toUpperCase() + s.substring(1).toLowerCase();
    }

    /**
     * Given a base color and an alternate, oscillate between them. I'm sure there's
     * better ways to do this, but this works (== looks cool).
     * @param c1
     * @param c2
     * @param tick
     * @return  new color
     */
    public static Color oscillate(Color c1, Color c2, int rate, int tick) {
        if (c1 == null) {
            c1 = Color.BLACK;
        }
        if (c2 == null) {
            c1 = Color.BLACK;
        }
        int red = oscillateComponent(c1.getRed(), c2.getRed(), rate, tick);
        int green = oscillateComponent(c1.getGreen(), c2.getGreen(), rate, tick);
        int blue = oscillateComponent(c1.getBlue(), c2.getBlue(), rate, tick);
        return new Color(red, green, blue);
    }
    
    private static int oscillateComponent(int c1, int c2, int rate, int tick) {
        // TODO: This is just really so ugly. But I'm not touching it, because
        // it's midnight, and it works, quite well.
        int diff = Math.abs(c1-c2);
        int lower = (c1 < c2) ? c1 : c2;
        int higher = (c1 < c2) ? c2 : c1;
        boolean headingUp = (c1<c2);
        
        if (diff == 0) {
            return lower;
        }
        // ceil ensures that it will go past the ends. actually the boundary
        // adjust below probably does it.
        int steps = (int)Math.ceil(diff/rate);
        
        int inc = (Math.abs((tick%(rate*2)) - rate) * steps);
        
        int finalC = (headingUp) ? lower + inc : higher - inc;
        
        if (finalC < lower) {
            finalC = lower;
        } else if (tick%(rate*2) == (rate*2)-1) {
            finalC = higher;
        }
        return finalC;
    }
    
    /**
     * Given a color component (RGB, 0-255) goal and current value,
     * return a color that moves toward the increment toward the goal.
     * 
     * TODO: This needs some help. The functions above will/should replace this.
     * 
     * @param goal
     * @param current
     * @param inc
     * @return  a new value between the current and the goal
     */
    public static int adjustColor(int goal, int current, int inc) {
        int value = current;
        if (goal > current) {
            value += inc;
            if (value > goal) {
                value = goal;
            }
        } else if (goal < current) {
            value -= inc;
            if (value < goal) {
                value = goal;
            }
        }
        return value;
    }
    
    public static boolean isNotBlank(String str) {
        return !Util.isBlank(str);
    }
    
    public static boolean isBlank(String str) {
        if (str == null || str.length() == 0) {
            return true;
        }
        for (int i=0, len = str.length(); i < len; ++i) {
            if (str.charAt(i) != ' ') {
                return false;
            }
        }
        return true;
    }
    
    public static String renderSymbolForTypePalette(Piece piece) {
        Symbol symbol = piece.getSymbol();
        String color = (symbol.getColor(false) != null) ? symbol.getColor(false).toString() : "inherit";
        String bgcolor = (symbol.getBackground(false) != null) ? symbol.getBackground(false).toString() : "inherit";
        return Util.format(TYPE_PALETTE_FORMAT,
            (piece instanceof TerrainProxy) ? "sc" : "s",
            color, bgcolor, symbol.getEntity(), Util.getType(piece) );
    }
    
    /**
     * Render the symbol for a piece. This would be the fourth way this happens, always in a span, too.
     * @param piece
     * @return  an HTML string rendering the terrain with a tick if it has been augmented
     */
    public static String renderSymbolForInstancePalette(Piece piece) {
        Symbol symbol = piece.getSymbol();
        String color = (symbol.getColor(false) != null) ? symbol.getColor(false).toString() : "inherit";
        String bgcolor = (symbol.getBackground(false) != null) ? symbol.getBackground(false).toString() : "inherit";
        return Util.format(INSTANCE_PALETTE_FORMAT,
            (piece instanceof TerrainProxy) ? "sc" : "s",
            color, bgcolor, symbol.getEntity());
    }
    
    public static native String renderSymbol(String className, String entity, String color, String bgcolor) /*-{
        return [
            @us.asciiroth.client.util.Util::S6,
            className,
            @us.asciiroth.client.util.Util::S7,
            color,
            @us.asciiroth.client.util.Util::S8,
            bgcolor,
            @us.asciiroth.client.util.Util::S9,
            entity,
            @us.asciiroth.client.util.Util::S10
        ].join("");
    }-*/;    
    
    public static native String renderSymbol(String entity, String color, String bgcolor) /*-{
        return [
            @us.asciiroth.client.util.Util::S1,
            color,
            @us.asciiroth.client.util.Util::S2,
            bgcolor,
            @us.asciiroth.client.util.Util::S3,
            entity,
            @us.asciiroth.client.util.Util::S4
        ].join("");
    }-*/;
    
    public static String renderSymbolAndLabel(boolean outside, Piece piece, int count) {
        Symbol symbol = piece.getSymbol();
        String color = (symbol.getColor(outside) != null) ? symbol.getColor(outside).toString() : "inherit";
        String bgcolor = (symbol.getBackground(outside) != null) ? symbol.getBackground(outside).toString() : "inherit";
        return renderSymbolAndLabel(symbol.getEntity(), color, bgcolor, piece.getName(), count);
    }
    
    public static String renderSymbolAndLabel(String entity, String color, String bgcolor, String name, int count) {
        String p = (count > 1) ? (" (x"+count+")") : "";
        return S1+color+S2+bgcolor+S3+entity+S4+S5+name+p;
    }
    
    /**
     * Get the simple name for this class (the class name without the package), 
     * which is used for serializing and deserializing pieces. GWT doesn't support
     * the Java library methods for this such as Class.class.getSimpleName().
     * @param c     the class of the piece
     * @return      the string simple name of the class
     */
    public static String getType(Class c) {
        if (c == null) {
            return null;
        }
        return c.getName().substring(c.getName().lastIndexOf(".")+1);
    }
    
    /**
     * Get the simple name of this object's class, which is used for serializing 
     * and deserializing pieces in the game. GWT doesn't support the Java library
     * methods for this such as obj.getClass().getSimpleName().
     * @param obj   a piece
     * @return      the string simple name of the class
     */
    public static String getType(Object obj) {
        if (obj == null) {
            return null;
        }
        String s = obj.getClass().getName();
        return s.substring(s.lastIndexOf(".")+1);
    }
    
    /**
     * A generic uncaught exception handler that defers to the minimal logging
     * implementation. Registered for both the game and the editor, currently.
     */
    public static final UncaughtExceptionHandler UNCAUGHT_EXCEPTION_HANDLER = new UncaughtExceptionHandler() {
        public void onUncaughtException(Throwable e) {
            Log.get().debug(e.getClass().getName() + ": " + e.getMessage());
            showError(e.getClass().getName() + ":<br>" + e.getMessage());
            /*
            if (e.getStackTrace() != null) {
                for (int i=0; i < e.getStackTrace().length; i++) {
                    StackTraceElement ste = e.getStackTrace()[i];
                    logger.debug(ste.getClassName() + " " + ste.getMethodName() + " " + ste.getLineNumber());
                }
            }
            */
        }
    };
    
    /**
     * Show an error to the user. This could just as well be a Window.alert() 
     * dialog... 
     * @param error
     */
    public static void showError(String error) {
        ErrorDialog errorDialog = new ErrorDialog(error);
        errorDialog.display();        
    }
    
    /**
     * Set the opacity on this element. Does not account for opacity in Internet
     * Explorer. I feel this is likely to be fixed by IE8, least I hope.
     * 
     * @param el
     * @param opacity   a double value for opacity (from 0.0 to 1.0)
     */
    public static void setOpacity(Element el, double opacity) {
        if (opacity < 0.00001) {
            opacity = 0.0;
        }
        if (opacity > 1.0) {
            opacity = 1.0;
        }
        DOM.setStyleAttribute(el, "opacity", Double.toString(opacity));
    }    
    
    /**
     * Get an item of a similar type, but change it to the specified color.
     * @param item      the item serving as a prototype
     * @param color     the new color for the new item created
     * @return          the item with a new color.
     */
    public static Item getItemOtherColor(Item item, Color color) {
        String key = Registry.get().getKey((Item)item);
        key = key.replaceAll("\\b"+item.getColor().getName()+"\\b", color.getName());
        return (Item)Registry.get().getPiece(key);
    }
    
    /**
     * Return a value or the lower/upper bound of a range within which the 
     * value should fall.
     * @param value     the value being tested
     * @param lower     the lowest number that can be returned
     * @param upper     the highest number that can be returned
     * @return          the value, or the lower/upper value if the provided
     *                  value falls outside of the range
     */
    public static int inRange(int value, int lower, int upper) {
        return (value < lower) ? lower : (value > upper) ? upper : value;
    }
   
    /**
     * Format a string of the format "This is a {0} format string {1}" by 
     * substituting the string values provided (there must be one for each
     * braced substitution marker in the string). 
     * @param format    a string to format
     * @param values    one or more values to substitute into the string.
     * @return          the formatted string
     */
    public static String format(String format, String... values) {
        return Util.format(format, convert(values));
    }

    /**
     * Format a string of the format "This is a {0} format string {1}" by 
     * substituting the int values provided (there must be one for each
     * braced substitution marker in the string). 
     * @param format    a string to format
     * @param values    one or more values to substitute into the string.
     * @return          the formatted string
     */
    public static String format(String format, int... values) {
        return Util.format(format, convert(values));
    }

    // Ext's String.format() method.
    
    private static native String format(String format, JavaScriptObject values) /*-{
        return format.replace(/\{(\d+)\}/g, function(m, i){
            return (values[i] == null) ? "" : values[i];
        });        
    }-*/;
    
    // Interesting fix to an annoying problem:
    // http://www.ibm.com/developerworks/web/library/j-gwtcontrols/
    
    private static JavaScriptObject convert(String[] array) { 
        JavaScriptObject result = newJSArray(array.length); 
        for (int i = 0; i<array.length; i++) { 
          arraySet(result, i, array[i]); 
        } 
        return result; 
    }

    private static JavaScriptObject convert(int[] array) { 
        JavaScriptObject result = newJSArray(array.length); 
        for (int i = 0; i<array.length; i++) { 
          arraySet(result, i, array[i]); 
        } 
        return result; 
    }
    
    private static native void arraySet(JavaScriptObject array, int index, String value) /*-{ 
        array[index] = value; 
    }-*/;
    private static native void arraySet(JavaScriptObject array, int index, int value) /*-{ 
        array[index] = value; 
    }-*/;
    
    private static native JavaScriptObject newJSArray(int length) /*-{ 
        return new Array(length);  
    }-*/;     

}
