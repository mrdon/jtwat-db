/*
  Graph File Viewer & Editing Utility
     Steven Hansen
     CSE690
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
 */


   package EDU.auburn.VGJ.gui;



   import java.awt.Frame;
   import java.awt.event.*;
   import java.awt.AWTEvent;
   import java.awt.TextArea;
   import java.awt.TextField;
   import java.awt.Panel;
   import java.awt.BorderLayout;
   import java.awt.GridLayout;
   import java.awt.Button;
   import java.awt.MenuBar;
   import java.awt.MenuItem;
   import java.awt.Menu;
   import java.awt.Color;
   import java.awt.Label;
   import java.awt.Component;
//   import java.io.StringBufferInputStream;
   import java.io.StringReader;
   import java.io.IOException;
   import java.lang.NumberFormatException;
   import EDU.auburn.VGJ.graph.Graph;
   import EDU.auburn.VGJ.graph.GMLobject;
   import EDU.auburn.VGJ.graph.GMLlexer;
   import EDU.auburn.VGJ.algorithm.GraphUpdate;
   import EDU.auburn.VGJ.graph.ParseError;
   import EDU.auburn.VGJ.gui.LPanel;


/**
 *	GraphEdit is a text editing window for Graphs
 *	</p>Here is the <a href="../../../../../gui/GraphEdit.java">source</a>.
 *
 *@author	Steven Hansen
**/

   public class GraphEdit extends Frame implements ActionListener {
   
      private Graph graph_;
      private GraphUpdate update_;
      private static TextArea textarea_;
      private static String originalGraphSpec_;   
      private TextField text1, text2;
      private Label label1, label2;
      private Button okButton, cancelButton;
      private static String lastaction = "";
      private boolean firstTime_ = true;
   
      public GraphEdit(Graph graph_in, GraphUpdate update_in) {
      
         setTitle("Text Edit " + update_in.getFrame().getTitle() + " (GML)");
      
         graph_ = graph_in;
      
         GMLobject GMLgraph = new GMLobject("graph", GMLobject.GMLlist);
         graph_.setGMLvalues(GMLgraph);
         GMLgraph.prune();
      
         update_ = update_in;
      
         LPanel topLPanel = new LPanel();
         LPanel bottomLPanel = new LPanel();
         LPanel centerLPanel = new LPanel();
         setLayout(new BorderLayout());
		 
     	// New code for Java 1.1 event handling
		addWindowListener(new GEAdapter());
		// ***************************************************
 
        //Set up the menu bar.
         MenuBar mb = new MenuBar();
         Menu menu1 = new Menu("Menu");
		 
		 MenuItem mi = new MenuItem("Apply Changes");
		 mi.addActionListener(this);
         menu1.add(mi);

         menu1.add(new MenuItem("-"));
		 
		 mi = new MenuItem("Exit");
		 mi.addActionListener(this);
         menu1.add(mi);
		 
         mb.add(menu1);
		 
         Menu menu2 = new Menu("Edit");
		 
		 mi = new MenuItem("GoToTop");
		 mi.addActionListener(this);
         menu2.add(mi);
		 
		 mi = new MenuItem("GoToBottom");
		 mi.addActionListener(this);
         menu2.add(mi);
		 
		 mi = new MenuItem("GoToLine");
		 mi.addActionListener(this);
         menu2.add(mi);
		 
		 mi = new MenuItem("Search");
		 mi.addActionListener(this);
         menu2.add(mi);
		 
		 mi = new MenuItem("Replace");
		 mi.addActionListener(this);
         menu2.add(mi);

         mb.add(menu2);
         setMenuBar(mb);
		 
     	// New code for Java 1.1 event handling
		//m.addActionListener(this);
		//m2.addActionListener(this);
		// ***************************************************
      
      //add editing controls to the top of the window
         okButton = new Button("Apply");
		 okButton.addActionListener(this);
		 
         cancelButton = new Button("Done");
		 cancelButton.addActionListener(this);
		 
         text1 = new TextField(15);
         text1.setBackground(Color.white);
		 //text1.addActionListener(this);
		 
         text2 = new TextField(15);
         text2.setBackground(Color.white);
		 //text2.addActionListener(this);
		 
         label1 = new Label("Search for:");
         label2 = new Label("    Replace all with:");
      
         topLPanel.add(label1);
         topLPanel.add(text1);
         topLPanel.add(label2);
         topLPanel.add(text2);
         topLPanel.add(okButton);
         topLPanel.add(cancelButton);
         add("North", topLPanel);
      
        //Add small things at the bottom of the window.
		 Button bb = new Button("Apply Changes"); 
		 bb.addActionListener(this);
         bottomLPanel.add(bb);

		 bb = new Button("Exit");
		 bb.addActionListener(this);
         bottomLPanel.add(bb);
         add("South", bottomLPanel);
      
        //Add big things to the center area of the window.
         centerLPanel.setLayout(new GridLayout(1,2));
         Panel p = new Panel();
         p.setLayout(new BorderLayout());
         p.add("North", new Label("Edit Graph Below; Press \"Apply Changes\" to update the graph.", Label.CENTER));
         originalGraphSpec_ = GMLgraph.toString(0);
         textarea_ = new TextArea(originalGraphSpec_, 24, 80);
         textarea_.setBackground(Color.white);
         p.add("Center",  textarea_);
         centerLPanel.add(p);
         add("Center", centerLPanel);
      
         hideAll_();
      }
   
      public void actionPerformed(ActionEvent event)  {
   	    // The source of the event
	    Object source = event.getSource();

      if(source instanceof MenuItem)
	  {
         MenuItem menuitem = (MenuItem)source;
         String label = menuitem.getLabel();
         
         if (label.equals("GoToTop")) {
            textarea_.select(0, 0);
            return;
         }
         if (label.equals("GoToBottom")) {
            textarea_.select(textarea_.getText().length(),
                             textarea_.getText().length());
            return;
         }
         if (label.equals("GoToLine")) {
            hideAll_();
            buttonLabels_();
            label1.setVisible(true);
            label1.setText("Go To Line #:");
            text1.setVisible(true);
            okButton.setVisible(true);
            cancelButton.setVisible(true);
            lastaction = "Line";
            validate();
            pack();
            textarea_.requestFocus();
            return;
         }
         if (label.equals("Search")) {
            hideAll_();
            buttonLabels_();
            label1.setVisible(true);
            label1.setText("Search for:");
            text1.setVisible(true);
            okButton.setVisible(true);
            cancelButton.setVisible(true);
            lastaction = "Search";
            validate();
            pack();
            text1.setText("");
            textarea_.requestFocus();
            return;
         }
         if (label.equals("Replace")) {
            hideAll_();
            buttonLabels_();
            label1.setVisible(true);
            label1.setText("Search for:");
            text1.setVisible(true);
            label2.setVisible(true);
            text2.setVisible(true);
            okButton.setVisible(true);
            cancelButton.setVisible(true);
            lastaction = "Replace";
            validate();
            pack();
            text1.setText("");
            text2.setText("");
            textarea_.requestFocus();
            return;
         }
	  }
         if (source instanceof Button) {
            Button button = (Button)source;
            String label = button.getLabel();

   		    if (label.equals("Apply")) {
            if (lastaction.equals("Search")) {
               String text = textarea_.getText();
               String lookfor = text1.getText().trim();
               int start = textarea_.getSelectionEnd();
               int where = text.indexOf(lookfor, start);
               if(where == -1)  // Wrap around.
                  where = text.indexOf(lookfor);
               if(where != -1)
                  textarea_.select(where, where + lookfor.length());
            }
            else if (lastaction.equals("Replace")) {
               String lookfor = text1.getText();
               int lookfor_len = lookfor.length();
               if(lookfor_len > 0)
               {
                  int where;
                  String text = textarea_.getText();
                  String new_text = "";
                  String replace_with = text2.getText();
                  int prev_where = 0;
                  while((where = text.indexOf(lookfor, prev_where)) != -1)
                  {
                     new_text += text.substring(prev_where, where);
                     new_text += replace_with;
                     prev_where = where + lookfor_len;
                  }
                  if(prev_where < text.length())
                     new_text += text.substring(prev_where, text.length());
                  textarea_.setText(new_text);
               }
            }
            else if (lastaction.equals("Line")) {
               int whichline;
               try
               { whichline = Integer.parseInt(text1.getText().trim()); }
                  catch(NumberFormatException e)
                  { whichline = -1; }
            
               String text = textarea_.getText();
               int start, end, count;
            
               start = -1;
               for(count = 0; count < whichline - 1; count++)
               {
                  start = text.indexOf("\n", start + 1);
                  if(start == -1)
                     break;
               }
            
               if(start != -1 || whichline == 1)
               {
                  end = text.indexOf("\n", start + 1);
                  if(end == -1)
                     end = text.length() - 1;
                  textarea_.select(start + 1, end);
               }
               else if(start == -1 && whichline > 0)
               {
                  end = text.length();
                  start = text.lastIndexOf("\n", end - 1);
                  if(start == -1)
                     start = 0;
                  textarea_.select(start + 1, end);
               }
            
            }
         
            textarea_.requestFocus();
            return;
         }
         else if (label.equals("Done")) {
            hideAll_();
            lastaction = "";
         
            validate();
            pack();
         
            textarea_.requestFocus();
            return;
         }
         else if(label.equals("Find"))
         // Find.
         {
            String lookfor = textarea_.getSelectedText();
            if(lookfor.length() > 0)
            {
               String text = textarea_.getText();
               int pos = textarea_.getSelectionStart();
               int where = text.indexOf(lookfor, pos + 1);
               if(where == -1)
               // Wrap around.
                  where = text.indexOf(lookfor);
               if(where == -1)
                  return;
               textarea_.select(where, where + lookfor.length());
            }
            textarea_.requestFocus();
         }
         else if(label.equals("Find Backwards"))
         // Find backwards.
         {
            String lookfor = textarea_.getSelectedText();
            if(lookfor.length() > 0)
            {
               String text = textarea_.getText();
               int pos = textarea_.getSelectionStart();
               int where = text.lastIndexOf(lookfor, pos - 1);
               if(where == -1)
               // Wrap around.
                  where = text.lastIndexOf(lookfor, text.length() - 1);
               if(where == -1)
                  return;
               textarea_.select(where, where + lookfor.length());
            }
         
            textarea_.requestFocus();
         }
	  }
      
		 // Need to treat the Menu and Button "exit" in the same manner
         if (((source instanceof Button) && 
			 ((Button)source).getLabel().equals("Exit"))
		    ||
			((source instanceof MenuItem) &&
			 ((MenuItem)source).getLabel().equals("Exit")) ) {
              dispose();
         }
		 // Need to treat the menu "Apply Changes" in the same manner
         if (((source instanceof Button) && 
             (((Button)source).getLabel().equals("Apply Changes"))) 
		    ||
			((source instanceof MenuItem) &&
			 (((MenuItem)source).getLabel().equals("Apply Changes"))) ){
           // perform a graph update here...need to pass text to graph object
         
            String text = textarea_.getText();
            StringReader stream = new StringReader(text);
            GMLlexer lexer = new GMLlexer(stream);
         
            Graph newgraph = null;
            try
            {
               GMLobject GMLgraph = new GMLobject(lexer, null);
               GMLobject GMLtmp;
            
               // If the GML doesn't contain a graph, assume it is a graph.
               GMLtmp = GMLgraph.getGMLSubObject("graph", GMLobject.GMLlist, 
							   					false);
               if(GMLtmp != null)
                  GMLgraph = GMLtmp;
               newgraph = new Graph(GMLgraph);
            
               graph_.copy(newgraph);
               update_.update(true);
            }
               catch(ParseError error)
               {
                  MessageDialog dg = new MessageDialog(this,
                          "Error", error.getMessage() +
                          " at line " + lexer.getLineNumber() + " at or near \""
                                      + lexer.getStringval() + "\".", true);
                  return;
               }
               catch(IOException error)
               {
                  MessageDialog dg = new MessageDialog(this,
                                         "Error", error.getMessage(), true);
                  return;
               }
            textarea_.requestFocus();
         }
      }
   

	  
	class GEAdapter extends WindowAdapter
	{
		
		public void windowClosing(WindowEvent event)
		{
            dispose();
		}
	}

   protected void processEvent(AWTEvent e)
   {
	  if(firstTime_)
         {
            firstTime_ = false;
            textarea_.requestFocus();
         }
	  super.processEvent(e); 
   }
   
 
      private void hideAll_()
      {
         label1.setVisible(false);
         text1.setVisible(false);
         label2.setVisible(false);
         text2.setVisible(false);
      
         okButton.setLabel("Find");
         cancelButton.setLabel("Find Backwards");
      }
   
      private void buttonLabels_()
      {
         okButton.setLabel("Apply");
         cancelButton.setLabel("Done");
      }
   
   }
