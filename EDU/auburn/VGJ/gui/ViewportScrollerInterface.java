/*
 * File: ViewportScrollerInterface.java
 *
 * 6-6-99   David Goncalves
 *
*/



package EDU.auburn.VGJ.gui;



/**
 *	This interface is used to transmit a change in ViewportScroller to
 *    the class that implements ViewportScrollerInterface.
 * 	</p>Here is the
 *      <a href="../../../../../gui/ViewportScrollerInterface.java">source</a>.
 *
 *@author	David Goncalves
**/
public interface ViewportScrollerInterface
{



/**
 * The eventID gives the event ocurred in ViewportScroller
 *@see ViewportScroller 
**/
abstract public void viewportScrollerChange(int eventID);

}
