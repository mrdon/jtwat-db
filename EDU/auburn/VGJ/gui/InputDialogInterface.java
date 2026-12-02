/*
 * File: InputDialogInterface.java
 *
 * 3-24-99   John Fisher
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
 *
*/



package EDU.auburn.VGJ.gui;





/**
 *	This interface is used to communicate with the InputDialog to
 *      both obtain and verify the value entered by the user.
 * 	</p>Here is the
 *      <a href="../../../../../gui/InputDialogInterface.java">source</a>.
 *
 *@author	John Fisher
**/
public interface InputDialogInterface
{



/**
 *  Verify and act on the input string.  The return value should be
 *  false if there was no problem with the string, and true to keep
 *  the input dialog box on the screen and wait for a new value.
 *@see InputDialog
**/
abstract public boolean InputDialogOK(String inputText);

}
