/*
	File: AngleControlPanel.java
	9/3/96  Larry Barowski
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
*/


   package EDU.auburn.VGJ.gui;


   import java.awt.Panel;
   import java.awt.Button;
   import java.awt.event.*;
   import java.awt.Label;

   import EDU.auburn.VGJ.util.DPoint;

/**
 *   An AngleControl, along with a label and buttons for XY plane,
 *   YZ plane, XZ plane.
 *   </p>Here is the <a href="../../../../../gui/AngleControlPanel.java">source</a>.
 *
 *@author	Larry Barowski
**/

   class AngleControlPanel extends LPanel
		  implements ActionListener, AngleControlInterface
      {
      public static int	ANGLE = 38793;
      public static int	DONE = 38794;
   
      private AngleControl angle_;
	  private AngleControlInterface aci_;
   
      public AngleControlPanel(int width, int height, 
					  AngleControlInterface aci, KeyListener kl)
      {
	     super();

		 aci_ = aci;
	     constraints.insets.top = constraints.insets.bottom = 0;
	     addLabel("Viewing Angles", 0, 0, 1.0, 0.0, 0, 0);
	     constraints.insets.top = constraints.insets.bottom = 0;
         angle_ = new AngleControl(width, height, this);
	     addComponent(angle_, 0, 0, 1.0, 1.0, 3, 0);
	     constraints.insets.top = constraints.insets.bottom = 0;
	     addLabel("Plane:", 1, -1, 0.0, 0.0, 0, 0);

         Button bt;
         bt = addButton("XY", 1, 0, 1.0, 0.0, 0, 0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);
         bt = addButton("XZ", 1, 0, 1.0, 0.0, 0, 0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);
         bt = addButton("YZ", 0, 0, 1.0, 0.0, 0, 0);
		 bt.addActionListener(this);
		 bt.addKeyListener(kl);

	     finish();
      }
   

	  // Redirect the AngleControl angle change notification
      public void angleControlChange(int eventID, DPoint angles)
	  {
         if(eventID == AngleControl.ANGLE) {
             aci_.angleControlChange(ANGLE, new DPoint(angles.x, angles.y));
         }
	     else if(eventID == AngleControl.DONE) {
             aci_.angleControlChange(DONE, new DPoint(angles.x, angles.y));
	     }
	  }


      public void actionPerformed(ActionEvent event)
      {
         Object source = event.getSource();
		 
         if(source instanceof Button)
         {
			Button button = (Button)source;

            if(button.getLabel().equals("XY"))
            {
               angle_.setAngles(0.0, Math.PI / 2.0);
			   aci_.angleControlChange(DONE, new DPoint(0.0, Math.PI / 2.0));
            }
            else if(button.getLabel().equals("XZ"))
            {
               angle_.setAngles(0.0, 0.0);
			   aci_.angleControlChange(DONE, new DPoint(0.0, 0.0));
            }
            else if(button.getLabel().equals("YZ"))
            {
               angle_.setAngles(Math.PI / 2.0, 0.0);
			   aci_.angleControlChange(DONE, new DPoint(Math.PI / 2.0, 0.0));
            }
         }
      }
  }


