/*
 * File: GraphCanvasInterface.java
 *
 * 6-6-99   David Goncalves
 *
*/



package EDU.auburn.VGJ.gui;



/**
 *	This interface is used to transmit a change in GraphCanvas to
 *    the class that implements GraphCanvasInterface.
 * 	</p>Here is the
 *      <a href="../../../../../gui/GraphCanvasInterface.java">source</a>.
 *
 *@author	David Goncalves
**/
public interface GraphCanvasInterface
{



/**
 * The eventID gives the event ocurred in GraphCanvas, arg is the argument
 * of the event if any
 *@see GraphCanvas 
**/
abstract public void graphCanvasChange(int eventID, Object arg);

}
