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
package us.asciiroth.client;

/**
 * This class uses the same browser detection as GWT in 1.4 so it 
 * should give the same answer.  
 */
public class Profile {
    
    private boolean useExtendedFonts;
    private boolean airProvided;
    private boolean gearsProvided;
    private String testURL;
    private String testBoardID;

    public Profile() {
        airProvided = detectIsAir();
        gearsProvided = detectGearsProvided();
        testURL = detectTestScenarioURL();
        testBoardID = detectTestBoardID();
    }
    public boolean isAirProvided() {
        return airProvided;
    }
    public boolean isGearsProvided() {
        return gearsProvided;
    }
    public boolean isPersistenceProvided() {
        return (airProvided || gearsProvided);
    }
    public String getTestScenarioURL() { 
        return testURL;
    }
    public String getTestBoardID() { 
        return testBoardID;
    }
    
    // As of GWT 1.5 m2, you can get at this with Window.Location...
    public boolean useExtendedFonts() {
        return useExtendedFonts;
    }
    public void setExtendedFonts(boolean useExtendedFonts) {
        this.useExtendedFonts = useExtendedFonts;
    }
    private native String detectTestScenarioURL() /*-{
        if ($doc.location.search) {
            var s = unescape($doc.location.search.substring(1));
            for (var i=s.length-1; i >= 0; i--) {
              if (s.charAt(i) == "\\" || s.charAt(i) == "/") {
                return s.substring(0, i+1);
              }
            }
        }
        return null;
    }-*/;
    private native String detectTestBoardID() /*-{
        if ($doc.location.search) {
            var s = unescape($doc.location.search.substring(1));
            for (var i=s.length-1; i >= 0; i--) {
              if (s.charAt(i) == "\\" || s.charAt(i) == "/") {
                return s.substring(i+1).split(".js")[0];
              }
            }
        }
        return null;
    }-*/;
    private native boolean detectIsAir() /*-{
        return (typeof $wnd.runtime != "undefined");
    }-*/;
    private native boolean detectGearsProvided() /*-{
        return (typeof $wnd.google != "undefined" && typeof $wnd.google.gears != "undefined");
    }-*/;
    
    public native boolean isIE() /*-{
        return ($wnd.navigator.userAgent.indexOf("MSIE") != -1);
    }-*/;
    public native boolean isGecko() /*-{
        return ($wnd.navigator.userAgent.indexOf("Gecko") != -1);
    }-*/;
    public native boolean isOpera() /*-{
        return ($wnd.navigator.userAgent.indexOf("opera") != -1);
    }-*/;
    public native boolean isWebKit() /*-{
        var ua = $wnd.navigator.userAgent.toLowerCase();
        return (ua.indexOf("WebKit") != -1);
    }-*/;
}

