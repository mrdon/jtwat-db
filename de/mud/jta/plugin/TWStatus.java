package de.mud.jta.plugin;

import java.awt.*;
import de.mud.jta.Plugin;
import de.mud.jta.PluginBus;
import de.mud.jta.VisualPlugin;
import java.util.StringTokenizer;

public class TWStatus extends Plugin implements VisualPlugin {
    private static TWStatus theObject = null;
    public static TWStatus getTWStatus() {return theObject;}
   
    private Panel panel;
    private TextArea ta;    
    
    public TWStatus (PluginBus bus, final String id) {
        super(bus, id);
        theObject = this;
        
        panel = new Panel(new FlowLayout(FlowLayout.LEFT));
      
		ta = new TextArea("", 3, 93, TextArea.SCROLLBARS_NONE);       
        ta.setEditable(false);
       	ta.setBackground(Color.black);
	    ta.setForeground(Color.white);
		panel.add(ta);        
    }
    
   public Component getPluginVisual() {
    return panel;
   }

  public Menu getPluginMenu() {
    return null;
  }
  
  
  public void updateStatus(String status)
  {
    ta.setText(status);
  }
  
  
  
}
