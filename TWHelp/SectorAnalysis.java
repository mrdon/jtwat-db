package TWHelp;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.util.Date;
import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;
import java.io.Serializable;

public class SectorAnalysis extends TWAnalysis implements ActionListener, ItemListener, TextListener
{
    public static String getName() {return "Custom Sector Analyzer";}    

    public static boolean isSingular() {return true;}
	
    public static TWAnalysis getInstance() 
    {
        if (theInstance == null)
        {
            theInstance = new SectorAnalysis();
        }
        
        return theInstance;
    }

    protected static TWAnalysis theInstance = null;    
    
    Sector theSector = null;
    
    protected SectorAnalysis()
    {
    	addFilter(new SectorAnalysisFilter());
	}

    Vector result;
    public Vector getResult() {return result;}
    public void setResult(Vector r) {result = r;}

    public void executeAnalysis()
    {
        Enumeration allSectors = TWSession.getCurrentSession().getInfo().getAllSectors();
        Vector r = new Vector();
		while (allSectors.hasMoreElements())
		{		
           boolean filterResult = true;
           Sector s = (Sector) allSectors.nextElement();
           for (int counter = 0; counter < filters.size() && filterResult; counter++)
           {
                filterResult = ((SectorAnalysisFilter) filters.elementAt(counter)).doFilter(s);
           }
           
           if (filterResult)
               r.add(s);
		}
        
        setResult(r);        
    }

    Vector filters = new Vector();
    public void addFilter(SectorAnalysisFilter f)
    {
        filters.addElement(f);
    }

    public void clearFilters()
    {
        filters.removeAllElements();
    }
    
    public Vector getFilters()
    {
        return filters;
    }


	List sectorNumber;
    SectorPanel sectorData;
	TextArea sectorNote;	    
	Button setFilter, eprobe, getSector, mapSector;	
    public Component getResultDisplay()
    {
        Panel resultPanel = new Panel(new BorderLayout());

        Panel p = new Panel(new BorderLayout());
        sectorNote = new TextArea();        
        sectorNote.addTextListener(this);
        sectorData = new SectorPanel();
        p.add(sectorData, BorderLayout.CENTER);
        p.add(sectorNote, BorderLayout.SOUTH);        
        resultPanel.add(p,BorderLayout.CENTER);

        sectorNumber = new List();         
   	    sectorNumber.addItemListener(this);
        showSectors();
        resultPanel.add(sectorNumber, BorderLayout.WEST);       
        
		Panel p2 = new Panel(new FlowLayout(FlowLayout.LEFT));	
        p2.add(setFilter = new Button("Setup Filters"));
        setFilter.addActionListener(this);
        p2.add(eprobe = new Button("E-Probe Results"));
        eprobe.addActionListener(this);        
		getSector = new Button("Lookup Sector");        
        getSector.addActionListener(this);        
        p2.add(getSector);		
        mapSector = new Button("Map this Sector");
        mapSector.addActionListener(this);
        p2.add(mapSector);
        resultPanel.add(p2,BorderLayout.SOUTH);

        return resultPanel;
    }

    public void actionPerformed(ActionEvent e)   
    {		
        if (e.getSource() == setFilter)
        {
            SetFiltersDialog dlg = new SetFiltersDialog(TWSession.getCurrentSession().getHelper().getFrame(), this);
            if (dlg.doDialog())
            {
                executeAnalysis();
                showSectors();
            }                        
        }	
        else if (e.getSource() == eprobe)
        {
            TWSession.getCurrentSession().getHelper().runScript(new EprobeExplore(getResult()));
        }						
		else if (e.getSource() == getSector)
		{
			SectorLookupDialog dlg = new SectorLookupDialog(TWSession.getCurrentSession().getHelper().getFrame());
			int s = dlg.doDialog();
            
            if (s != -1)
                displaySector(s);
		}
        else if (e.getSource() == mapSector)
        {
            if (theSector != null)
                TWSession.getCurrentSession().getMap().mapSector(theSector, 4);
        }
    }
	
    public void itemStateChanged(ItemEvent e)
    {
        if (e.getSource() == sectorNumber)
        {
            String temp = sectorNumber.getSelectedItem();
            Integer tin = new Integer(temp);
            displaySector(tin.intValue());
        }
  
    }
    
    public void textValueChanged(TextEvent e) 
    {
        if (theSector != null)
            theSector.setNote(sectorNote.getText());
    }
    	
	private void showSectors()
	{
		if(sectorNumber == null)
			return;
		sectorNumber.removeAll();
		Enumeration e = getResult().elements();
		while (e.hasMoreElements())
		{	
			Sector temp = (Sector)e.nextElement();
			sectorNumber.addItem(new Integer(temp.number).toString());
		}
	}
    

    private void displaySector(int s)
    {        
        Sector t = TWSession.getCurrentSession().getInfo().getSector(s);
        
        if (t != null)
            theSector = t;
        
        sectorData.setSector(theSector);
        sectorNote.setText(theSector.getNote());
    }
}




class SectorLookupDialog extends Dialog implements ActionListener
{
    Button ok, cancel;
	TextField secNum;
	TextArea secText;
    int result = -1;
    
    SectorLookupDialog(Frame f)
    {
        super(f, "Lookup Sector", true);
        
        setLayout(new BorderLayout());
       
		
        Panel p = new Panel(new FlowLayout());
		Panel p2 = new Panel(new FlowLayout());
        
		p2.add(new Label("Enter sector number"));
		secNum = new TextField("",6);
		p2.add(secNum);
		add(p2, BorderLayout.CENTER);
        
		ok = new Button("Ok");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        add(p, BorderLayout.SOUTH);
        
        pack();
    }
        
    public void actionPerformed(ActionEvent evt) 
    {
        if (evt.getSource() == ok)
		{
			try
            {
                result = Integer.parseInt(secNum.getText());    
			}
			catch(NumberFormatException nfe)
			{
				dispose();
			}
			
		}
     
        dispose();                             
    }
        
    public int doDialog()
    {
        super.show();    
		return result;   
    }        
} 


class SetFiltersDialog extends JDialog implements ActionListener, ItemListener
{

    SectorAnalysis analysis;
    boolean result;
    
    JTextField areaName;
    JCheckBox hasBeaconCB;
    JTextField beaconText;
    JCheckBox hasPortCB;
    JTextField fType, oType, eType;
    JTextField nFigs;
    JCheckBox hasPlanetsCB;
    JTextField nWarps;
    JCheckBox isDeadEndCB, inBubbleCB;
    JCheckBox hasJournalCB;
    JTextField journalText;
    
    
    boolean hasPort, hasBeacon, hasPlanets, hasJournal, isDeadEnd, inBubble;
    
    JButton portDetails, ok, cancel;
    
    PortDetailsDialog pdlg;
    
    public SetFiltersDialog(Frame f, SectorAnalysis a)
    {
        super (f, "Filter Setup", true);
        analysis = a;
        
        Container content = getContentPane();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Area Name Contains:"));
        p.add(areaName = new JTextField("", 30));
        content.add(p);

        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(hasBeaconCB = new JCheckBox("Beacon Exists:", false));
        hasBeaconCB.setHorizontalTextPosition(SwingConstants.LEFT);
        hasBeaconCB.addItemListener(this);
        p.add(new JLabel("    Beacon Text Contains: "));
        p.add(beaconText = new JTextField("", 15));
        beaconText.setEnabled(false);
        content.add(p);

        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(hasPortCB = new JCheckBox("Port Exists:", false));
        hasPortCB.setHorizontalTextPosition(SwingConstants.LEFT);
        hasPortCB.addItemListener(this);
        p.add(new JLabel("    Port Type: (Ex: B S B)   "));
        p.add(new JLabel("F: "));
        p.add(fType = new JTextField("", 2));
        fType.setEnabled(false);
        p.add(new JLabel("O: "));
        p.add(oType = new JTextField("", 2));
        oType.setEnabled(false);        
        p.add(new JLabel("E: "));
        p.add(eType = new JTextField("", 2));
        p.add(portDetails = new JButton("Details..."));
        portDetails.setEnabled(false);
        portDetails.addActionListener(this);
        eType.setEnabled(false);        
        content.add(p);
        
        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Number of Fighters: "));
        p.add(nFigs = new JTextField("", 7));        
        content.add(p);

        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(hasPlanetsCB = new JCheckBox("Has Planets:", false));
        hasPlanetsCB.setHorizontalTextPosition(SwingConstants.LEFT);
        hasPlanetsCB.addItemListener(this);
        content.add(p);

        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(new JLabel("Number of Warps: "));
        p.add(nWarps = new JTextField("", 2));        
        p.add(isDeadEndCB = new JCheckBox("Sector is Dead End", false));
        isDeadEndCB.addItemListener(this);        
        content.add(p);       

        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(inBubbleCB = new JCheckBox("In a Bubble:", false));
        inBubbleCB.setHorizontalTextPosition(SwingConstants.LEFT);
        inBubbleCB.addItemListener(this);
        content.add(p);
        
        p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        p.add(hasJournalCB = new JCheckBox("Has Journal Entry:", false));
        hasJournalCB.setHorizontalTextPosition(SwingConstants.LEFT);
        hasJournalCB.addItemListener(this);
        p.add(new JLabel("    Journal Entry Contains: "));
        p.add(journalText = new JTextField("", 15));
        journalText.setEnabled(false);
        content.add(p);
        
        
        
        p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.add(ok = new JButton("Ok"));
        ok.addActionListener(this);
        p.add(cancel = new JButton("Cancel"));
        cancel.addActionListener(this);
        content.add(p);  
        
        pdlg = new PortDetailsDialog(this);
        
        setFilters();      
        pack();                
    }

    
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == portDetails)
        {
            pdlg.show();
        }
        else if (e.getSource() == ok)
        {
            analysis.clearFilters();
            if (areaName.getText().length() > 0)
            {
                analysis.addFilter(new AreaFilter(areaName.getText()));
            }
        
            if (hasBeacon)
            {
                if (beaconText.getText().length() > 0)
                {
                    analysis.addFilter(new BeaconFilter(beaconText.getText()));
                }
                else
                {
                    analysis.addFilter(new BeaconFilter());
                }
            }
            
            
            if (hasPort)
            {
                int fuel = 2, org = 2, equip = 2;
                
                if (fType.getText().equalsIgnoreCase("B"))
                    fuel = Port.BUY;
                else if (fType.getText().equalsIgnoreCase("S"))
                    fuel = Port.SELL;
                else
                    fuel = Port.EITHER;

                if (oType.getText().equalsIgnoreCase("B"))
                    org = Port.BUY;
                else if (oType.getText().equalsIgnoreCase("S"))
                    org = Port.SELL;
                else
                    equip = Port.EITHER;               
                
                if (eType.getText().equalsIgnoreCase("B"))
                    equip = Port.BUY;
                else if (eType.getText().equalsIgnoreCase("S"))
                    equip = Port.SELL;
                else
                    equip = Port.EITHER;
                
                if (pdlg.allZero())
                {              
                    analysis.addFilter(new PortFilter(fuel, org, equip));                    
                }
                else
                {
                    analysis.addFilter(new PortFilter(fuel, org, equip, pdlg.getPercentage(), pdlg.getCurrent(), pdlg.getMax()));
                }

            }

            if (nFigs.getText().length() > 0)
            {
                analysis.addFilter(new FighterFilter(Integer.parseInt(nFigs.getText())));
            }
            
            if (hasPlanets)
            {
                analysis.addFilter(new HasPlanetsFilter());
            }

            if (isDeadEnd)
            {
                analysis.addFilter(new DeadEndFilter());
            }
            else if (nWarps.getText().length() > 0)
            {
                analysis.addFilter(new WarpCountFilter(Integer.parseInt(nWarps.getText())));
            }

            if (inBubble)
            {
                analysis.addFilter(new InBubbleFilter());
            }


            if (hasJournal)
            {
                if (journalText.getText().length() > 0)
                {
                      analysis.addFilter(new JournalFilter(journalText.getText()));
                }           
                else
                      analysis.addFilter(new JournalFilter());
            }

            result = true;
            dispose();            
        }
        else if (e.getSource() == cancel)
        {
            result = false;
            dispose();
        }
    }
    
    public void itemStateChanged(ItemEvent e)
    {
        boolean selected = false;
        if (e.getStateChange() == e.SELECTED)
            selected = true;
        else if (e.getStateChange() == e.DESELECTED)
            selected = false;
        
        if (e.getSource() == hasPortCB)
        {
            fType.setEnabled(selected);
            oType.setEnabled(selected);
            eType.setEnabled(selected);            
            portDetails.setEnabled(selected);
            hasPort = selected;
        }
        else if (e.getSource() == hasBeaconCB)
        {
            beaconText.setEnabled(selected);        
            hasBeacon = selected;
        }
        else if (e.getSource() == hasJournalCB)
        {
            journalText.setEnabled(selected);        
            hasJournal = selected;
        }
        else if (e.getSource() == hasPlanetsCB)
        {
            hasPlanets = selected;
        }
        else if (e.getSource() == isDeadEndCB)
        {
            nWarps.setEnabled(!selected);        
            isDeadEnd = selected;
        }
        else if (e.getSource() == inBubbleCB)
        {
            inBubble = selected;
        }


    }

    public boolean doDialog()
    {
        show();
        return result;
    }


    public void setFilters()
    {
        Vector filters = analysis.getFilters();
        
        for (int counter = 0; counter < filters.size(); counter++)
        {
            SectorAnalysisFilter f = (SectorAnalysisFilter) filters.elementAt(counter);
            
            if (f instanceof AreaFilter)
            {
                areaName.setText(((AreaFilter) f).getArea());
            }
            else if (f instanceof BeaconFilter)
            {
                hasBeacon = true;
                hasBeaconCB.setSelected(true);
                if (!((BeaconFilter)f).getAnyBeacon())
                {
                    beaconText.setText(((BeaconFilter) f).getBeacon());
                }
            }
            else if (f instanceof PortFilter)
            {
                PortFilter p = (PortFilter) f;
                hasPort = true;
                hasPortCB.setSelected(true);
                if (!p.getAnyType())
                {
                    int types[] = p.getTypes();
                    if (types[0] == Port.BUY)
                        fType.setText("B");
                    else if (types[0] == Port.SELL)
                        fType.setText("S");

                    if (types[1] == Port.BUY)
                        oType.setText("B");
                    else if (types[1] == Port.SELL)
                        oType.setText("S");

                    if (types[2] == Port.BUY)
                        eType.setText("B");
                    else if (types[2] == Port.SELL)
                        eType.setText("S");                                                
                }

                if (!p.getAnyAmount())
                {
                    pdlg.setPercentage(p.getPercentage());
                    pdlg.setCurrent(p.getCurrent());
                    pdlg.setMax(p.getMax());
                }
            }
            else if (f instanceof FighterFilter)
            {
                nFigs.setText(Integer.toString(((FighterFilter) f).getNumFighters()));
            }
            else if (f instanceof HasPlanetsFilter)
            {
                hasPlanets = true;
                hasPlanetsCB.setSelected(true);
            }
            else if (f instanceof WarpCountFilter)
            {
                nWarps.setText(Integer.toString(((WarpCountFilter) f).getCount()));               
            }
            else if (f instanceof DeadEndFilter)
            {
                isDeadEnd = true;
                isDeadEndCB.setSelected(true);
            }
            else if (f instanceof InBubbleFilter)
            {
                inBubble = true;
                inBubbleCB.setSelected(true);
            }
            else if (f instanceof JournalFilter)
            {
                hasJournal = true;
                hasJournalCB.setSelected(true);
                if (!((JournalFilter) f).getAnyJournal())
                {
                    journalText.setText(((JournalFilter) f).getJournal());
                }

            }
        }        
    }

}

class PortDetailsDialog extends JDialog implements ActionListener
{
    int percentage[];
    int current[];
    int max[];
    
    JTextField percentTF[];
    JTextField currentTF[];
    JTextField maxTF[];
    JButton ok, cancel;

    public PortDetailsDialog(Dialog d)
    {
        super(d, "Port Specifics", true);
    
        Container content = getContentPane();
        content.setLayout(new BorderLayout());

        Box grid = new Box(BoxLayout.X_AXIS);
        
        Box p = new Box(BoxLayout.Y_AXIS);
        p.add(new JLabel(""));
        p.add(new JLabel("F"));
        p.add(new JLabel("O"));
        p.add(new JLabel("E"));                
        grid.add(p);
        
        p = new Box(BoxLayout.Y_AXIS);
        p.add(new JLabel("%"));
        percentTF = new JTextField[3];
        for (int counter = 0; counter < 3; counter++)
            p.add(percentTF[counter] = new JTextField("0", 2));
        grid.add(p);    

        p = new Box(BoxLayout.Y_AXIS);
        p.add(new JLabel("Current"));
        currentTF = new JTextField[3];
        for (int counter = 0; counter < 3; counter++)
            p.add(currentTF[counter] = new JTextField("0", 2));
        grid.add(p);    

        p = new Box(BoxLayout.Y_AXIS);
        p.add(new JLabel("Maximum"));
        maxTF = new JTextField[3];
        for (int counter = 0; counter < 3; counter++)
            p.add(maxTF[counter] = new JTextField("0", 2));
        grid.add(p);            
        content.add(grid, BorderLayout.CENTER);

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.add(ok = new JButton("Ok"));
        ok.addActionListener(this);
        panel.add(cancel = new JButton("Cancel"));
        cancel.addActionListener(this);
        content.add(panel, BorderLayout.SOUTH);
        
        percentage = new int[3];
        current = new int[3];
        max = new int[3];
        
        percentage[0] = percentage[1] = percentage[2] = 0;
        current[0] = current[1] = current[2] = 0;
        max[0] = max[1] = max[2] = 0;
        
        pack();
    }
    
    
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            for (int counter = 0; counter < 3; counter++)
                percentage[counter] = Integer.parseInt(percentTF[counter].getText());
            for (int counter = 0; counter < 3; counter++)
                current[counter] = Integer.parseInt(currentTF[counter].getText());
            for (int counter = 0; counter < 3; counter++)
                max[counter] = Integer.parseInt(maxTF[counter].getText());
        }
    
        dispose();
    }   
    
    public int[] getPercentage() {return percentage;}
    public int[] getCurrent() {return current;}
    public int[] getMax() {return max;}
    
    public void setPercentage (int p[]) 
    {
        percentage = p;
        for (int counter = 0; counter < 3; counter++)
            percentTF[counter].setText(Integer.toString(p[counter]));
    }
    public void setCurrent (int c[]) 
    {
        current = c;
        for (int counter = 0; counter < 3; counter++)
            currentTF[counter].setText(Integer.toString(c[counter]));        
    }
    
    public void setMax (int m[]) 
    {
        max = m;
        for (int counter = 0; counter < 3; counter++)
            maxTF[counter].setText(Integer.toString(m[counter]));        
    }   
    
    boolean allZero()
    {
        return (percentage[0] + percentage[1] + percentage[2] +
        current[0] + current[1] + current[2] +
        max[0] + max[1] + max[2]) == 0;        
    }
    
    
}