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
import com.google.gwt.http.client.URL;

public class Profile {
    
    private boolean fireBugProvided;
    private boolean airProvided;
    private boolean gearsProvided;
    private String testPath;

    public Profile() {
        fireBugProvided = detectIsFireBug();
        airProvided = detectIsAir();
        gearsProvided = detectGearsProvided();
        testPath = detectTestPath();
        if (testPath != null) {
            testPath = URL.decode(testPath);
        }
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
    public boolean isPersistenceProvided() {
        return (airProvided || gearsProvided);
    }
    /*
    public String getLocation() {
        return location;
    }
    */
    private native String detectTestPath() /*-{
        var s = new String(document.location.search);
        return (s == null || s == "") ? null : s.substring(1);
    }-*/;
    private native String detectLocation() /*-{
        var loc = new String($wnd.location);
        return loc.substring(0, loc.indexOf("Launch.html"));
    }-*/;
    
    private native boolean detectIsFireBug() /*-{
        return (typeof $wnd.console != "undefined" && typeof $wnd.console.firebug != "undefined");
    }-*/;
    private native boolean detectIsAir() /*-{
        return (typeof $wnd.runtime != "undefined");
    }-*/;
    private native boolean detectGearsProvided() /*-{
        return (typeof $wnd.google != "undefined" && typeof $wnd.google.gears != "undefined");
    }-*/;
}

