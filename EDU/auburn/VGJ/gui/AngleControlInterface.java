/*
 * File: AngleControlInterface.java
 *
 * 6-6-99   David Goncalves
 *
*/



package EDU.auburn.VGJ.gui;

import EDU.auburn.VGJ.util.DPoint;



/**
 *	This interface is used to transmit a change in AngleControl to
 *    the class that implements AngleControlInterface.
 * 	</p>Here is the
 *      <a href="../../../../../gui/AngleControlInterface.java">source</a>.
 *
 *@author	David Goncalves
**/
public interface AngleControlInterface
{



/**
 * The eventID gives the event ocurred in AngleControl and angles the new
 * angles chosed.
 *@see AngleControl 
**/
abstract public void angleControlChange(int eventID, DPoint angles);

}
