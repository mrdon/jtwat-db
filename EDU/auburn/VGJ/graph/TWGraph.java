package EDU.auburn.VGJ.graph;

import java.awt.Color;
import java.util.Vector;
import java.util.Hashtable;
import TWHelp.TWSession;
import TWHelp.TWInfo;
import TWHelp.Sector;
import TWHelp.Port;


public class TWGraph extends Graph
{
    Vector index;
    double twopie = 2.0 * Math.PI;

    Node root;
    Sector currentCS;
    Hashtable expansion;

    Vector bubbleV;

    public TWGraph()
    {
        super(true);
        index = new Vector();
    }

    public Node getRoot() {return root;}
    public void setRoot(Node r) {root = r;}
    public Sector getCS() {return currentCS;}
    public void setCS(Sector c) {currentCS = c;}

    public Node getFocus() 
    {
        Node result;
        TWInfo info = TWSession.getCurrentSession().getInfo();
  
        if (info.getCS() == null || (result = getNodeFromId(info.getCS().number)) == null)
            result = getRoot();
        return result;
    }

    public void deleteAll()
    {
      /*  if (index == null)
            return;
        
        for (int counter = 0; counter < index.size(); counter++)
        {
            removeNode(((Integer) index.elementAt(counter)).intValue());
        }    
        
        index.removeAllElements();*/
        
        int t;
        while ((t= firstNodeIndex()) != -1)
            removeNode(t);
    }
    
    public void updateNodes()
    {
        //make sure all nodes have the latest info
        Node n = firstNode();
        while (n != null)
        {

            if (!n.isGroup())
            {
                Sector s = getSectorFromNode(n);
                if (s != null)
                {
                    assignColor(n, s);                        
                }
            }
            n = nextNode(n);
        }
        
        if (firstNode() != null) //need to check if we put CS in the map
        {
            if (getNodeFromId(TWSession.getCurrentSession().getInfo().getCS().number) != null)      
            {  
                addChildren(TWSession.getCurrentSession().getInfo().getCS(), null);
            }
        }    
        
    }
    
    
    public void rebuildGraph(Sector r, int level)
    {    
        deleteAll();
        expansion = new Hashtable();
        
        setRoot(addSector(r, null, 0.0, 0.0));
       
        Vector queue = new Vector();
        queue.add(r);

    
        for (int counter = 0; counter < level; counter++)
        {       
            Vector nextQueue = new Vector();
            for (int ocounter = 0; ocounter < queue.size(); ocounter++)
            {
                addChildren((Sector) queue.elementAt(ocounter), nextQueue);
            }            
            queue = nextQueue;
        }

    }
    
    public void rebuildGraphFromBubble(Sector door, Vector bubbles)
    {
        deleteAll();
        expansion = new Hashtable();
    
        setRoot(addSector(door, null, 0.0, 0.0));
   
        Vector queue = new Vector();
        queue.add(door);
        bubbles.addElement(door);
	bubbleV = bubbles;	

        while (queue.size() > 0)
        {       
            Vector nextQueue = new Vector();
            for (int ocounter = 0; ocounter < queue.size(); ocounter++)
            {
                Sector b = (Sector) queue.elementAt(ocounter);
                if (bubbles.contains(b))
                    addChildren(b, nextQueue);
            }            
            queue = nextQueue;
        }
    }
    
    public Sector getSectorFromNode(Node n) { return TWSession.getCurrentSession().getInfo().getSector(n.getId());}
    
    
    public boolean addChildren(Node n)
    {
       return addChildren(getSectorFromNode(n), null);
    }
    
    public boolean addChildren(Sector s, Vector queue)
    {
    
        Node parent = getNodeFromId(s.number);
        
        if (parent == null)
            return false;
        
        boolean added = false;
        Vector warps = s.getWarps();
        for (int wc = 0; wc < warps.size(); wc++)
        {
            Sector t = (Sector) warps.elementAt(wc);
            int windex;
            if ((windex = getIndexFromId(t.number)) == -1)
            {
                added = true;
                parent.addChild(addSector(t, s, 0.0, 0.0));
                if (queue != null) queue.addElement(t);
            }
            else if (getEdge(getIndexFromId(s.number), windex) == null)
            {
                insertEdge(getIndexFromId(s.number), windex);                        
            }             
        }     
        
        expansion.put(new Integer(s.number), new Boolean(true));        
        return added;           
    }
    
    public void deleteChildren(Node n)
    {
        Vector v = n.getAllChildren();
        
        for (int counter = 0; counter < v.size(); counter++)
        {
            Node t = (Node) v.elementAt(counter);
            deleteChildren(t);
            removeNode(t);
        }
        
        n.deleteChildren();
    }           

    
    public Node addSector(Sector s, Sector p, double x, double y)
    {
        String label = Integer.toString(s.number);                
        
        if (s.port != null)
        {
            label += " - "  + s.port.getTypeString();
        }

        int nindex;
        Node n = getNodeFromIndex((nindex = insertNodeAtId(s.number)));  
        
        n.setPosition(x,y);
        n.setLabel(label);
        if (p != null)   
        {    
            insertEdge(getIndexFromId(p.number), nindex);        
        
            if (!Sector.isOneWayWarp(p, s))
            {
                insertEdge(nindex, getIndexFromId(p.number));                
            }
        }
            
        index.addElement(new Integer(nindex));    
        
        assignColor(n, s);
        
        Boolean b;
        if ((b = (Boolean) expansion.get(new Integer(s.number))) != null)
        {
            if (b.booleanValue())
            {
                addChildren(s, null);
            }
        }
        else
        {
            expansion.put(new Integer(s.number), new Boolean(false));
        }
        
        return n;
    }
    
    
    void assignColor(Node n, Sector s)
    {
       
	if (bubbleV != null && bubbleV.contains(s))
	{
		n.setColor(Color.black);
	}
        else if (TWSession.getCurrentSession().getInfo().getCS() == s)
        {
            n.setColor(Color.magenta);
        }
        else if (s.isDeadEnd())
        {
            n.setColor(Color.blue);
        }
        else if (s.getVisited())
        {            
            n.setColor(Color.green);
        }
        else
        {
            n.setColor(Color.red);
        }
        
    }
    
    public void expandOrCollapseNode(Node n)
    {
        Boolean b = (Boolean) expansion.get(n.getIdObject());
        if (b != null)
        {
            if (b.booleanValue())
            {
                deleteChildren(n);
                expansion.put(n.getIdObject(), new Boolean(false));                
            }
            else
            {
                addChildren(n);
            }
        }
        else
        {
            System.out.println("EXPANDED OBJECT DID NOT EXIST");
        }

    }
}