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

import java.util.List;

import com.google.gwt.user.client.Element;

public class CellMessagePanel2 extends CellPanel {
    
    private Element td;
    
    public CellMessagePanel2() {
        super("n-message", false, false);
    }
    public Element getTd() {
        return td;
    }
    public void setTd(Element element) {
        this.td = element;
    }
    public boolean isInUse() {
        return (td != null);
    }
    public void setMessages(List messages) {
        StringBuffer sb = new StringBuffer();
        for (int i=0, len = messages.size(); i < len; i++) {
            sb.append(messages.get(i));
            sb.append("<br/>");
        }
        Log.get().debug(sb.toString());
        label.setHTML(sb.toString());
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
    
    private boolean overlaps(int peerX, int peerY, int peerWidth, int peerHeight) {
        int x = getAbsoluteLeft();
        int y = getAbsoluteTop();
        int width = getOffsetWidth()+x;
        int height = getOffsetHeight()+y;
        /*
        StringBuffer sb = new StringBuffer("this ");
        sb.append(Util.format("x: {0}, y: {1}, w: {2}, h: {3}", x, y, width, height));
        sb.append(Util.format(" / that x: {0}, y: {1}, w: {2}, h: {3}", peerX, peerY, peerWidth, peerHeight));
        Log.get().debug(sb.toString());
        */
        
        // They overlap if either's upper-left hand corner is inside
        // the other one. Are there better ways?
        boolean a = (peerX >= x && peerX <= width) && (peerY >= y && peerY <= height);
        boolean b = (x >= peerX && x <= peerWidth) && (y >= peerY && y <= peerHeight);
        return (a | b);
    }
    
}
