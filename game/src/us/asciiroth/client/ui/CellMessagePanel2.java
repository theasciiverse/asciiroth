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

import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

import com.google.gwt.user.client.Element;

public class CellMessagePanel2 extends CellPanel {
    
    private long lastVisited;
    private Element td;
    private List<String> messages;
    
    public CellMessagePanel2() {
        super("n-message", false, false);
        this.messages = new ArrayList<String>();
    }
    public Element getTd() {
        return td;
    }
    public void reset(Element element) {
        this.td = element;
        label.setHTML("");
    }
    public boolean isInUse() {
        return (td != null);
    }
    public long getLastVisited() {
        return lastVisited;
    }
    public void clearMessages() {
        messages.clear();
    }
    public void addMessage(String message) {
        lastVisited = new Date().getTime();
        messages.add(message);
        
        StringBuilder sb = new StringBuilder();
        for (Iterator<String> i = messages.iterator(); i.hasNext();) {
            sb.append(i.next());
            if (i.hasNext()) {
                sb.append("<br/>");
            }
        }
        label.setHTML(sb.toString());
    }
    public void display(final int left, final int top) {
        setPopupPositionAndShow(new PositionCallback() {
            public void setPosition(int offsetWidth, int offsetHeight) {
                setPopupPosition(left, top);
            }
        });
    }
    public boolean overlaps(CellMessagePanel2 peer) {
        int peerX = peer.getAbsoluteLeft();
        int peerY = peer.getAbsoluteTop();
        int peerWidth = peer.getOffsetWidth()+peerX;
        int peerHeight = peer.getOffsetHeight()+peerY;
        return overlaps(peerX, peerY, peerWidth, peerHeight);
    }
    public boolean overlaps(Element td) {
        int peerX = td.getAbsoluteLeft();
        int peerY = td.getAbsoluteTop();
        int peerWidth = td.getOffsetWidth()+peerX;
        int peerHeight = td.getOffsetHeight()+peerY;
        return overlaps(peerX, peerY, peerWidth, peerHeight);
    }
    private boolean overlaps(int peerLeft, int peerTop, int peerRight, int peerBottom) {
        int left = getAbsoluteLeft();
        int top = getAbsoluteTop();
        int right = left+getOffsetWidth();
        int bottom = top+getOffsetHeight();
        
        // The reverse of tests that verify the rectangles do NOT overlap
        return !(bottom < peerTop || top > peerBottom || right < peerLeft || left > peerRight);
    }
}
