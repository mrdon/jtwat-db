/*
 * File: ScrolledPanelInterface.java
 *
 * 6-6-99   David Goncalves
 *
*/



package EDU.auburn.VGJ.gui;



/**
 *	This interface is used to transmit a change in ScrolledPanel to
 *    the class that implements ScrolledPanelInterface.
 * 	</p>Here is the
 *      <a href="../../../../../gui/ScrolledPanelInterface.java">source</a>.
 *
 *@author	David Goncalves
**/
public interface ScrolledPanelInterface
{



/**
 * The eventID gives the event ocurred in ScrolledPanel
 *@see ScrolledPanel 
**/
abstract public void scrolledPanelChange(int eventID);

}
