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

import com.google.gwt.core.client.GWT;

public class Profile {
    
    private boolean fireBugProvided;
    private boolean airProvided;
    private boolean gearsProvided;
    private boolean operaProvided;
    private String testURL;
    private String testBoardID;

    public Profile() {
        fireBugProvided = detectIsFireBug();
        airProvided = detectIsAir();
        operaProvided = detectIsOpera();
        gearsProvided = detectGearsProvided();
        testURL = detectTestScenarioURL();
        testBoardID = detectTestBoardID();
    }
    public boolean isHosted() {
        return !GWT.isScript();
    }
    public boolean isFireBug() {
        return fireBugProvided;
    }
    public boolean isAirProvided() {
        return airProvided;
    }
    public boolean isGearsProvided() {
        return gearsProvided;
    }
    public boolean isOpera() {
        return operaProvided;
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
    private native boolean detectIsFireBug() /*-{
        return (typeof $wnd.console != "undefined" && typeof $wnd.console.firebug != "undefined");
    }-*/;
    private native boolean detectIsAir() /*-{
        return (typeof $wnd.runtime != "undefined");
    }-*/;
    private native boolean detectIsOpera() /*-{
        return (typeof $wnd.opera != "undefined");
    }-*/;
    private native boolean detectGearsProvided() /*-{
        return (typeof $wnd.google != "undefined" && typeof $wnd.google.gears != "undefined");
    }-*/;
}

