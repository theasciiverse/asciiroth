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

public class CellMessagePanel extends CellPanel {
    
    public CellMessagePanel(boolean isLeft) {
        super("n-message", false, false);
        this.isLeft = isLeft;
    }
    public void setMessages(List messages) {
        label.setHTML(toMarkup(messages));
    }
    private String toMarkup(List messages) {
        StringBuffer sb = new StringBuffer();
        for (int i=0, len = messages.size(); i < len; i++) {
            sb.append(messages.get(i));
            sb.append("<br/>");
        }
        return sb.toString();
    }
}
