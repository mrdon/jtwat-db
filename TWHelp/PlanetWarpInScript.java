





package TWHelp;

import java.awt.*;
import java.util.Vector;

public class PlanetWarpInScript extends TWScript implements TWEventListener
{       
    public static String getName() {return "Planet Warp In Script";}        
	static public String getCategory() {return "Offensive";} 
	public String getHelpString()
    {
        return "This script will react to people hitting your fighters by warping in the current" +
				" planet into that sector. The idea is that it will either destroy them with the" +
				" Q-Cannon or hold them in its interdictor." +
				" Script runs once then exits.";
    }
	String friends[];
	boolean go;
    public PlanetWarpInScript()
    {
		go = true;
	}

    public void executeScript(Yytoken initialToken)
    {			
		TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
		Vector twTemp = (Vector) opmanager.getOptionValue("FRIENDLIES");
		
		friends = new String[twTemp.size()];
		for (int i = 0; i < twTemp.size(); i++)
		{
			friends[i] = (String)twTemp.elementAt(i);
		}
		
		if (initialToken.id != Yytoken.CITADEL_PROMPT)
		{
			client.showMessageBox("Start at the citadel", TWClient.OK);
		    setExitStatus(FAILURE);
		    return;
		}
		Yytoken t;
		
		int chkTime = 500;
		int elaTime = 0;
		while (!checkStopped() && go)
		{
			 if (elaTime >= chkTime)
			 { 
			 	elaTime = 0;
	        
			 }
			 else
			 {
			 	elaTime = elaTime + 500;
				try
				{
			 		Thread.currentThread().sleep(500);
				}	
			 	catch(InterruptedException ie)
				{
					;
				}
			 }
		}
	}
	
	public synchronized void handleTWEvent(Yytoken t)
    {
		int sectorHit;
		if (t.id == Yytoken.REPORT_SECTOR)
		{
			sectorHit = ((Integer) t.args.elementAt(1)).intValue();
			if(isTarget((String)t.args.elementAt(0)))
			{	
				writeResponse("p" + sectorHit + "\ny");
				go = false;
			}	
		}
	}
	
	
	private boolean isTarget(String name)
	{
		boolean friend = false;
		if (info.isAlien(name) == false)
		{
			for (int y = 0; y < friends.length; y++)
			{
				if(friends[y].indexOf(name) != -1)
					friend = true;
			}
		}
		else
			friend = true;
		return !friend;		

	}

	
}    
    

     
  

