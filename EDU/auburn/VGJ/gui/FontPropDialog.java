/*
 * File: FontPropDialog.java
 *
 * 4/10/97   Larry Barowski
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
   import java.awt.Font;

   import java.lang.System;




/**
 * A dialog class that allows the user to specify font
 * properites.
 * </p>Here is the <a href="../../../../../gui/FontPropDialog.java">source</a>.
 *
 *@author	Larry Barowski
**/


   public class FontPropDialog extends Dialog
						implements ActionListener
   {
      private GraphCanvas graphCanvas_;
      private Frame frame_;
   
      private TextField name_, size_;
   
   
      public FontPropDialog(Frame frame, GraphCanvas graph_canvas)
      {
         super(frame, "Font", true);
      
         graphCanvas_ = graph_canvas;
         frame_ = frame;
         LPanel p = new LPanel();
         // New code for Java 1.1 event handling
		 addWindowListener(new FPDAdapter());
         // ***************************************************
      
         p.addLabel("Font Name", 1, 1, 0.0, 1.0, 0, 2);      
         name_ = p.addTextField(15, 0, -1, 1.0, 1.0, 1, 1);
         p.addLabel("Font Size", 1, 1, 0.0, 1.0, 0, 2);      
         size_ = p.addTextField(15, 0, -1, 1.0, 1.0, 1, 1);
         p.addButtonPanel("Apply Cancel", 0, this);      
      
         p.finish();
         add("Center", p);
         showMe();
      }
   
   
   
   
      public void showMe()
      {
         pack();
      
         Font font = graphCanvas_.getFont();
         name_.setText(font.getName());
         size_.setText(String.valueOf(font.getSize()));
      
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
                  Font font;
                  font = new Font(name_.getText(), Font.PLAIN,
                                  Integer.valueOf(size_.getText()).intValue());
                  graphCanvas_.setFont(font);
               }
                  catch (NumberFormatException e)
                  {
                     new MessageDialog(frame_, "Error",
                                       "Bad format for font size.", true);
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
	
  	class FPDAdapter extends WindowAdapter
	{
		
		public void windowClosing(WindowEvent event)
		{
			// Avoid having everything destroyed.
			setVisible(false);
		}
	}

   
}
