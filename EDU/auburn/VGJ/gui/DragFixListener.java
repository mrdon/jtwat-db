 /*
 * File: DragFixListener.java
 *
 * 21/6/99 David Goncalves
 *
*/

package EDU.auburn.VGJ.gui;

import java.awt.Event; 
import java.util.EventListener;
   
/**
 * The listener interface for receiving DragFix events. 
 *
 * @version 1.0 21/06/99
 * @author David Goncalves 
 * </p>Here is the <a href="../../../../../gui/DragFixListener.java">source</a>.
 */
public interface DragFixListener extends EventListener {

    /**
     * Invoked when an DragFix event occurs.
     */
	public void DragFixReceive(Event e);
}
