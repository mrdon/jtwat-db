/*
 * File: GroupWarningDialog.java
 *
 * 6/7/97   Larry Barowski
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
 *
*/



   package EDU.auburn.VGJ.gui;


   import java.awt.Dialog;
   import java.awt.Button;
   import java.awt.Label;
   import java.awt.Frame;
   import java.awt.event.*;

   import java.lang.System;




/**
 * An O.K. / Cancel dialog for group deletion.
 * </p>Here is the <a href="../../../../../gui/GroupWarningDialog.java">source</a>.
 *
 *@author	Larry Barowski
**/


   public class GroupWarningDialog extends Dialog
				implements ActionListener
   {
      private GraphCanvas graphCanvas_;
      private Frame frame_;
   
   
   
      public GroupWarningDialog(Frame frame, GraphCanvas graph_canvas)
      {
         super(frame, "Delete?", true);
      
         graphCanvas_ = graph_canvas;
         frame_ = frame;
         LPanel p = new LPanel();
      
         p.constraints.insets.bottom = 0;
         p.addLabel("Selected items include one or more group nodes.",
                    0, 0, 1.0, 1.0, 0, 0);
         p.constraints.insets.top = 0;
         p.constraints.insets.bottom = 0;
         p.addLabel("All children of group nodes will be recursively deleted.",
                    0, 0, 1.0, 1.0, 0, 0);
         p.constraints.insets.top = 0;
         p.addLabel("Delete anyway?", 0, 0, 1.0, 1.0, 0, 0);
         p.addButtonPanel("Delete Cancel", 0, this);
      
         p.finish();
         add("Center", p);
         showMe();
      }
   
   
   
   
      public void showMe()
      {
         pack();
         show();
      }
   
   
   
      public void actionPerformed(ActionEvent event)
      {
         // The event source object
         Object source = event.getSource();
		 
         if(source instanceof Button)
         {
			String label = ((Button) source).getLabel();

            if(label.equals("Cancel")) {
               setVisible(false); }
            else if(label.equals("Delete")) {
               graphCanvas_.deleteSelected(false);
               setVisible(false); }
         }
      }
   
   
   
   }
