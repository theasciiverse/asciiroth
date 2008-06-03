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

import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.event.GameListener;

import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.ui.FocusPanel;
import com.google.gwt.user.client.ui.RootPanel;

/**
 * The key manager is a widget that listens to keyboard events at the document
 * level for the entire application. The goal is to make the application 
 * "modeless".
 */
public class InputManager extends FocusPanel implements GameListener {

	// Movement keys
    public static final int KEY_UP =           38;
	public static final int KEY_DOWN =         40;
	public static final int KEY_LEFT =         37;
	public static final int KEY_RIGHT = 	    39;

	public static final int KEY_RETURN = 	    13;
	public static final int KEY_ESC = 		    27;
	public static final int KEY_COMMA = 	    188;
    public static final int KEY_COMMA_OPERA =   44;
	public static final int KEY_PERIOD = 	    190;
    public static final int KEY_PERIOD_OPERA =  46;

    public static final int KEY_A =            65;
    public static final int KEY_B =            66;
    public static final int KEY_C =            67;
    public static final int KEY_D =            68;
    public static final int KEY_E =            69;
    // private static final int KEY_F =            70;
    // private static final int KEY_G =            71;
    public static final int KEY_H =            72;
    public static final int KEY_I =            73;
    public static final int KEY_J =            74;
    public static final int KEY_K =            75;
    public static final int KEY_L =            76;
    public static final int KEY_M =            77;
    public static final int KEY_N =            78;
    public static final int KEY_O =            79;
    // private static final int KEY_P =            80;
    // private static final int KEY_Q =            81;
    public static final int KEY_R =            82;
    public static final int KEY_S =            83;
    public static final int KEY_T =            84;
    public static final int KEY_U =            85;
    private static final int KEY_V =            86;
    private static final int KEY_W =            87;
    // private static final int KEY_X =            88;
    public static final int KEY_Y =            89;
    // private static final int KEY_Z =            90;

    public static final int KEY_0 =            48;
    public static final int KEY_1 =            49;
    public static final int KEY_2 =            50;
    public static final int KEY_3 =            51;
    public static final int KEY_4 =            52;
    public static final int KEY_5 =            53;
    public static final int KEY_6 =            54;
    public static final int KEY_7 =            55;
    public static final int KEY_8 =            56;
    public static final int KEY_9 =            57;
    
    public static final int KEY_NUM_0 =         96;
    public static final int KEY_NUM_1 =         97;
    public static final int KEY_NUM_2 =         98;
    public static final int KEY_NUM_3 =         99;
    public static final int KEY_NUM_4 =         100;
    public static final int KEY_NUM_5 =         101;
    public static final int KEY_NUM_6 =         102;
    public static final int KEY_NUM_7 =         103;
    public static final int KEY_NUM_8 =         104;
    public static final int KEY_NUM_9 =         105;
    
    //public static final int KEY_NUM_SLASH =     111;
    //public static final int KEY_NUM_ASTERIX =   106;
    //public static final int KEY_NUM_MINUS =     109;
    //public static final int KEY_NUM_PLUS =      107;
    //public static final int KEY_NUM_ENTER =     13;
    //public static final int KEY_NUM_PERIOD =    110;
    
    //public static final int KEY_PAGEUP =        33;
    // public static final int KEY_PAGEDOWN =      34;
    
	public InputManager() {
        super();
        final InputManager that = this;
        timer = new Timer() {
            @Override
            public void run() {
                that.setFocus(true);
            }
        };
        sinkEvents( com.google.gwt.user.client.Event.ONBLUR & 
                    com.google.gwt.user.client.Event.ONKEYDOWN); 
        RootPanel.get().add(this);
	}
	
    private Timer timer;
    private int charCode;
    private boolean isSpecialCommand;
    private boolean isThrowCommand;
    
    public void onGamePaused() {
        timer.cancel();
    }
    public void onGameResumed() {
        timer.scheduleRepeating(1000);
    }
    @Override
	public void onBrowserEvent(com.google.gwt.user.client.Event event) {
        DOM.eventPreventDefault(event);
        if (com.google.gwt.user.client.Event.ONKEYDOWN == DOM.eventGetType(event)) {
            this.charCode = DOM.eventGetKeyCode(event);
            // On the normal keyboard, shift works better because control with AIR/Safair
            // leads to odd side effects that preventing the default doesn't prevent. However
            // when you use the number pad, the numbers change when you press shift, you 
            // don't get the same charCode with the shift key, so there you have two sets of
            // numbers. Alt also works, testing that now for cross-browser compat.
            this.isSpecialCommand = DOM.eventGetShiftKey(event);
        }
	}
    
    public void processNextAction() {
        // Need to prevent timers from trying to execute the same action twice, 
        // and need to clear the action so it isn't executed over and over.
        if (charCode == -1) {
            return;
        }
        
        int tempCharCode = this.charCode;
        charCode = -1;
        
        Events.get().fireClearCurrentCell();
        if (isThrowCommand) {
            handleThrow(tempCharCode);
        } else if (isSpecialCommand) {
            handleSpecialCommand(tempCharCode);
        } else {
            handleCommand(tempCharCode);
        }
        if (tempCharCode != KEY_T) {
            isThrowCommand = false;
        }
        Events.get().fireEndMessageHandling();
        /*
        if (tempCharCode != KEY_ESC) {
            // Sigh... all this work and it turns out that where you display messages
            // depends on knowledge of the direction of an event...
            Events.get().fireDisplayMessages();
        }
        */
    }
    
    private void handleThrow(int charCode) {
        switch(charCode) {
        case KEY_K:
        // case KEY_I:
        case KEY_UP:
        case KEY_NUM_8:
            Game.get().throwItem(Direction.NORTH);
            break;
        // case KEY_K:
        case KEY_J:
        case KEY_DOWN:
        case KEY_NUM_2:
            Game.get().throwItem(Direction.SOUTH);
            break;
        // case KEY_L:
        case KEY_L:
        case KEY_RIGHT:
        case KEY_NUM_6:
            Game.get().throwItem(Direction.EAST);
            break;
        // case KEY_J:
        case KEY_H:
        case KEY_LEFT:
        case KEY_NUM_4:
            Game.get().throwItem(Direction.WEST);
            break;
        // case KEY_O:
        case KEY_U:
        case KEY_NUM_9:
            Game.get().throwItem(Direction.NORTHEAST);
            break;
        // case KEY_N:
        case KEY_B:
        case KEY_NUM_1:
            Game.get().throwItem(Direction.SOUTHWEST);
            break;
        // case KEY_U:
        case KEY_Y:
        case KEY_NUM_7:
            Game.get().throwItem(Direction.NORTHWEST);
            break;
        // case KEY_M:
        case KEY_N:
        case KEY_NUM_3:
            Game.get().throwItem(Direction.SOUTHEAST);
            break;
        }
    }
    
    private void handleSpecialCommand(int charCode) {
        switch(charCode) {
        case KEY_COMMA: // less than
        case KEY_COMMA_OPERA:
            Game.get().move(Direction.UP);
            break;
        case KEY_PERIOD: // greater than
        case KEY_PERIOD_OPERA: // greater than
            Game.get().move(Direction.DOWN);
            break;
        case KEY_K:
        // case KEY_I:
        case KEY_UP:
        case KEY_NUM_8:
            Game.get().fireItem(Direction.NORTH);
            break;
        case KEY_J:
        // case KEY_K:
        case KEY_DOWN:
        case KEY_NUM_2:
            Game.get().fireItem(Direction.SOUTH);
            break;
        case KEY_L:
        // case KEY_L:
        case KEY_RIGHT:
        case KEY_NUM_6:
            Game.get().fireItem(Direction.EAST);
            break;
        case KEY_H:
        // case KEY_J:
        case KEY_LEFT:
        case KEY_NUM_4:
            Game.get().fireItem(Direction.WEST);
            break;
        // case KEY_O:
        case KEY_U:
        case KEY_NUM_9:
            Game.get().fireItem(Direction.NORTHEAST);
            break;
        // case KEY_N:
        case KEY_B:
        case KEY_NUM_1:
            Game.get().fireItem(Direction.SOUTHWEST);
            break;
        // case KEY_U:
        case KEY_Y:
        case KEY_NUM_7:
            Game.get().fireItem(Direction.NORTHWEST);
            break;
        // case KEY_M:
        case KEY_N:
        case KEY_NUM_3:
            Game.get().fireItem(Direction.SOUTHEAST);
            break;
        }
    }
	private void handleCommand(int charCode) {
        switch(charCode) {
        case KEY_ESC:
            Game.get().mainMenu();
            break;
        case KEY_A:
        // case KEY_PAGEUP:
            Game.get().selectUp();
            break;
        case KEY_S:
        // case KEY_PAGEDOWN:
            Game.get().selectDown();
            break;
        case KEY_D:
            Game.get().dropSelectedItem();
            break;
        case KEY_C:
            Game.get().moveSelectedUp();
            break;
        case KEY_V:
            Game.get().moveSelectedDown();
            break;
        case KEY_W:
            Game.get().selectFirstWeapon();
            break;
        case KEY_NUM_5:
        case KEY_PERIOD:
        case KEY_PERIOD_OPERA:
            Game.get().pickupItem(0);
            break;
        case KEY_E:
            Game.get().selectEmptyHanded();
            break;
        case KEY_R:
            Game.get().rotateItems();
            break;
        case KEY_T:
            isThrowCommand = true;
            Game.get().setToThrowItem();
            break;
        case KEY_RETURN:
            Game.get().useSelectedItem();
            break;
        case KEY_1:
        case KEY_2:
        case KEY_3:
        case KEY_4:
        case KEY_5:
        case KEY_6:
        case KEY_7:
        case KEY_8:
        case KEY_9:
            int index = charCode-49; // 1 == 49 == index 0
            Game.get().pickupItem(index);
            break;
        case KEY_0:
            Game.get().pickupItem(9);
            break;
		// case KEY_I:
        case KEY_K:
		case KEY_UP:
        case KEY_NUM_8:
            Game.get().move(Direction.NORTH);
            break;
		// case KEY_K:
        case KEY_J:
		case KEY_DOWN:
        case KEY_NUM_2:
            Game.get().move(Direction.SOUTH);
            break;
		case KEY_L:
		case KEY_RIGHT:
		case KEY_NUM_6:
            Game.get().move(Direction.EAST);
            break;
		// case KEY_J:
        case KEY_H:
		case KEY_LEFT:
        case KEY_NUM_4:
            Game.get().move(Direction.WEST);
            break;
		// case KEY_O:
        case KEY_U:
        case KEY_NUM_9:
            Game.get().move(Direction.NORTHEAST);
            break;
		// case KEY_N:
        case KEY_B:
        case KEY_NUM_1:
            Game.get().move(Direction.SOUTHWEST);
            break;
		// case KEY_U:
        case KEY_Y:
        case KEY_NUM_7:
            Game.get().move(Direction.NORTHWEST);
            break;
		// case KEY_M:
        case KEY_N:
        case KEY_NUM_3:
            Game.get().move(Direction.SOUTHEAST);
            break;
		}
	}
}
