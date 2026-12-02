/*
 * File: GroupControl.java
 *
 * 6/7/97   Larry Barowski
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
 * A dialog class that allows the user to enter group commands.
 * </p>Here is the <a href="../../../../../gui/GroupControl.java">source</a>.
 *
 *@author	Larry Barowski
**/


   public class GroupControl extends Dialog
				implements ActionListener
   {
      private GraphCanvas graphCanvas_;
      private Frame frame_;
   
   
   
      public GroupControl(Frame frame, GraphCanvas graph_canvas, KeyListener kl)
      {
         super(frame, "Group Control", false);
      
         graphCanvas_ = graph_canvas;
         frame_ = frame;
         LPanel p = new LPanel();
         // New code for Java 1.1 event handling
		 addWindowListener(new GCAdapter());
         // ***************************************************
      
		 Button bt;
         bt = p.addButton("Create Group (selected nodes)  [c]", 0, 0, 1.0, 
						   1.0, 1,0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);
         p.constraints.insets.top = 0;
		 
         bt = p.addButton("Destroy Groups (selected groups)  [d]", 0, 0, 1.0, 
						   1.0, 1, 0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);
         p.constraints.insets.top = 0;
		 
         bt = p.addButton("Group (selected nodes)  [g]", 0, 0, 1.0, 1.0, 1, 0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);
         p.constraints.insets.top = 0;
		 
         bt = p.addButton("Ungroup (selected groups)  [u]", 0, 0, 1.0, 1.0, 1,
						   0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);
		 
         p.addButtonPanel("Close", 0, this);
		 p.addKeyListener(kl);
      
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
   	     // The source of the event
	     Object source = event.getSource();
		
         if(source instanceof Button)
         {
            Button button = (Button)source;
            String label = button.getLabel();
		
            if(label.equals("Close")) {
               setVisible(false); }
            else if(label.equals("Create Group (selected nodes)  [c]")) {
               graphCanvas_.groupControl('c'); }
            else if(label.equals("Destroy Groups (selected groups)  [d]")) {
               graphCanvas_.groupControl('d'); }
            else if(label.equals("Group (selected nodes)  [g]")) {
               graphCanvas_.groupControl('g'); }
            else if(label.equals("Ungroup (selected groups)  [u]")) {
               graphCanvas_.groupControl('u'); }
         }
      
      }
   
   	class GCAdapter extends WindowAdapter
	{
		
		public void windowClosing(WindowEvent event)
		{
	        // Avoid having everything destroyed.
            setVisible(false);
		}
	}
  }
