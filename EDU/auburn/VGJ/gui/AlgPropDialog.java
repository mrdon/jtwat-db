/*
 * File: AlgPropDialog.java
 *
 * 2/25/97   Larry Barowski
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
 *
*/



   package EDU.auburn.VGJ.gui;


   import java.awt.Dialog;
   import java.awt.TextField;
   import java.awt.Button;
   import java.awt.Label;
   import java.awt.Frame;
   import java.awt.event.*;

   import java.lang.System;




/**
 * A dialog class that allows the user to specify parameters
 * used by algorithms.
 * </p>Here is the <a href="../../../../../gui/AlgPropDialog.java">source</a>.
 *
 *@author	Larry Barowski
**/


   public class AlgPropDialog extends Dialog
						implements ActionListener
   {
      private GraphCanvas graphCanvas_;
      private Frame frame_;
   
      private TextField vertical_, horizontal_;
   
   
	public AlgPropDialog(Frame frame, GraphCanvas graph_canvas)
	{
		super(frame, "Spacing (for some algorithms)", true);

		graphCanvas_ = graph_canvas;
		frame_ = frame;
		LPanel p = new LPanel();
		// New code for Java 1.1 event handling
		addWindowListener(new APDAdapter());
		// ***************************************************

		p.addLabel("Vertical Spacing (pixels)", 1, 1, 0.0, 1.0, 0, 2);
		vertical_ = p.addTextField(8, 0, -1, 1.0, 1.0, 1, 1);
		p.addLabel("Horizontal Spacing (pixels)", 1, 1, 0.0, 1.0, 0, 2);
		horizontal_ = p.addTextField(8, 0, -1, 1.0, 1.0, 1, 1);
		p.addButtonPanel("Apply Cancel", 0, this);

		p.finish();
		add("Center", p);
		showMe();
	}

   
   
   
      public void showMe()
      {
         pack();
      
         vertical_.setText(String.valueOf(graphCanvas_.vSpacing));
         horizontal_.setText(String.valueOf(graphCanvas_.hSpacing));
      
         setVisible(true);
      }
   
   
   
	public void actionPerformed(ActionEvent event)
	{
         if(event.getSource() instanceof Button)
         {
            if(( (Button)event.getSource()).getLabel().equals("Apply"))
            {
               boolean ok = true;
               try
               {
                  graphCanvas_.hSpacing = Double.valueOf
                     (horizontal_.getText()).doubleValue();
               }
                  catch (NumberFormatException e)
                  {
                     new MessageDialog(frame_, "Error",
                        "Bad format for horizontal spacing.", true);
                     ok = false;
                  }
               try
               {
                  graphCanvas_.vSpacing = Double.valueOf
                     (vertical_.getText()).doubleValue();
               }
                  catch (NumberFormatException e)
                  {
                     new MessageDialog(frame_, "Error",
                        "Bad format for vertical spacing.", true);
                     ok = false;
                  }
            
               if(ok)
                  setVisible(false);
            }
            else if(( (Button)event.getSource()).getLabel().equals("Cancel"))
            {
               setVisible(false);
            }
         }
	}
   
	class APDAdapter extends WindowAdapter
	{
		
		public void windowClosing(WindowEvent event)
		{
			// Avoid having everything destroyed.
			setVisible(false);
		}
	}
 

   }
