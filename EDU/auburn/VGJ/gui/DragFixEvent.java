/*
 * File: DragFixEvent.java
 *
 * 21/6/99 David Goncalves
 *
*/


   package EDU.auburn.VGJ.gui;

   import java.awt.AWTEvent;

/**
 * The DragFix semantic event.
 * </p>Here is the <a href="../../../../../gui/DragFixEvent.java">source</a>.
 * @see DragFixListener
 *
 * @version 1.0 21/06/99
 * @author David Goncalves
 */
public class DragFixEvent extends AWTEvent
{
	public Object arg;
	
	public DragFixEvent(Object source, int id, Object arg)
	{
		super(source, id);
		this.arg = arg;
	}
	
    /**
     * Returns the Object arg associated with this event.
     */
    public Object getArg() {
        return arg;
    }

    public String paramString() {
        String typeStr;
        switch(id) {
          case DragFix.QUEUED:
              typeStr = "DRAGFIX_QUEUED";
              break;
          default:
              typeStr = "unknown type";
        }
        return typeStr;
    }

}
