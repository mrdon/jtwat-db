
package TWHelp;

import java.util.Vector;
import java.awt.*;
import java.util.*;

public class EprobeExplore extends TWScript
{       
    public static String getName() {return "E-Probe Explore";}	
    static public String getCategory() {return "Exploration";}    
	public String getHelpString()
    {
        return "For those who like to live a little longer and don't want to ship explore this is your option. This script will fire e-probes from the stardock exploring for you. It will automatically void sectors to attempt to reach eachs destination and the outcome will be stored to view in the analysis window. Depending on the option it will either shoot to sectors sequentially or to unexplored sectors only. ";
    }
   	int currSec = 0;
	int startSec = 1;
	int probesFired = 0;
	int totalToFire = 1;
	int buyNum = 25;
    boolean useList = false;
	boolean unexploredOnly = true;
	Vector searchDE = new Vector();
	int uniSize = 20000;
	
    public EprobeExplore()
    {
    }
    
	public EprobeExplore(Vector search)
	{	
        useList = true;
		searchDE = search;
        totalToFire = searchDE.size() * 2;
        unexploredOnly = false;
	}
	
    public void executeScript(Yytoken initialToken)
    {
		int result;
		uniSize = info.getUniSize();
		if (uniSize == 0)
			uniSize = 20000;
		String susSectors = "";// Stores results of eprobe
		
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
			client.showMessageBox("Start at command prompt.", TWClient.OK);
            setExitStatus(FAILURE);
            return;
        }
        
		 
		currSec = getUnExSec(startSec);
		

		while ((currSec != -1) && (probesFired < totalToFire))
		{
			
			TWScript ms = generateEprobeScript(currSec);
			probesFired++;
			
	        if (callScript(ms).id != Yytoken.MAIN_PROMPT )
	        {
	            setExitStatus(FAILURE);
	            return;
	        }
			result = ms.getExitStatus();
			if (checkStopped()) 
				return;
			if (result == SUCCESS)
			{
				if(info.ti.getTempSectorValue() == 0)
				{
					logResult(currSec, "E-PROBE EXPLORE: Probe failed to reach this sector\n All routes avoided");	
				}

				currSec = getUnExSec(currSec + 1);
			}
			else if (result == 1101)
			{
				//buy probes return (keep old sector)
				Sector startSector = info.getCS();
                                if (startSector.number == info.getSD())
				{								 
					buyProbes();
					probesFired--;
					if (checkStopped()) 
					return;
				}
				else
					return;
			}
			else if (result == 1102)
			{
				// probe dest.
				if (info.ti.getTempSectorValue() == currSec)
				{
					logResult(currSec, "E-PROBE EXPLORE: Probe Destroyed In This Sector");
					currSec = getUnExSec(currSec + 1);
					
				}
				else
				{
					logResult(info.ti.getTempSectorValue(), "E-PROBE EXPLORE: Probe Destroyed");
					voidSec(info.ti.getTempSectorValue());
				}
				
			}
			else if (result == 1103)
			{
				// store.. next sector!
				currSec = getUnExSec(currSec + 1);
			}
			else if (result == FAILURE)
			{
				return;
			}
			if (checkStopped()) 
				return;
		
		}
    }   

	public void voidSec(int sec)
	{
		//hmm what tokens here not sure we have a comp token?
		helper.handlePauses(false);
        writeResponse("cv" + sec + "\nq");
		getNextToken();
		helper.handlePauses(true);		
	}
	
	public void buyProbes()
	{
		int act[] = {1};
		int amt[] = {buyNum};
	
		TWScript ms = generateHardwareBuyScript(act, amt);
        if (callScript(ms).id != Yytoken.MAIN_PROMPT )
        {
            setExitStatus(FAILURE);
            return;
        }
		
	}
	
	public int getUnExSec()
	{
		return getUnExSec(1);
	}
	
	public int getUnExSec(int start)
	{
		//You've forgotten the START sector!!!
		int found = -1;
  	    
        if (useList)
        {
            if (searchDE.size() == 0)
            {
				return -1;
            }
			else
			{
				Sector temp;
    			try
				{
					temp = (Sector) searchDE.firstElement();
					searchDE.remove(temp); 
				}
				catch(NoSuchElementException nse)
				{
					return -1;
				}
	
    			if (temp == null)
					return -1;
				
			    return (temp.number);	
			}
		}
		else if (unexploredOnly)
		{
			for (int i = start; i < uniSize; i++)
			{
				Sector unTemp = info.getSector(i);
				if (unTemp == null)
				{
					found = i;
					return found;
				}
				else if (unTemp.getVisited() == false)
				{
					found = i;
					return found;
				}
				
			}
		}
		else
			found = start;
			
		return found;
	}
	
	private void logResult(int sector, String result)
	{
			Sector tempSec = info.getSector(sector);
			if(tempSec != null)
				tempSec.appendNote(result);
			else
			{
				Sector tSec = new Sector(sector);
				tSec.appendNote(result);
				info.addSector(tSec);
			}

	}
	
	TextField textStart, textAmount;
	TextField textBuyNum;
	Checkbox explored, unExplored;
    Panel mainp;
	
    public Component getDialog()
    {
        if (mainp != null)
            return mainp;
        
        mainp = new Panel(new GridLayout(11,1));
        mainp.add(new Label("Eprobe Explore"));
        mainp.add(new Label("Sector to start firing probes: "));
        textStart = new TextField("1", 6);
        mainp.add(textStart);    
        mainp.add(new Label("Number of probes to launch: "));
        textAmount = new TextField("25", 4);
        mainp.add(textAmount);    
		CheckboxGroup cgb = new CheckboxGroup();
        explored = new Checkbox("Fire to any sector", cgb,false);
        unExplored = new Checkbox("Fire to unexplored sectors only", cgb, true);
		mainp.add(explored);
		mainp.add(unExplored);
        mainp.add(new Label("Number of e-probes ship can hold: "));
		textBuyNum = new TextField("25",4);
		mainp.add(textBuyNum);
        mainp.setSize(300,250);
        
        return mainp;
    }    
    
    public boolean evaluateDialog()
    {  
        if ((startSec = processInteger(textStart.getText(),"start sector",1)) == -1)
        	return false;
			
		if ((totalToFire = processInteger(textAmount.getText(),"amount to fire")) == -1)
			return false;
		
		if ((buyNum = processInteger(textBuyNum.getText(),"eprobes ship can hold")) == -1)
			return false;
		
	
		if (explored.getState())
		{
			unexploredOnly = false;     
		}
		else
		{
			unexploredOnly = true;
		}
		return true;   
    }
	
	
    
}
