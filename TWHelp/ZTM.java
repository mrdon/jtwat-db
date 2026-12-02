// Theres a problem with mapping the sectors adjacent to sector 1.
// i.e. you can't avoid any sectors in between. Therefore something
// needs to be done, such as checking if the sector is adjacent, and if
// so re working that particular sector with a random(?) sector till 
// a non adjacent is found.
// 



package TWHelp;

import java.util.Vector;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.Random;
import java.awt.*;
import java.io.*;

public class ZTM extends TWScript
{       
    public static String getName() {return "ZTM";}   
    static public String getCategory() {return "Exploration";}    
	public String getHelpString()
    {
        return "Zero turn mapping of the universe. This script should produce abotu a 100. It appears to start from scratch each time but *has* stored the previous information.";
    }
    int maxSectors;
	int startSector;
	int sixLoops;
	int owy;
	boolean start, toOneDone;
	boolean finalFewCheck;
	Vector vFinalFew = new Vector();
	Vector toExplore = new Vector();
	Vector checkSectors = new Vector();
	Vector toRemove = new Vector();
	Hashtable toOne = new Hashtable();
	Vector currentCheckLoop = new Vector();

    public  Object getPersistantInfo() {return arguments;}
    public  void setPersistantInfo(Object info) 
	{
		arguments = (Hashtable)info;
	}

    public  void setDefaultArguments()
    {

        //setArgument("startSector", new Integer("8"));
        //setArgument("maxSectors", new Integer("5000"));
        setArgument("sixLoops", new Integer("1"));
		setArgument("toExplore",toExplore);
		setArgument("checkSectors",checkSectors);
		setArgument("toRemove",toRemove);
		setArgument("start",new Boolean(true));
		setArgument("toOneDone",new Boolean(false));
		setArgument("toOne",toOne);
		setArgument("owy", new Integer("0"));
		setArgument("finalFewCheck", new Boolean(false));
		setArgument("vFinalFew", vFinalFew);
		setArgument("currentCheckLoop", currentCheckLoop);
    }
	
    public ZTM()
    {
    	maxSectors = 30;   
    	startSector = 2;
	}

    

    public void executeScript(Yytoken initialToken)
    {	
		//toOne = new int[maxSectors];
		
		Yytoken t;
		int count = 0;
		boolean flag = true;
		startSector = 1;
		if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
			client.showMessageBox("Start at the main prompt", TWClient.OK);
            setExitStatus(FAILURE);
            return;
        }
		
		helper.setCIMMode(TWHelper.CIMMODE_NORM);
        if ((t = getNextToken()).id != Yytoken.CIM_PROMPT)
        {
            writeResponse("q");
			helper.setCIMMode(TWHelper.CIMMODE_NORM);
	        if ((t = getNextToken()).id != Yytoken.CIM_PROMPT)
	        {
				client.showMessageBox("Please restart script", TWClient.OK);
				setExitStatus(FAILURE);
            	return;
	        }
			
        }
		
		if ((toRemove != null && checkSectors != null) && toRemove.size() != 0)
		{
			int tloc = -1;
			for (int j = 0; j < toRemove.size();j++)
			{				   
				tloc = checkSectors.indexOf(toRemove.elementAt(j));
				if (tloc != -1)
				{
					checkSectors.removeElement(toRemove.elementAt(j));
				}
			}
			toRemove = new Vector();
		}
		//this is to ensure we have at least one warp from sector 1
		//writeResponse("f1\n10\ny");
		while (sixLoops < 7)// 6 loops, for maz 6 warps
		{
			if (start)
			{
				start = false;
				for (int cnt = startSector; cnt <= maxSectors; cnt++)
				{
					Sector checkSec = info.getSector(cnt);
					if (checkSec != null)
					{
						if(checkSec.getVisited() == false)
							checkSectors.addElement(new Integer(cnt));
					}
					else
						checkSectors.addElement(new Integer(cnt));
				}
				writeResponse("f1\n10\ny");
			}
			
			if(currentCheckLoop.size() == 0)
				currentCheckLoop = (Vector) checkSectors.clone();	//Enumeration e = checkSectors.elements();
			while(currentCheckLoop.size() > 0) 	//while (e.hasMoreElements())
			{
				while (count < 10 && currentCheckLoop.size() > 0)
				{
					count++;
					Integer currSec = (Integer) currentCheckLoop.firstElement();
					currentCheckLoop.removeElementAt(0);
					int intSec = currSec.intValue();
					Sector s = info.getSector(intSec);
					if (s == null)
					{
						writeResponse("f" + intSec + "\n1\ny");
					}
					else if (!s.getVisited())
					{//Has adjacent sectors
						Vector warps = s.getWarps(info);
						if (warps != null)
						{
							if(!adjSec(s.number,1))
							{
								Enumeration eW = warps.elements();
								while (eW.hasMoreElements())
								{	
									Sector sec = (Sector) eW.nextElement();
									voidSector(sec.number);
								}
								writeResponse("f" + intSec + "\n1\ny");
								eW = warps.elements();
								while (eW.hasMoreElements())
								{	
									Sector sec = (Sector) eW.nextElement();
									unvoidSector(sec.number);
								}
							} 
							else
							{ 	//sector is next door
								//randomly choose sectors till we
								//get one which isn't next door
								
								Random random = new Random();
								int newMappingSector = random.nextInt(maxSectors);
								while (adjSec(s.number,newMappingSector))
								{
									newMappingSector = random.nextInt(maxSectors);
								}
								
								Enumeration eW = warps.elements();
								while (eW.hasMoreElements())
								{	
									Sector sec = (Sector) eW.nextElement();
									voidSector(sec.number);
								}
								writeResponse("f" + intSec + "\n" + newMappingSector + "\ny");
								eW = warps.elements();
								while (eW.hasMoreElements())
								{	
									Sector sec = (Sector) eW.nextElement();
									unvoidSector(sec.number);
								}
							}
						}
						else
						{//no warps. plot path
							writeResponse("f" + intSec + "\n1\ny");
						}
					}
				
				}
				writeResponse("?");
				count = 0;		
				
				//This is because Of the token that appears when
				//all sectors are voided. Since I can't use CIM tokens
				//i have to skip these!!
				int ignoreSec;
				while (flag)
				{
					t = getNextToken();
					if (t.id == Yytoken.CIM_HACK)
			        {  
			            flag = false;
						//Store here for persistance?
						saveData();
			        }
					else if (t.id == Yytoken.CLEAR_AVOIDS)
					{
						ignoreSec = info.ti.getTempSectorValue();
						toRemove.addElement(new Integer(ignoreSec));
					}
				}
				flag = true;
				if (checkStopped()) 
				{	
					return;
				}
			}				   
			sixLoops++;			
			int loc;
			for (int k = 0; k < toRemove.size();k++)
			{				   
				loc = checkSectors.indexOf(toRemove.elementAt(k));
				if (loc != -1)
				{
					Integer atemp = (Integer) toRemove.elementAt(k);
					Sector satemp = info.getSector(atemp.intValue());
					satemp.setComplete(true);
					checkSectors.removeElement(toRemove.elementAt(k));
				}
			}
			toRemove = new Vector();
		}
		
		if (!toOneDone)
		{
			for (int l = 1; l<=maxSectors; l++)
			{
				Sector ls = info.getSector(l);
				if (ls != null)
				{
				Vector lwarps = ls.getWarps(info);
					if (lwarps != null)
					{
						toOne.put(new Integer(l), new Integer(lwarps.size()));
						//toOne[l] = lwarps.size();
					}
				}
			}	
			toOneDone = true;
			saveData();
		
		}

		int oneCount = 0;
		for (; owy<=maxSectors; owy++)
		{
			Sector ws = info.getSector(owy);
			if (ws != null)
			{
			Vector warps = ws.getWarps(info);
				if (warps != null)
				{
					if (warps.size() ==1)
					{
						Sector tsec = (Sector) warps.elementAt(0);
						writeResponse("f" + tsec.number + "\n" + ws.number +"\n");
						oneCount++;
					}		
					if (oneCount > 10)
					{
						writeResponse("?");
						flag = true;
						while (flag)
						{
							t = getNextToken();
							if (t.id == Yytoken.CIM_HACK)
					        {  
					   			flag = false;//
					        }
							else if (t.id == Yytoken.CLEAR_AVOIDS)
							{
								writeResponse("y");
							}
						}
						oneCount = 0;
						if (checkStopped()) 
						{	
							return;
						}
						saveData();
					}
				}
			}
		}
		saveData();
		//dummy block to test something
		
		
		if (!finalFewCheck)
		{
			finalFewCheck = true;
			System.out.println("generating final few warps");
			for (int ff = 0; ff < maxSectors; ff++)
			{
				Sector tempSecff = info.getSector((ff+1));
				if (tempSecff != null)
				{
					Vector vff = tempSecff.getWarps(info);
					if (vff != null)
					{
						for(int zz = 0; zz < vff.size(); zz++)
						{
							Sector tempff = (Sector) vff.elementAt(zz);
							if(!hasWarp(tempff.number, tempSecff.number))
							{
								vFinalFew.add(("f" + tempff.number + "\n" + tempSecff.number + "\n"));
							}	
						}
					}
				}
			}
		}
		saveData();
		if (vFinalFew.size() > 0)
		{
			int ffCount = 0;
			System.out.println("Generating extra cim");
			boolean ffgo = true;
			while (ffgo)
			{
				if (vFinalFew.size() > 0)
				{	
					String ffString = (String) vFinalFew.elementAt(0);
					if (ffString != null)
					{
						writeResponse(ffString);
						ffCount++;
					}
					vFinalFew.remove(0);
					if (ffCount == 10)
					{
						ffCount = 0;
						writeResponse("?");
						getNextToken(Yytoken.CIM_HACK,10);
					}
				}
				else
					ffgo = false;
			}
		
		}
		saveData();
		
		writeResponse("?");
		getNextToken();
		saveData();
		writeResponse("q");
		getNextToken();
    }   
	
	private boolean adjSec(int isec, int adj)
	{
		Sector sec = info.getSector(isec);
		Vector warps = sec.getWarps(info);
		boolean found = false;
		Enumeration eW = warps.elements();
		while (eW.hasMoreElements())
		{	
			Sector sect = (Sector) eW.nextElement();
			if(sect.number == adj)
				found = true;
		}
		if(isec == adj)
			found = true;
		return found;
	}
	
	
	
	private void voidSector(int sec)
	{
		writeResponse("s"+sec+"\n");
		
	}

	private void unvoidSector(int sec)
	{
		writeResponse("c"+sec+"\n");
		
	}
	public boolean hasWarp(int sec, int nextDoor)
	{
		boolean found = false;
		Sector tempSec = info.getSector(sec);
		if (tempSec != null)
		{
			Vector v = tempSec.getWarps(info);
			if (v != null)
			{	
				for (int i =0; i < v.size(); i++)
				{	
					Sector temp = (Sector) v.elementAt(i);
					if (temp.number == nextDoor)
					{
						found = true;
					}
				}
			}
		}
		return found;
	}
	
	private void saveData()
	{
		setArgument("startSector", new Integer(startSector));
        setArgument("maxSectors", new Integer(maxSectors));
        setArgument("sixLoops", new Integer(sixLoops));
		setArgument("toExplore",toExplore);
		setArgument("checkSectors",checkSectors);
		setArgument("toRemove",toRemove);
		setArgument("start",new Boolean(start));
		setArgument("toOne",toOne);
		setArgument("owy", new Integer(owy));
		setArgument("toOneDone",new Boolean(toOneDone));
		setArgument("finalFewCheck", new Boolean(finalFewCheck));
		setArgument("vFinalFew", vFinalFew);
		setArgument("currentCheckLoop",currentCheckLoop);
	}
	
	TextField  textAmount;
    Panel mainp;
    public Component getDialog()//Remove start sector
    {
        if (mainp != null)
            return mainp;
        									 
        mainp = new Panel(new GridLayout(2,1));
      
       
		Integer tempi;
		Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sectors in the game? "));
		tempi = (Integer) getArgument("maxSectors");
		if(tempi !=null)
	        textAmount = new TextField(tempi.toString(), 6);
    	else
		{	
		
			textAmount = new TextField(info.getUniSize() + "",7);
		}
		p.add(textAmount);    
        mainp.add(p);
		              
		tempi = (Integer) getArgument("sixLoops");
		if(tempi != null)
			sixLoops = tempi.intValue();
		else
			sixLoops = 0;
		toExplore = (Vector) getArgument("toExplore");
		vFinalFew = (Vector) getArgument("vFinalFew");
		checkSectors = (Vector) getArgument("checkSectors");
		toRemove = (Vector) getArgument("toRemove");
		currentCheckLoop = (Vector) getArgument("currentCheckLoop");
		if(currentCheckLoop == null)
			currentCheckLoop = new Vector();
		if (toExplore == null)
		{
			toExplore = new Vector(); // Change 28/5/2001 - After reset of helper ZTM
			checkSectors = new Vector();//					No longer works because this
			toRemove = new Vector();	//					is null.
			checkSectors = new Vector();
			vFinalFew = new Vector();
		}
		
		Boolean bool = (Boolean) getArgument("start");
		if(bool != null)
			start = bool.booleanValue();
		else
			start = true;
		toOne = (Hashtable) getArgument("toOne");
		if(toOne == null)
			toOne = new Hashtable();
		tempi = (Integer) getArgument("owy");
		if(tempi != null)
			owy = tempi.intValue();
		else
			owy = 0;
		
		bool = (Boolean) getArgument("toOneDone");
		if(bool != null)
			toOneDone = bool.booleanValue();
    	else
			toOneDone = false;
	    
		bool = (Boolean) getArgument("finalFewCheck");
		if(bool != null)
			finalFewCheck = bool.booleanValue();
    	else
			finalFewCheck = false;
	
	
		
		mainp.setSize(200,150);
        return mainp;
    }    
    
    public boolean evaluateDialog()
    {
     /*   if (textStart.getText().equals(""))
            startSector = 2;
        else
            startSector = Integer.parseInt(textStart.getText());  
	*/		
		if (textAmount.getText().equals(""))
			maxSectors = 5000;
		else
			maxSectors = Integer.parseInt(textAmount.getText()); 
		
		saveData();
       return true;   
    }
	
}