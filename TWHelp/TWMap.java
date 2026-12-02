package TWHelp;

import java.awt.Frame;
import EDU.auburn.VGJ.VGJ;
import EDU.auburn.VGJ.graph.TWGraph;
import EDU.auburn.VGJ.gui.GraphWindow;


public class TWMap extends TWObject
{

    public static boolean isSingular() {return true;}
    public static String getName() {return "";}
    
    GraphWindow gw;
    TWGraph graph;
    
    public TWMap()
    {
    }
    
    void init()
    {
        gw = VGJ.buildWindow();    
        graph = (TWGraph) gw.getGraph();
    }

    public void showWindow()
    {
        if (gw == null) init();        
		
        gw.show();    
	gw.TWUpdate();
        update();

        
        
    }
    
    public void hideWindow()
    {
        if (gw == null) init();
        gw.hide();
    }
    
    public void flipWindow()
    {
        if (gw == null) init();
    
        if (gw.isShowing())
            hideWindow();
        else
            showWindow(); 
    }
    
    public Frame getWindow()
    {
        if (gw == null) init();    
        return (Frame) gw;
    }
    
    //refreshes info for current nodes in the map
    public void update()
    {    
        if (graph == null) init();    
        if (gw.isShowing())
        {
            graph.updateNodes();
            gw.TWUpdate();
        }
    }
    
    //rebuilds map starting from root sector, extending out l levels.
    public void mapSector(Sector s, int l)
    {
        if (graph == null) init();    
        graph.rebuildGraph(s, l);
        gw.TWUpdate();
    }

    public void mapBubble(Bubble b)
    {
        if (graph == null) init();    
        graph.rebuildGraphFromBubble(b.door, b.sectors);
        gw.TWUpdate();
    }
    
    public void mapCurrentSector(int l)
    {
        Sector s = TWSession.getCurrentSession().getInfo().getCS();
        if (s != null)
            mapSector(s, l);
    }
}