/*
 *	File: GraphWindow.java
 *
 *	5/29/96   Larry Barowski
 * 21/07/99  Changes to Java 1.2 David Goncalves and Paulo Matos
*/



   package EDU.auburn.VGJ.gui;


   import java.awt.Frame;
   import java.awt.Label;
   import java.awt.Button;
   import java.awt.MenuBar;
   import java.awt.Menu;
   import java.awt.MenuItem;
   import java.awt.event.*;
   import java.awt.AWTEvent;
   import java.awt.Color;
   import java.awt.Panel;
   import java.awt.Scrollbar;
   import java.awt.GridBagLayout;
   import java.awt.Insets;
   import java.awt.BorderLayout;
   import java.awt.GridBagConstraints;
   import java.net.URL;
   import java.awt.Image;
   import java.awt.image.ImageProducer;
   import java.awt.Dimension;
   import java.awt.CheckboxMenuItem;
   import java.awt.FileDialog;
   import java.awt.Checkbox;
   import java.awt.CheckboxGroup;
   import java.awt.FlowLayout;


   import java.util.Hashtable;

  //    import java.io.StringBufferInputStream;
   import java.io.FileInputStream;
   import java.io.File;
   import java.io.FileNotFoundException;
   import java.io.IOException;
   import java.io.FileOutputStream;
   //import java.io.PrintStream;
   import java.io.PrintWriter;
   //import java.io.InputStream;
   import java.io.InputStreamReader;
   import java.io.StringReader;


   import EDU.auburn.VGJ.util.DDimension;
   import EDU.auburn.VGJ.util.DPoint;
   import EDU.auburn.VGJ.util.DPoint3;
   import EDU.auburn.VGJ.algorithm.GraphAlgorithm;
   import EDU.auburn.VGJ.graph.Node;
   import EDU.auburn.VGJ.graph.Graph;
   import EDU.auburn.VGJ.graph.GMLlexer;
   import EDU.auburn.VGJ.graph.GMLobject;
   import EDU.auburn.VGJ.graph.ParseError;

   import EDU.auburn.VGJ.graph.TWGraph; 
   import EDU.auburn.VGJ.algorithm.tree.TreeAlgorithm; 
   import TWHelp.TWSession; 
   import TWHelp.SectorPanel;

   import java.lang.System;


/**
 *	GraphWindow is a graph editing tool window.
 *	</p>Here is the <a href="../../../../../gui/GraphWindow.java">source</a>.
 *
 *@author	Larry Barowski
**/
   public class GraphWindow extends Frame
				implements ActionListener, ItemListener, KeyListener,
				           AngleControlInterface, GraphCanvasInterface,
						   ScrolledPanelInterface, ViewportScrollerInterface 
   {
   
   /**
   *	spacing of controls
   **/
      protected static int	spacing_ = 6;  // spacing between controls
   
      private Graph graph_;
      public Graph getGraph() { return graph_;} 
  
      
      private GraphCanvas	graphCanvas_;
   
      private Panel controls_;
      private CheckboxMenuItem showControls_;

      private ViewportScroller portScroller_;
   
      private ScrolledPanel viewingPanel_;
   
      private Label scaleLabel_;
   
      private double scale_ = 1.0;
   
      private Menu algorithmMenu_;
   
      private Hashtable algHashTable_;
      private Hashtable algNameHashTable_;
      private Hashtable menuHashTable_;
   
      private CheckboxMenuItem cbmiDirected_;
   
      private String filename_ = null;
      private GMLobject GMLfile_ = null;
   
      private PSdialog psDialog_ = null;
      private AlgPropDialog algPropDialog_ = null;
      public SectorPanel secPanel_ = null;
      private FontPropDialog fontPropDialog_ = null;
      private GroupControl groupControl_ = null;
   
      private static URL context_ = null;
   
   
   
      public GraphWindow(boolean directed)
      {
         construct(new Graph(directed));
      }
   
   
      public GraphWindow(Graph graph_in)
      {
         construct(graph_in);
      }
   
      private void construct(Graph graph_in)
      {
         algHashTable_ = new Hashtable();
         algNameHashTable_ = new Hashtable();
         menuHashTable_ = new Hashtable();
      	// create menus
      
         boolean directed = graph_in.isDirected();
      
         MenuBar menubar = new MenuBar();
         Menu menu = new Menu("File");
		 
       	// New code for Java 1.1 event handling
		addWindowListener(new GWAdapter());
		// ***************************************************
		
		 MenuItem mi = new MenuItem("Open (GML)");
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Save (GML)"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Save As (GML)"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         menu.add(new MenuItem("-"));
		 
         mi = new MenuItem("Open Example Graph"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         menu.add(new MenuItem("-"));
		 
         mi = new MenuItem("PostScript Output"); 
		 mi.addActionListener(this);
         menu.add(mi);
      
         menu.add(new MenuItem("-"));
		 
         mi = new MenuItem("Exit This Window"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         menubar.add(menu);
      
         algorithmMenu_ = new Menu("Algorithms");
         menubar.add(algorithmMenu_);
      
         menu = new Menu("Edit");
         mi = new MenuItem("Edit Text Representation (GML)"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Delete Selected Items"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Select All"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Remove All Edge Bends"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Remove All Groups"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Group Control"); 
		 mi.addActionListener(this);
         menu.add(mi);

         menubar.add(menu);
      
         menu = new Menu("Properties");
      
         showControls_ = new CheckboxMenuItem("Show Controls  [s]");
         showControls_.setState(true);
         showControls_.addItemListener(this);
         menu.add(showControls_);

         CheckboxMenuItem cbmi = new CheckboxMenuItem("Directed");
         cbmiDirected_ = cbmi;
         if(directed)
            cbmi.setState(true);
         cbmi.addItemListener(this);
         menu.add(cbmi);
      
         mi = new MenuItem("Set New Node Properties"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Set Node Spacing"); 
		 mi.addActionListener(this);
         menu.add(mi);
		 
         mi = new MenuItem("Set Font"); 
		 mi.addActionListener(this);
         menu.add(mi);
      
         cbmi = new CheckboxMenuItem("Scale Node Size");
         cbmi.setState(true);
         cbmi.addItemListener(this);
         menu.add(cbmi);
      
         cbmi = new CheckboxMenuItem("Use Node ID As Default Label");
         cbmi.setState(true);
         cbmi.addItemListener(this);
         menu.add(cbmi);
      
         cbmi = new CheckboxMenuItem("High Quality Display");
         cbmi.setState(false);
         cbmi.addItemListener(this);
         menu.add(cbmi);
		 
         menubar.add(menu);
      
//         setMenuBar(menubar);
      
      
         setLayout(new BorderLayout());
     	

         // panel for controls
         LPanel p = new LPanel();
		 Label l;

		// Have to add keyListener to all focus enabled components
		// l.addKeyListener(this);
		 // A LABEL FOCUS TRAVERSABLE !!! Think SUN made a mistake
		 
		//if (this.isFocusTraversable() == true)
		//		System.err.println("Is focus traversable\n");
		 
         /*CheckboxGroup mode_group = new CheckboxGroup();
         p.constraints.insets.bottom = 0;
		 Checkbox cb = p.addCheckbox("Create Nodes", mode_group, true, 1, -1, 
						              1.0, 1.0, 0, 0);
		 cb.addKeyListener(this);
		 cb.addItemListener(this);
		 
         cb = p.addCheckbox("Create Edges", mode_group, false, 0, -1, 1.0, 
						     1.0, 0, 0);
		 cb.addKeyListener(this);
		 cb.addItemListener(this);
         p.constraints.insets.top = p.constraints.insets.bottom = 0;
		 
         cb = p.addCheckbox("Select Nodes", mode_group, false, 1, -1, 1.0, 
						      1.0, 0, 0);
		 cb.addKeyListener(this);
		 cb.addItemListener(this);
		 
         cb = p.addCheckbox("Select Edges", mode_group, false, 0, -1, 1.0, 
			       			 1.0, 0, 0);
		 cb.addKeyListener(this);
		 cb.addItemListener(this);
         p.constraints.insets.top = p.constraints.insets.bottom = 0;

         cb = p.addCheckbox("Select Nodes or Edges", mode_group, false, 0, -1, 
						     1.0, 1.0, 0, 0);
		 cb.addKeyListener(this);
		 cb.addItemListener(this);*/
      
         portScroller_ = new ViewportScroller(90, 90, 500.0, 500.0, 400.0, 
						                      400.0, 0.0, 0.0, this);
         portScroller_.setBackground(Color.lightGray);

         p.constraints.insets.bottom = 0;

         Button bt = p.addButton("Map Current Sector", 0, 0, 1.0, 1.0, 0, 0);         
         bt.addKeyListener(this);
         bt.addActionListener(this);
         
         l = p.addLabel("Viewing Offset", 0, 0, 1.0, 1.0, 0, 0);
		 l.addKeyListener(this);

         p.constraints.insets.top = p.constraints.insets.bottom = 0;
         p.addComponent(portScroller_, 0, 0, 1.0, 1.0, 0, 0);
         p.constraints.insets.top = p.constraints.insets.bottom = 0;

         bt = p.addButton("Center", 0, 0, 1.0, 1.0, 0, 0);
		 bt.addKeyListener(this);
		 bt.addActionListener(this);
      
         scaleLabel_ = p.addLineLabel("Scale: 1", 0);     
		 scaleLabel_.addKeyListener(this);
      
         LPanel sp = new LPanel();
         sp.spacing = 0;
         sp.constraints.insets.top = sp.constraints.insets.bottom = 0;
         bt = sp.addButton("Scale / 2", 1, -1, 1.0, 1.0, 0, 0);
		 bt.addKeyListener(this);
		 bt.addActionListener(this);
         bt = sp.addButton("Scale = 1", 1, -1, 1.0, 1.0, 0, 0);
		 bt.addKeyListener(this);
		 bt.addActionListener(this);
         bt = sp.addButton("Scale * 2", 0, -1, 1.0, 1.0, 0, 0);
		 bt.addKeyListener(this);
		 bt.addActionListener(this);
         sp.finish();
      
         p.addComponent(sp, 0, 0, 1.0, 1.0, 0, 0);
      
         p.constraints.insets.top = 0;
//         AngleControlPanel angc = new AngleControlPanel(180, 76, this, this);
         
         p.addComponent(        secPanel_ = new SectorPanel(), 0, 0, 1.0, 1.0, 1, 0);
      
      
      	// super panel is there just to allow controls to be
      	// fixed to top instead of centered
         Panel controls_superpanel = new Panel();
      
         controls_superpanel.add("North", p);
         p.finish();
         add("West", controls_superpanel);
	     controls_ = controls_superpanel;
      
         graph_ = graph_in;
      
      
         Node.defaults.setBoundingBox(20, 20, 20);
      
      	// the graph viewing canvas
         graphCanvas_ = new GraphCanvas(graph_, this, this);
         graphCanvas_.setMouseMode(GraphCanvas.SELECT_NODES);      
      	// the graph viewing panel (canvas and scrollbars)
         viewingPanel_ = new ScrolledPanel(graphCanvas_, this, this);
		 // ATTENTION - The third argument specifies the key listener
		 // wich will be used when the controls are not visible

         add("Center", viewingPanel_);
         setBackground(Color.lightGray);
         validate();
      }
   
   
      public void itemStateChanged(ItemEvent event) {
   	    // The source of the event
	    Object source = event.getSource();
   
	     if(source instanceof Checkbox)
         {
            CheckboxGroup cbgrp = ((Checkbox)(source)).getCheckboxGroup();
            Checkbox selected = cbgrp.getSelectedCheckbox();
            String label = selected.getLabel();
         
            int mode = GraphCanvas.CREATE_NODES;
            if(label.equals("Create Edges"))
               mode = GraphCanvas.CREATE_EDGES;
            else if(label.equals("Select Nodes"))
               mode = GraphCanvas.SELECT_NODES;
            else if(label.equals("Select Edges"))
               mode = GraphCanvas.SELECT_EDGES;
            else if(label.equals("Select Nodes or Edges"))
               mode = GraphCanvas.SELECT_BOTH;
         
            graphCanvas_.setMouseMode(mode);
         }
         else if(source instanceof CheckboxMenuItem)
         {
            String label = ((CheckboxMenuItem)(source)).getLabel();
            boolean state = ((CheckboxMenuItem)(source)).getState();
         
            if(label.equals("Scale Node Size"))
               graphCanvas_.scaleBounds(state);
            else if(label.equals("Show Controls  [s]")) {
               if(state)
		          controls_.setVisible(true);
	           else
		          controls_.setVisible(false);
	        validate();
	        }
            else if(label.equals("Directed"))
               graphCanvas_.setDirected(state);
            else if(label.equals("Use Node ID As Default Label"))
            {
               Node.setDefaultLabel(state);
               graphCanvas_.update(false);
            }
            else if(label.equals("High Quality Display"))
               graphCanvas_.setQuality(state == false? 1 : 2);
         }
  	  } 

      public void actionPerformed(ActionEvent event) {
   	    // The source of the event
	    Object source = event.getSource();

        if(source instanceof MenuItem)
         {
            GraphAlgorithm alg;
         
            MenuItem menuitem = (MenuItem)source;
         
            alg = (GraphAlgorithm) algHashTable_.get(menuitem);
            if(alg != null)
            {
               applyAlgorithm_(alg);
            }
            else
            {
               String label = menuitem.getLabel();
            
               if(label.equals("Open Example Graph")) {
                  URL src = null;
                  try {
                     src = new URL(context_, "example.gml");
                     InputStreamReader strm = new
							 InputStreamReader(src.openStream());
                     GMLlexer lexer = new GMLlexer(strm);
                     GMLfile_ = new GMLobject(lexer, null);
                     GMLobject gmlgraph = GMLfile_.getGMLSubObject("graph", 
									              GMLobject.GMLlist, false);
                  
                     Graph newgraph = null;
                     newgraph = new Graph(gmlgraph);
                     graph_.copy(newgraph);
                     graphCanvas_.update(true);
                  
                     filename_ = null;
                     setTitle_();
                  }
                  catch(Exception e) {
                        new MessageDialog(this, "Error",
                                          "Error loading example graph.", true);
                  };
               
               }
               else if(label.equals("Open (GML)")) {
                  String filename = null;
               
                     FileDialog fd;
                     try {
                        fd = new FileDialog(this, "Open VGJ File (GML)", 
										FileDialog.LOAD);
                        fd.show(); }
                     catch(Throwable e) {
                        MessageDialog dg = new MessageDialog(this, "Error", 
						   "It appears your VM does not allow file loading.", 
						   true);
                        return;
                     }
                     filename = fd.getFile();
                     if(filename == null)
                        return;
                     filename = fd.getDirectory() + filename;

                     loadFile(filename);
                     return;
               }
               else if(label.equals("Save (GML)") || 
					   label.equals("Save As (GML)"))
               {
                  try
                  {
                     String filename;
                     if(label.equals("Save As (GML)") || filename_ == null)
                     {
			            FileDialog fd;
			            try {
                           fd = new FileDialog(this, "Save VGJ File (GML)", 
										       FileDialog.SAVE);
                           fd.show(); }
                        catch(Throwable e) {
                           MessageDialog dg = new MessageDialog(this, "Error", 
							  "It appears your VM does not allow file saving.",
							  true);
                           return;
                        }

                        filename = fd.getFile();
                        if(filename == null)
                           return;
                     
                        // Work around JDK Windows bug.
                        if(filename.endsWith(".*.*"))
                        {
                           String tmpstr = filename.substring(0, 
										               filename.length() - 4);
                           filename = tmpstr;
                        }
                        filename = fd.getDirectory() + filename;
                     }
                     else
                        filename = filename_;
                  
                     PrintWriter ps = new PrintWriter(
									          new FileOutputStream(filename));
                     if(GMLfile_ == null)
                     {
                        GMLfile_ = new GMLobject(null, GMLobject.GMLfile);
                        GMLfile_.addObjectToEnd(new GMLobject("graph", 
												GMLobject.GMLlist));
                     }
                     GMLobject gmlgraph = GMLfile_.getGMLSubObject("graph", 
									               GMLobject.GMLlist, false);
                     graph_.setGMLvalues(gmlgraph);
                     gmlgraph.prune();
                  
                     ps.println(GMLfile_.toString(0));
                     ps.close();
                  
                     filename_ = filename;
                     setTitle_();
                  }
                     catch (IOException e)
                     {
                        MessageDialog dg = new MessageDialog(this, "Error", 
										              e.getMessage(), true);
                     }
               
               }
               else if(label.equals("Exit This Window"))
                  Destroy();
               else if(label.equals("Delete Selected Items"))
                  graphCanvas_.deleteSelected(true);
               else if(label.equals("Select All"))
                  graphCanvas_.selectAll();
               else if(label.equals("Remove All Edge Bends"))
                  graphCanvas_.removeEdgeBends();
               else if(label.equals("Remove All Groups"))
                  graphCanvas_.removeGroups();
               else if(label.equals("Group Control")) {
                  if(groupControl_ == null)
                     groupControl_ = new GroupControl(this, graphCanvas_, this);
                  else
                     groupControl_.showMe();
               }
               else if(label.equals("Set New Node Properties"))
                  graphCanvas_.setNodeProperties(true);
               else if(label.equals("Set Node Spacing"))
               {
                  if(algPropDialog_ == null)
                     algPropDialog_ = new AlgPropDialog(this, graphCanvas_);
                  else
                     algPropDialog_.showMe();
               }
               else if(label.equals("Set Font"))
               {
                  if(fontPropDialog_ == null)
                     fontPropDialog_ = new FontPropDialog(this, graphCanvas_);
                  else
                     fontPropDialog_.showMe();
               }
               else if(label.equals("Edit Text Representation (GML)"))
               {
                  graphCanvas_.unselectItems();
                  GraphEdit ge = new GraphEdit(graph_, graphCanvas_);
                  ge.pack();
                  ge.show();
               }
               else if(label.equals("PostScript Output"))
               {
                  if(psDialog_ == null)
                     psDialog_ = new PSdialog(this, graphCanvas_);
                  else {
                     psDialog_.pack();
                     psDialog_.show();
                  }
               }
            }
         } 
         else if(source instanceof Button)
         {
            Button button = (Button)source;
            String label = button.getLabel();
            if(label.equals("Scale / 2"))
            {
               scale_ /= 2.0;
               graphCanvas_.setScale(scale_);
            
               scaleLabel_.setText("Scale: " + scale_);
            }
            else if(label.equals("Scale * 2"))
            {
               scale_ *= 2.0;
               graphCanvas_.setScale(scale_);
            
               scaleLabel_.setText("Scale: " + scale_);
            }
            else if(label.equals("Scale = 1"))
            {
               scale_ = 1.0;
               graphCanvas_.setScale(scale_);
            
               scaleLabel_.setText("Scale: " + scale_);
            }
            else if (label.equals("Map Current Sector")) 
            { 
               TWSession.getCurrentSession().getMap().mapCurrentSector(4); 
            } 
            
            else if(label.equals("Center"))
            {
               DDimension port_dim = viewingPanel_.getPortSize();
               DDimension cont_dim = viewingPanel_.getContentSize();
            
               double x = (cont_dim.width - port_dim.width) / 2.0;
               double y = (cont_dim.height - port_dim.height) / 2.0;
            
               viewingPanel_.scrollTo((int)x, (int)y);
               portScroller_.setOffset(x, y);
            }
         }
      }
   
	  // AngleControlInterface 
      public void angleControlChange(int eventID, DPoint angles)
	  {
          if(eventID == AngleControlPanel.ANGLE) {
             graphCanvas_.setWireframe(true);
             graphCanvas_.setViewAngles(angles.x, angles.y);
          }
          if(eventID == AngleControlPanel.DONE) {
             graphCanvas_.setWireframe(false);
             graphCanvas_.setViewAngles(angles.x, angles.y);
          }
	  }

      // GraphCanvasInterface
      public void graphCanvasChange(int eventID, Object arg)
	  {
          if(eventID == GraphCanvas.UPDATE)
          {
             cbmiDirected_.setState(graph_.isDirected());
          }
		  else
            // Redirect event to ScrolledPanel
            viewingPanel_.graphCanvasChange(eventID, arg);
	  }

	  public void scrolledPanelChange(int eventID)
	  {
          if(eventID == ScrolledPanel.RESIZE)
         	// RESIZE event from panel.
          {
             DDimension tmp_dim;
            
             tmp_dim = viewingPanel_.getPortSize();
             portScroller_.setPortSize(tmp_dim.width, tmp_dim.height);
          
             tmp_dim = viewingPanel_.getContentSize();
             portScroller_.setContentSize(tmp_dim.width, tmp_dim.height);
          
             tmp_dim = viewingPanel_.getOffset();
             portScroller_.setOffset(tmp_dim.width, tmp_dim.height);
          }
          else if(eventID == ScrolledPanel.OFFSET)
          {
             DDimension tmp_dim = viewingPanel_.getOffset();
             portScroller_.setOffset(tmp_dim.width, tmp_dim.height);
          }
	  }
	  
	  // ViewportInterface
      public void viewportScrollerChange(int eventID)
	  {
          if(eventID == ViewportScroller.SCROLL) {
             graphCanvas_.setWireframe(true);
             viewingPanel_.scrollTo((int)portScroller_.getOffsetX(),
                                       (int)portScroller_.getOffsetY());
          }
          if(eventID == ViewportScroller.DONE) {
             graphCanvas_.setWireframe(false);
             viewingPanel_.scrollTo((int)portScroller_.getOffsetX(),
                                       (int)portScroller_.getOffsetY());
          }
	  }
   

  	class GWAdapter extends WindowAdapter
	{
		
		public void windowClosing(WindowEvent event)
		{
			Destroy();
		}
	}

	  public void keyTyped(KeyEvent e)
	  {
		 int keyChar = e.getKeyChar(); 
		 
		 //System.err.println("Key typed  *************************" + keyChar);

	     if(keyChar == 's')
	        showControls_.setState(!showControls_.getState());
	     else
           graphCanvas_.keyTyped(e);
         if(showControls_.getState())
	        controls_.setVisible(true);
	     else
	        controls_.setVisible(false);
	    validate();
	  }
	  
	  public void keyPressed(KeyEvent e)
	  {
         graphCanvas_.keyPressed(e);
	  }

	  public void keyReleased(KeyEvent e)
	  {
		// Not needed
	  }

   
   // Function is called on an exit menu choice or delete from the WM menu
      public void Destroy()
      {
         dispose();
      }
   
   
   
   
   
      public void addAlgorithm(GraphAlgorithm alg, String name)
      {
         MenuItem menuitem;
      
         menuitem = new MenuItem(name);
		 menuitem.addActionListener(this);
         algorithmMenu_.add(menuitem);
      
      	 // Algorithms keyed by menuitems.
         algHashTable_.put(menuitem, alg);
         algNameHashTable_.put(name, alg);
      }
   
   
   
      public void addAlgorithmMenu(String name)
      {
         Menu menu;
      
         menu = new Menu(name);
         algorithmMenu_.add(menu);
      
      	// Menus keyed by names.
         menuHashTable_.put(name, menu);
      }
   
   
   
   
      public void addAlgorithm(GraphAlgorithm alg, String menuname, String name)
      {
         Menu menu = (Menu) menuHashTable_.get(menuname);
         if(menu == null)
            return;
      
         MenuItem menuitem = new MenuItem(name);
		 menuitem.addActionListener(this);
         menu.add(menuitem);
      
         algHashTable_.put(menuitem, alg);
         algNameHashTable_.put(menuname + "." + name, alg);
      }
   
   
   
   
   
      private void setTitle_()
      {
         if(filename_ != null)
            setTitle("VGJ:   " + filename_);
      }
   
   
   
   
      public static void setContext(URL context)
      {
         context_ = context;
      }
   
   
   


      public void loadFile(String filename)
      {
              try {
                     File fname = new File(filename);
                     int size = (int)fname.length();
                     int bytes_read = 0;
                     FileInputStream infile = new FileInputStream(fname);
                     byte[] data = new byte[size];
                     while (bytes_read < size)
                        bytes_read += infile.read(data, bytes_read, size - bytes_read);
                  
                     StringReader stream = new StringReader(new String(data));
                     GMLlexer lexer = new GMLlexer(stream);
                  
                  
                     try
                     {
                        GMLfile_ = new GMLobject(lexer, null);
                        GMLobject gmlgraph = GMLfile_.getGMLSubObject("graph", GMLobject.GMLlist, false);
                        if(gmlgraph == null)
                        {
                           GMLfile_ = null;
                           new MessageDialog(this, "Error",
                                             "File does not contain a graph.", true);
                           return;
                        }
                     
                        Graph newgraph = null;
                     
                        newgraph = new Graph(gmlgraph);
                        graph_.copy(newgraph);
                        graphCanvas_.update(true);
                     
                        filename_ = filename;
                        setTitle_();
                     }
                        catch(ParseError error)
                        {
                           new MessageDialog(this,
                                             "Error", error.getMessage() +
                                             " at line " + lexer.getLineNumber() +
                                             " at or near \""
                                             + lexer.getStringval() + "\".", true);
                           return;
                        }
                        catch(IOException error)
                        {
                           MessageDialog dg = new MessageDialog(this,
                                                               "Error", error.getMessage(), true);
                           return;
                        }
                  }
                     catch (FileNotFoundException e)
                     {
                        MessageDialog dg = new MessageDialog(this,
                            "Error", "Error loading file  \"" + filename + "\".", true);
                     }
                  
                     catch (IOException e)
                     {
                        MessageDialog dg = new MessageDialog(this,
                                                            "Error", e.getMessage(), true);
                     }


      }


      public void selectNode(int node_index) {
         graphCanvas_.selectNode(node_index);
      }



      private void applyAlgorithm_(GraphAlgorithm alg)
      {
               if(graph_.numberOfNodes() < 1)
                  new MessageDialog(this, "Error", "Graph is empty.", true);
               else
               {
                  graph_.removeGroups();  // Remove group nodes.
                  graph_.pack();  // Pack the indexes.
               
                  String msg;
                  graphCanvas_.setWireframe(true);
                  msg = alg.compute(graph_, graphCanvas_);
                  graphCanvas_.setWireframe(false);
               
                  if(msg != null)
                     new MessageDialog(this, "Message", msg, true);
               
                  graphCanvas_.update(true);
               }
      }



      public void applyAlgorithm(String name)
      {
          GraphAlgorithm alg = (GraphAlgorithm) algNameHashTable_.get(name);
          if(alg != null)
            {
               applyAlgorithm_(alg);
            }
      }

    public void scrollTo(int x, int y) 
       { 
           viewingPanel_.scrollTo((int)x, (int)y); 
           portScroller_.setOffset(x, y); 
       } 
    
       public void TWUpdate() 
       { 
    
           if (isShowing() && graph_.firstNode() != null) 
   {        TreeAlgorithm alg = (TreeAlgorithm) algNameHashTable_.get("Tree.Tree Down"); 
           alg.setRoot(((TWGraph) graph_).getRoot()); 
           applyAlgorithm_(alg); 
           Node focus = ((TWGraph) graph_).getFocus(); 
   } 
         //  scrollTo((int) focus.getPixelPosition().x, (int) focus.getPixelPosition().y); 
   //        System.out.println((int) focus.getPixelPosition().x + " " + (int) focus.getPixelPosition().y); 
          // graphCanvas_.update(true); 
       } 


   }
