/*
 * File: MessageDialog.java
 *
 * 5/10/96   Larry Barowski
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
 *
*/


package EDU.auburn.VGJ.gui;



import java.awt.Dialog;
import java.awt.Button;
import java.awt.Frame;
import java.awt.event.*;





/**
 * A dialog class for displaying a message.
 * </p>Here is the <a href="../../../../../gui/MessageDialog.java">source</a>.
 *
 *@author	Larry Barowski
**/



public class MessageDialog extends Dialog
						implements ActionListener
{
public MessageDialog(Frame frame, String title, String message,
		boolean modal)
	{
	super(frame, title, modal);

	LPanel p = new LPanel();
    p.addLabel(message, 0, 0, 1.0, 1.0, 0, 0);
	p.addButtonPanel("OK", 0, this);

	p.finish();
	add("Center", p);
	pack();
	setVisible(true);
	}


public void actionPerformed(ActionEvent event)
	{
	if((event.getSource() instanceof Button) &&
     	( (Button)event.getSource()).getLabel().equals("OK"))
		{
		setVisible(false);
		dispose();
		}
	}
}

