package TWHelp;

import java.awt.*;
import java.util.Vector;

public class PhotonWatchScript extends TWScript implements TWEventListener
{       
    public static String getName() {return "Photon Watch";}   
    static public String getCategory() {return "Offensive";}         
	public String getHelpString()
    {
        return "One of those infamous photon blockade scripts. Theres a number of ways to use this. You can sit at sector level at the SD or other sector and scan/wait for people to hit fighters/mines/limpets in adjacent sectors. For evils you can sit at the <Stardock> prompt. The other option is to sit at a planet citadel prompt and it will guard adjacent sectors and shoot photons from the citadel (yes you can!). VERY good for base defense. It will auto buy photons if selected.";
    }
	boolean hideOnSD;
	boolean useDensity;
	boolean atCitadel;
	boolean buyPhotons;
	
	String friends[];
	int photons, photonCount, loops;
	Vector defense1, defense2;
	boolean firing;
	int planet, currSec;
	
    public PhotonWatchScript()
    {
		firing = false;
       	useDensity = atCitadel = buyPhotons = false;
		hideOnSD = false;
		defense1 = new Vector();
		photons = 1;
		photonCount = 0;
		planet = -1;
	}

    public void executeScript(Yytoken initialToken)
    {			
		if (initialToken.id != Yytoken.MAIN_PROMPT && initialToken.id != Yytoken.CITADEL_PROMPT && initialToken.id != Yytoken.STARDOCK)
		{
			client.showMessageBox("Start at the main prompt,citadel or stardock.", TWClient.OK);
		    setExitStatus(FAILURE);
		    return;
		}
		Yytoken t;
		if (initialToken.id == Yytoken.MAIN_PROMPT)
		{
			atCitadel = false;
			writeResponse("i");
			t = getNextToken();
		}
		else if(initialToken.id == Yytoken.CITADEL_PROMPT)
		{
			writeResponse("i");
			t = getNextToken();
			atCitadel = true;
			buyPhotons = false;
			useDensity = false;
		}
		else
		{
			atCitadel = false;
			useDensity = false;
			hideOnSD = true;
		}
        
		if (info.ti.getPhotons() == 0)
		{
			client.showMessageBox("Ack! no photons to fire", TWClient.OK);
			return;
		}
		if(!buyPhotons)
			loops = info.ti.getPhotons();
		Sector tesec = info.getCS();
		currSec = tesec.number;
		
		if (useDensity)
		{
			
			if (info.ti.getScanners() == 1)	
			{
				writeResponse("s");
				getNextToken();
				writeResponse("\n");
			}
			else if (info.ti.getScanners() == 2)
			{
				writeResponse("sd");
				getNextToken();
				getNextToken();
				writeResponse("\n");
			}
			Sector cs = info.getCS();
			Vector temp = (Vector)(cs.getWarps(info)).clone();
			for (int i = 0; i <temp.size();i++)
			{
				Sector tsec = (Sector)temp.elementAt(i);
				defense1.addElement(new Integer(tsec.getDensityScan()));
			}	
		}
		
		
		int chkTime = 500;
		int elaTime = 0;
System.out.println("Going into loop");
		while (!checkStopped() && checkLoops())
		{
			 if (elaTime >= chkTime)
			 { 
			 	elaTime = 0;
	        	if (useDensity)
				{
					checkDensity();
					if (!firing)
					{
						scan();
						System.out.println("ch");
						checkDensity();
						
					}
					else
						firing = false;
				}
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
			if(isTarget(sectorHit, (String)t.args.elementAt(0)))
			{	
				launchPhoton(sectorHit);
			}	
		}
		else if (t.id == Yytoken.MINE_ATTACK)
		{
			sectorHit = ((Integer) t.args.elementAt(0)).intValue();			
			if(isTarget(sectorHit,(String)t.args.elementAt(1)))
			{
				
				launchPhoton(sectorHit);
			}
		}
		else if (t.id == Yytoken.LIMPET_ATTACH)
		{
			sectorHit = ((Integer) t.args.elementAt(0)).intValue();
			if(isTarget(sectorHit))
			{
				
				launchPhoton(sectorHit);
			}
		}
	}
	
	private boolean checkLoops()
	{
		if (!buyPhotons)
		{
			if (photonCount >= loops)
			{
				return false;
			}
			else
				return true;
		}
		else
			return true;
	}
	
	private boolean isTarget(int sec)
	{
		if (friends == null || friends.length != 0)
		{
			Sector sector = info.getCS();
			Vector warps = sector.getWarps(info);
			for (int i = 0; i <warps.size(); i++)
			{
				Sector temp = (Sector) warps.elementAt(i);
				if(temp.number == sec)
					return true;		
			}
			return false;
		}
		else
		{
			client.showMessageBox("Can't determine if friend or foe. Clear out friendly list to attack all non corp members", TWClient.OK);
			return false;
		}
	}
	
	private boolean isTarget(int sec, String name)
	{
		if(info.isAlien(name))
			return false;
		Sector sector = info.getCS();
		Vector warps = sector.getWarps(info);
		boolean friend = false;
		for (int i = 0; i <warps.size(); i++)
		{
			Sector temp = (Sector) warps.elementAt(i);
			if (temp.number == sec)
			{
				for (int y = 0; y < friends.length; y++)
				{
					if(friends[y].indexOf(name) != -1)
						friend = true;
				}
				return !friend;		
			}
		}
		return false;
	}

	private void checkDensity()
	{
		defense2 = new Vector();
		Sector tSec = info.getCS();
		Vector v = (Vector)tSec.getWarps(info);
		for (int i = 0; i < v.size(); i++)
		{
			Sector tempSec = (Sector) v.elementAt(i);
			Integer tint = new Integer(tempSec.getDensityScan());
			
			if (!tint.equals(defense1.elementAt(i)))
			{
				launchPhoton(tempSec.number);
			}
			defense2.addElement(tint);
		}
		defense1 = (Vector) defense2.clone();
	}
	

	private void launchPhoton(int sector)
	{	
		photonCount++;
		firing = true;
		if (hideOnSD)
		{
			writeResponse("q");
			getNextToken();
		}
		writeResponse("cpy" + sector + "\nq");
		while (getNextToken().id != Yytoken.PHOTON_SHOT)
		{	//block other tokens since we often get multiple
			// types depending on ftrs/mines in sector
			System.out.println("waiting..");
		}
		getNextToken();
		if (photonCount == photons && buyPhotons)
		{
			doBuyPhotons();	
			photonCount = 0;
		}
		if (hideOnSD)
		{
			writeResponse("ps");
			getNextToken();
			getNextToken();
		}
	}
	
	private void doBuyPhotons()
	{	
		Yytoken t;
		int a[] = new int[1];
		int b[] = new int[1];
		a[0] = 4;
		b[0] = photons;
		//this keeps breakingbecause of extra tokens associated 
		//with the photon firing ("photon wave ended" etc)
		TWScript pb = generateHardwareBuyScript(a,b);
	
		if (info.getCS().equals(info.getSector(info.getSD())))
		{
			if (callScript(pb).id != Yytoken.MAIN_PROMPT )
			{
			    setExitStatus(FAILURE);
			    return;
			}
			if(useDensity)
				writeResponse("\n");
			
			
		}		
		else 
		{
			if (atCitadel)
			{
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
			}
			TWScript move1 = generateMoveScript(info.getSD(), MoveScript.TWARP);
			TWScript move2 = generateMoveScript(currSec, MoveScript.TWARP);
			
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
			if (atCitadel)
			{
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
		}
	}
	
	public void scan()
	{
		if(info.ti.getScanners() == 0)
			return;
		else if(info.ti.getScanners() == 1)	
			writeResponse("s");
		else if (info.ti.getScanners() == 2)
		{
			writeResponse("sd");	
			getNextToken();
		}
		getNextToken();	
	}
	
	
	Checkbox cbScan;
	Checkbox cbBuyPhoton;
	TextField tfPhotons,tfPlanet;
    public Component getDialog()
    {
		Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(2,1));
		
		Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
		cbScan = new Checkbox("Should we use density scan(sector only)?",false);
		p.add(cbScan);
		mainp.add(p);
		
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		cbBuyPhoton = new Checkbox("Should I buy more photons?",false);
		p.add(new Label("How many photons/trip?"));
		tfPhotons = new TextField("1",4);
		p.add(tfPhotons);
		p.add(cbBuyPhoton);
		p.add(new Label("Planet number we are currently on(if applicable)"));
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
		
		if(cbScan.getState())
			useDensity = true;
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
    

     
  

