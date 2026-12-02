

package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Date;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;
import java.io.Serializable;
import java.lang.reflect.Array;
public class BubbleAnalysis extends SectorAnalysis implements ActionListener, ItemListener
{
    public static String getName()
    {return "Bubble Analysis";
    }    

    public static boolean isSingular() {return true;}

    public BubbleAnalysis()
    {

    }

    Sector theSector = null;
    Bubble theBubble = null;
    
    int filterLevel = 3;
    Vector result;
    public Vector getResult() {return result;}
    public void setResult(Vector r) {result = r;}

    public void executeAnalysis()
    {
        result = new Vector();
        Enumeration e = TWSession.getCurrentSession().getInfo().getBubbles();
        while (e.hasMoreElements())
            result.add(e.nextElement());
    }
 

	 

	List sectorNumber;
	TextArea sectorData, sectorNote;	    
    TextField filterLevelTF;
	Button findBubbles, filterData, mapSector, eprobeThisBubble, eprobeAllBubbles;	
    Panel resultPanel;
    public Component getResultDisplay()
    {
        resultPanel = new Panel(new BorderLayout());

        Panel p = new Panel(new BorderLayout());
        sectorData = new TextArea();
        sectorData.setEditable(false);
        sectorNote = new TextArea();        
        sectorNote.addTextListener(this);
        p.add(sectorData, BorderLayout.CENTER);
        p.add(sectorNote, BorderLayout.SOUTH);        
        resultPanel.add(p,BorderLayout.CENTER);

        sectorNumber = new List();         
   	    sectorNumber.addItemListener(this);
        showSectors();
        resultPanel.add(sectorNumber, BorderLayout.WEST);       
        
		Panel p2 = new Panel(new FlowLayout(FlowLayout.LEFT));	
        p2.add(findBubbles = new Button("Find Bubbles"));
        findBubbles.addActionListener(this);
        p2.add(new Label("Show Bubble Sizes Greater Than"));
        p2.add((filterLevelTF = new TextField("3", 3)));
        p2.add((filterData = new Button("Filter")));
        filterData.addActionListener(this);
        p2.add((mapSector = new Button("Map This Bubble")));
        mapSector.addActionListener(this);
        p2.add(eprobeThisBubble = new Button("Eprobe This Bubble"));
        eprobeThisBubble.addActionListener(this);
        p2.add(eprobeAllBubbles = new Button("Eprobe Bubbles in List"));
        eprobeAllBubbles.addActionListener(this);
        resultPanel.add(p2,BorderLayout.SOUTH);

        return resultPanel;
    }

    public void actionPerformed(ActionEvent e)   
    {									
        if (e.getSource() == mapSector)
        {
            if (theBubble != null)
            {
                TWSession.getCurrentSession().getMap().showWindow();
                TWSession.getCurrentSession().getMap().mapBubble(theBubble);
            }
        }
        else if (e.getSource() == findBubbles)
        {
            Thread t = new Thread(new Runnable() {
                public void run()
                {
                    findBubbles.setEnabled(false);
                    BubbleFinder.DoSearch();
                    findBubbles.setEnabled(true);
                    executeAnalysis();
                    showSectors();                    
                }
            });
            t.start();
        }
        else if (e.getSource() == filterData)
        {
            filterLevel = Integer.parseInt(filterLevelTF.getText());
            showSectors();
        }
        else if (e.getSource() == eprobeThisBubble)
        {
            Vector list = new Vector();
            if (theBubble != null)
            {
                addEprobeList(list, theBubble);
                TWSession.getCurrentSession().getHelper().runScript(new EprobeExplore(list));
            }
        }
        else if (e.getSource() == eprobeAllBubbles)
        {
            Enumeration enumer = sectorsListed.elements();
            Vector list = new Vector();            
            while (enumer.hasMoreElements())
            {
                addEprobeList(list, (Bubble) enumer.nextElement());
            }
            TWSession.getCurrentSession().getHelper().runScript(new EprobeExplore(list));                       
        }
    }
	
    public void addEprobeList(Vector list, Bubble bubble)
    {        
        int numAdded = 0;
        if (bubble.getSize() == 1)
        {
            list.addElement(new Integer(bubble.door.number));
            numAdded++;
        }
        else
        {
            Vector v = bubble.getDeadEnds();
            numAdded = v.size();
            list.addAll(v);
        }
        
        if (numAdded == 0)
        {
            list.addAll(bubble.getSectors());
        }

    }
    
    
    
    public void itemStateChanged(ItemEvent e)
    {
        if (e.getSource() == sectorNumber)
        {
            theBubble = (Bubble) sectorsListed.get(sectorNumber.getSelectedItem());
            theSector = theBubble.door;
            displaySector();
        }
    }
    
    public void textValueChanged(TextEvent e) 
    {
        if (theSector != null)
            theSector.setNote(sectorNote.getText());
    }
    	
    Hashtable sectorsListed;
	private void showSectors()
	{
        sectorsListed = new Hashtable();
		if(sectorNumber == null)
			return;
		sectorNumber.removeAll();
		Enumeration e = getResult().elements();
		while (e.hasMoreElements())
		{	
            Bubble b = (Bubble) e.nextElement();
            if (b.sectors.size() > filterLevel)
            {
                String sectorStr = b.door.number + " - " + b.sectors.size();
	    		sectorNumber.addItem(sectorStr);
                sectorsListed.put(sectorStr, b);
    		}
		}
	}
    

    private void displaySector()
    {        
        sectorData.setText("");
        
        String resultString = "Sector  : " + theSector.number + theSector.getArea();
        
        if (theSector.getVisited())
            resultString += " (Explored)\n";
        else
            resultString += " (Unexplored)\n";    
        
        if (theSector.port != null)
        {
            resultString += " Ports   : ";
            if (theSector.port.name != null && theSector.port.name.length() > 0)
                resultString += theSector.port.name + " ";
            resultString += "(" + theSector.port.getTypeString() + ")\n";            
        }
        
        resultString += "Warps to Sector(s) : ";
        
        Vector warps = theSector.getWarps();
        
        for (int counter = 0; counter < warps.size(); counter++)
        {
            Sector sec = (Sector) warps.elementAt(counter);
            
            if (sec.getVisited())
            {
                resultString += Integer.toString(sec.number);
            }
            else
            {
                resultString += "(" + Integer.toString(sec.number) + ")";
            }

            if (counter < warps.size() - 1)
                resultString += " - ";
        }
        
        resultString += "\n";            
        
        resultString += "\n";
        resultString += "Bubble Info:  " + theBubble.sectors.size();

        sectorData.setText(resultString);
        sectorNote.setText(theSector.getNote());
    }
}







