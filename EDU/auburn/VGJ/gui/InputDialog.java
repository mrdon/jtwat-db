/*
 * File: InputDialog.java
 *
 * 5/29/96   Larry Barowski
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
 *
*/


package EDU.auburn.VGJ.gui;



import java.awt.Dialog;
import java.awt.Button;
import java.awt.Frame;
import java.awt.event.*;
import java.awt.TextField;
import java.awt.Component;
import java.awt.AWTEvent;

import EDU.auburn.VGJ.gui.InputDialogInterface;


/**
 *  A dialog class for user input of a single string.
 *  </p>Here is the <a href="../../../../../gui/InputDialog.java">source</a>.
 *
 *@author	Larry Barowski
**/

public class InputDialog extends Dialog 
						implements ActionListener
{
private InputDialogInterface idi;

private TextField	text;



/**
 *@param idInterface will be called if the user chooses "OK".
**/
public InputDialog(Frame frame, String title, InputDialogInterface idInterface)
	{
	super(frame, "Input", true);

	idi = idInterface;

	LPanel p = new LPanel();

	p.addLabel(title, 0, 0, 1.0, 1.0, 1, 0);
	text = p.addTextField(50, 0, 0, 1.0, 1.0, 1, 0);
	p.addButtonPanel("OK Cancel", 0, this);
	p.finish();
	add("Center", p);
	pack();
	show();
	}


public void actionPerformed(ActionEvent event)
	{
	if(event.getSource() instanceof Button)
		{
		if(( (Button)event.getSource()).getLabel().equals("OK"))
			{
				 if(idi.InputDialogOK(text.getText()) == false) {
          			setVisible(false);
		        	dispose();
				 }
			}
		else if(((Button) event.getSource()).getLabel().equals("Cancel"))
			{
			setVisible(false);
			dispose();
			}
		}
	}	
}
