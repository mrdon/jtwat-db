

//add remove ftrs from info.ti.ftrlist based 
//on destruction.
//what does the sector ftr count include?
//

package TWHelp;

import java.awt.*;
import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;

public class PhotonPlanetScript extends TWScript implements TWEventListener
{       
    public static String getName() {return "Planet T-warp/Photon";}      
    static public String getCategory() {return "Offensive";}      
	public String getHelpString()
    {
        return "This script will react to ftr/limpet/mine messages and warp in a planet next door and photon that sector. OF course you will need a fighter next door";
    }
	
	String friends[];
	int photons;
	int planet, currSec;
	boolean buyPhotons;
	boolean ignoreEvent = false;
	Hashtable targets;
	
    public PhotonPlanetScript()
    {
       	buyPhotons = false;
		photons = 1;
		planet = -1;
	}

    public void executeScript(Yytoken initialToken)
    {		
		
		
		if (initialToken.id != Yytoken.CITADEL_PROMPT)
		{
			client.showMessageBox("Start at the citadel", TWClient.OK);
		    setExitStatus(FAILURE);
		    return;
		}
		
		createTargets();
		client.showMessageBox("Have you updated the database and deployed ftrs? *critical*", TWClient.OK);
		
		Yytoken t;
		
		if(initialToken.id == Yytoken.CITADEL_PROMPT)
		{
			writeResponse("i");
			t = getNextToken();
		}
	
		if (info.ti.getPhotons() == 0)
		{
			client.showMessageBox("Ack! no photons to fire", TWClient.OK);
			return;
		}
		
		int shotsToFire = info.ti.getPhotons();
		
			
		Sector tesec = info.getCS();
		currSec = tesec.number;
		
		int elaTime = 0;
		int chkTime = 1000;
		
		while (!checkStopped())
		{	
			
				//just snooze while the event manager does the real work
			//NOt sure if we need to snooze..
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
		int adjsec;
		if(ignoreEvent)
			return;
		if (t.id == Yytoken.REPORT_SECTOR)
		{
			sectorHit = ((Integer) t.args.elementAt(1)).intValue();
			if(isTarget((String)t.args.elementAt(0)))
			{
				ignoreEvent = true;
				if ((adjsec = getLaunchSector(sectorHit)) != -1)
				{
					if (adjsec == currSec)
					{
						launchPhoton(sectorHit);
					}
					else 
						movePlanetnLaunch(adjsec, sectorHit);
				}
			}	//has to do EVERYTHING in here.. incuding moving back
		}
		else if (t.id == Yytoken.MINE_ATTACK)
		{
			sectorHit = ((Integer) t.args.elementAt(0)).intValue();			
			if ((adjsec = getLaunchSector(sectorHit)) != -1)
			{
				ignoreEvent = true;
				if (adjsec == currSec)
				{
					launchPhoton(sectorHit);
				}
				else 
					movePlanetnLaunch(adjsec, sectorHit);
			
			}
		}
		else if (t.id == Yytoken.LIMPET_ATTACH)
		{
			sectorHit = ((Integer) t.args.elementAt(0)).intValue();
			if ((adjsec = getLaunchSector(sectorHit)) != -1)
			{
				ignoreEvent = true;
				if (adjsec == currSec)
				{
					launchPhoton(sectorHit);
				}
				else 
					movePlanetnLaunch(adjsec, sectorHit);
			}
		}
		postFiring();
		ignoreEvent = false;
	}
	
	public void createTargets()
	{
		targets = new Hashtable();
		Hashtable ftrs = (Hashtable) info.ti.getAllDeployedFtrs();
		Enumeration e = info.getAllSectors();
		while (e.hasMoreElements())
		{
			Sector s = (Sector)e.nextElement();
			if (s != null)//get valid sector
			{
				Integer iInt = (Integer) ftrs.get(new Integer(s.number));
				if (iInt != null) //has a ftr
				{
					Vector v = s.getWarps();
					if (v != null)
					{	//loop thru adjacent sectors looking for targets
						for (int i = 0; i < v.size(); i++)
						{
							Sector a = (Sector)v.elementAt(i);
							if (a != null)
							{
								Integer fInt = (Integer) ftrs.get(new Integer(a.number));
								if (fInt != null)
								{ // we have a target
									int t[] = {a.number, s.number};//target, launchfrom
									targets.put(new Integer(a.number), t);
								}// this is called NESTING <grin>
							}
						}
					}
				}
			}
		}
	}
	
	public int getLaunchSector(int sector)
	{
		Integer tSec = new Integer(sector);
		int t[] = (int[])targets.get(tSec);
		if (t != null)
		{
			return t[1];
		}
		return -1;
	}
		
	
	private boolean isTarget(String name)
	{
		if(info.isAlien(name))
			return false;
		boolean friend = false;
		for (int y = 0; y < friends.length; y++)
		{
			if(friends[y].indexOf(name) != -1)
				friend = true;
		}
		return !friend;
	}
		
	
	
	private void movePlanetnLaunch(int dest, int sector)
	{
		boolean success = false;
		Yytoken t;
		
		writeResponse("p" + dest + "\ny");
		writeResponse("cpy" + sector + "\nq");
		
		t = getNextToken();
		t = getNextToken();
		if (t.id == Yytoken.CITADEL_PROMPT)
		{	//no ftr there
			success = false;
		}
		else if(t.id == Yytoken.ENGAGE_TRANSWARP_CONFIRM)
		{
			t = getNextToken();
			success = true;
		}
		
		boolean firing = true;
		int count = 0;
		while (firing)
		{
			System.out.println("firing..");
			t = getNextToken();
			if (t.id == Yytoken.PHOTON_SHOT)
				firing = false;
			else if (t.id == Yytoken.PHOTON_PROMPT)
			{
				count++;
				if (count == 2)
				{
					firing = false;//photon never fired
					
				}
			}
			else		
				System.out.println("waiting..");
		}
		getNextToken();
		info.ti.setPhotons(info.ti.getPhotons() -1);
		if (success)
		{
			writeResponse("p" + currSec + "\ny");
			t = getNextToken();
			t = getNextToken();
			if(t.id == Yytoken.ENGAGE_TRANSWARP_CONFIRM)
			{
				t = getNextToken();
			}
		}
	}
	
	private void launchPhoton(int sector)
	{	
		System.out.println("HERE?");
		writeResponse("cpy" + sector + "\nq");
		while (getNextToken().id != Yytoken.PHOTON_SHOT)
		{	//block other tokens since we often get multiple
			// types depending on ftrs/mines in sector
			System.out.println("waiting..");
		}
		getNextToken();
		info.ti.setPhotons(info.ti.getPhotons() -1);
		
	}
	
	private void postFiring()
	{
		if (info.ti.getPhotons() == 0 && buyPhotons == true)
		{
			doBuyPhotons();
		}
		helper.doUpdate();
	}
	
	private void doBuyPhotons()
	{	//Possiable will buy more photons in the future?
		Yytoken t;
		int a[] = new int[1];
		int b[] = new int[1];
		a[0] = 4;
		b[0] = photons;
		//this keeps breakingbecause of extra tokens associated 
		//with the photon firing ("photon wave ended" etc)
		TWScript pb = generateHardwareBuyScript(a,b);
	
		writeResponse("q");
		if (getNextToken().id != Yytoken.PLANET_PROMPT)
		{
		    setExitStatus(FAILURE);
		    return;
		}
		writeResponse("q");
		if (getNextToken().id != Yytoken.MAIN_PROMPT)
		{
		    setExitStatus(FAILURE);
		    return;
		}
		
		
		TWScript fuel = TWScript.generatePlanetActionScript(planet);
		((PlanetActionScript)fuel).getMaxProduct(0);
		
		TWScript move1 = generateMoveScript(info.getSD(), MoveScript.TWARP);
		TWScript move2 = generateMoveScript(currSec, MoveScript.TWARP);
		
		if (callScript(fuel).id != Yytoken.MAIN_PROMPT )
		{
		    setExitStatus(FAILURE);
		    return;
		}
			
		if (callScript(move1).id != Yytoken.MAIN_PROMPT )
		{
		    setExitStatus(FAILURE);
		    return;
		}
		if (callScript(pb).id != Yytoken.MAIN_PROMPT )
		{
		    setExitStatus(FAILURE);
		    return;
		}
		
		if (callScript(move2).id != Yytoken.MAIN_PROMPT )
		{
		    setExitStatus(FAILURE);
		    return;
		}
		
		writeResponse("l");
		t = getNextToken();
		if (t.id == Yytoken.LAND_PROMPT)  
        {
            writeResponse( planet + "\n");
            t = getNextToken();            
            if (t.id != Yytoken.PLANET_PROMPT)
            {
                writeResponse("Q\n");
                setExitStatus(FAILURE);            
                return;
            }           
        }
        else if (t.id != Yytoken.PLANET_PROMPT)
        {
            setExitStatus(FAILURE);            
            return;
        }
		writeResponse("c");
		if (getNextToken().id != Yytoken.CITADEL_PROMPT)
		{
		    setExitStatus(FAILURE);
		    return;
		}
		
	
	}
	
	
	

	Checkbox cbBuyPhoton;
	TextField tfPhotons,tfPlanet;
    public Component getDialog()
    {
		Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(2,1));
		
		Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
		cbBuyPhoton = new Checkbox("Should I buy more photons(T-Warp)?",false);
		p.add(new Label("How many photons/trip?"));
		tfPhotons = new TextField("1",4);
		p.add(tfPhotons);
		p.add(cbBuyPhoton);
		p.add(new Label("Planet number we are currently on"));
		tfPlanet = new TextField("0",4);
		p.add(tfPlanet);
		mainp.add(p);
		
		mainp.setSize(300,250);
		
        return mainp;
    }

    public boolean evaluateDialog()
    {    
		if ((photons = processInteger(tfPhotons.getText(),"photons")) == -1)
			return false;
		
		if ((planet = processInteger(tfPlanet.getText(),"planet")) == -1)
			return false;
		
		if(cbBuyPhoton.getState())
			buyPhotons = true;	
		
		TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
		Vector twTemp = (Vector) opmanager.getOptionValue("FRIENDLIES");
		//friends = twTemp.getChoices();
		friends = new String[twTemp.size()];
		for (int i = 0; i < twTemp.size(); i++)
		{
			friends[i] = (String)twTemp.elementAt(i);
		}
		return true;
    }

	
}    
    

     
  

