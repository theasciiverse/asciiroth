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
package us.asciiroth.client.ui;

import us.asciiroth.client.util.Profile;

import com.google.gwt.core.client.GWT;

/** Simple logging class. */
public class Log {

    private static Log instance = new Log();
    public static Log get() {
        return instance;
    }
    
    public Log() {
        profile = new Profile();
    }
    
    private Profile profile;
	
	public void debug(String message) {
        if (profile.isHosted()) {
            GWT.log(message, null);
        } else if (profile.isFireBug()) {
            logToFirebug(message);
        } else if (profile.isAirProvided()) {
            logToAir(message);
        } else if (profile.isOpera()) {
            logToOpera(message);
        }
	}
	
	private native void logToFirebug(String message) /*-{
        $wnd.console.debug(message);
	}-*/;
    private native void logToAir(String message) /*-{
        $wnd.air.trace(message);
    }-*/;
    private native void logToOpera(String message) /*-{
        $wnd.opera.postError(message);
    }-*/;
}
