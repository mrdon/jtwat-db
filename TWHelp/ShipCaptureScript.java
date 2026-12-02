package TWHelp;

import java.util.Vector;
import java.awt.*;

public class ShipCaptureScript extends TWScript
{    
//not allships are defined in the ship examine!!
//need to add those still.. i.e. aliens with odd ships.
//assume 1:1 odds? user defined?
	int orderNum;
	String targetName;
	String targetShipType;
	Vector traderTargets;
	Vector shipTargets;
	String friends[];
	
	boolean ship;
	boolean all;
	
    public ShipCaptureScript()
    {
		targetShipType = null;
		ship = false;
		all = false;
    	traderTargets = new Vector();
		shipTargets = new Vector();
	}
    public static String getName() {return "ShipCaptureScript";}    

    static public String getCategory() {return "Offensive";}         
	public String getHelpString()
    {
        return "This script will attempt to capture ships in minimum number off shots. It will take into account ship odds and does require you to have done the shipscan";
    }
    public void executeScript(Yytoken initialToken)
    {
	
		//check shiptypes are defined!
		if (info.ti.getShipType() == -1)
		{
			writeResponse("x");
			if (getNextToken().id != Yytoken.MAIN_PROMPT)
			{	
				writeResponse("\n");	
				getNextToken();
			}
		}
		
		if (!all)
		{
			if(targetShipType != null)
				captureShip(targetName, targetShipType);
			else
				captureTrader(targetName);
		}
		else
		{
			while (getTargets() > 0 && !checkStopped())
			{
				//KILL KILL
				if (traderTargets.size() != 0)
				{
					Vector t = (Vector)traderTargets.elementAt(0);
					captureTrader((String)t.elementAt(0));
				}
				else if (shipTargets.size() != 0)
				{
					Vector t = (Vector)shipTargets.elementAt(0);
					ShipType tempST = (ShipType) t.elementAt(2);
					captureShip((String)t.elementAt(0),tempST.className);
				}
				else
					System.out.println("Something not right");
			}
		}
    }
	
	
	
	private void captureShip(String shipOwner, String targetShipType)
	{	//This will capture first ship by this owner :(
		Yytoken t;
		System.out.println(shipOwner + " is the target");		
		boolean go = true;
		
		while (go && !checkStopped())// keeps going when destoryed when a trader off similiar name in sector
		{
			int theirFtrs = 0;
			int playerFtrs = info.ti.getFighters();
			int order;
			boolean found = false;
			
			ShipType playerShip = info.getShipType(info.ti.getShipType());
			ShipType enemyShip = new ShipType();
			
			writeResponse("\n");
			t = getNextToken();
			
			Vector s = info.getShipsPresent();
			for (int i = 0; i < s.size(); i++)
			{
				Vector v = (Vector)s.elementAt(i);
				String n = (String)v.elementAt(0);
				ShipType tempST = (ShipType) v.elementAt(2);
				String ts = tempST.className;
				
				if (n.indexOf(shipOwner) != -1 && ts.indexOf(targetShipType) != -1)
				{
					Integer testInt = (Integer) v.elementAt(1);
					theirFtrs = testInt.intValue();
					found = true;
					order = i;
					enemyShip = (ShipType) v.elementAt(2);
				}			
			}
			
			if (found)
			{

				Integer tInt = new Integer(theirFtrs);
				float result = (enemyShip.defense * tInt.floatValue())/playerShip.offense;
				
				Float res = new Float(result);
				int ftrsNeeded = res.intValue() / 2;
				if(ftrsNeeded == 0)
					ftrsNeeded = 1;
				if (ftrsNeeded > playerFtrs)
				{
					return;
				}
				
				boolean useMaxFtrs = false;
				if (ftrsNeeded > playerShip.fightersPerAttack)
				{
					ftrsNeeded = playerShip.fightersPerAttack;
				}
				
				TWScript diieeee = generateShipAttackScript(shipOwner,ftrsNeeded,false,playerShip,enemyShip);
				callScript(diieeee);
				if (diieeee.getExitStatus() == 4)//destroyed
				{
					go = false;
				
				}
				else if (diieeee.getExitStatus() == 5)
				{
					go = false;
				
				}
				else if (diieeee.getExitStatus() == 3)
				{
					System.out.println("here");	
				}
				else if (diieeee.getExitStatus() == 1)
				{
					go = false;
				}
			}
			else
				go = false;
		}
	}
	
	
	private void captureTrader(String traderName)
	{
		Yytoken t;
		
		boolean go = true;
		System.out.println("the target is " + traderName);
		
		while (go && !checkStopped())
		{
			int theirFtrs = 0;
			int playerFtrs = info.ti.getFighters();
			int order;
			boolean found = false;
			ShipType playerShip = info.getShipType(info.ti.getShipType());
			ShipType enemyShip = new ShipType();
			writeResponse("\n");
			t = getNextToken();
			//Generate vector off current aliens/players in sector
			Vector s = (Vector)info.getPlayersPresent().clone();
			Vector a = (Vector)info.getAliensPresent().clone();
			for (int i = 0; i < a.size(); i++)
			{
				Vector v = (Vector)a.elementAt(i);
				s.add(v);
			}
			
			for (int i = 0; i < s.size(); i++)
			{
				Vector v = (Vector)s.elementAt(i);
				String n = (String)v.elementAt(0);
				if (n.indexOf(traderName) != -1)
				{
					Integer testInt = (Integer) v.elementAt(1);
					theirFtrs = testInt.intValue();
					System.out.println(theirFtrs);
					found = true;
					order = i;
					enemyShip = (ShipType) v.elementAt(2);
				}			
			}
			
			if (found)
			{	
				
				Integer tInt = new Integer(theirFtrs);
				
				float result = (enemyShip.defense * tInt.floatValue())/playerShip.offense;
				
				Float res = new Float(result);
				int ftrsNeeded = res.intValue();
				if(ftrsNeeded == 0)
					ftrsNeeded = 1;
				if (ftrsNeeded > playerFtrs)
				{
					return;
				}
				
				boolean useMaxFtrs = false;
				if (ftrsNeeded > playerShip.fightersPerAttack)
				{
					ftrsNeeded = playerShip.fightersPerAttack;
				}
				
				TWScript diieeee = generateShipAttackScript(traderName,ftrsNeeded,true,playerShip, enemyShip);
				callScript(diieeee);
				if (diieeee.getExitStatus() == 4)//destroyed
				{
					go = false;
				
				}
				else if (diieeee.getExitStatus() == 5)
				{
					go = false;
				
				}
				else if (diieeee.getExitStatus() == 3)
				{
					
				}
				else if (diieeee.getExitStatus() == 1)
				{
					go = false;
				}
			}
			else
				go = false;
		}
	}


	public int getTargets()
	{
		traderTargets = new Vector();
		shipTargets = new Vector();
		
		TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
		Vector twTemp = (Vector) opmanager.getOptionValue("FRIENDLIES");
		//friends = twTemp.getChoices();
		friends = new String[twTemp.size() + 1];
		for (int i = 0; i < twTemp.size(); i++)
		{
			friends[i] = (String)twTemp.elementAt(i);
		}
		friends[twTemp.size()] = info.ti.name;
		
		Vector s = info.getShipsPresent();
		Vector p = info.getPlayersPresent();
		Vector a = info.getAliensPresent();
		for (int i = 0; i < a.size(); i++)
		{
			traderTargets.add(a.elementAt(i));
		}	
		
		
		for (int i = 0; i < p.size(); i++)
		{
			Vector v = (Vector)p.elementAt(i);
			if (v.size() == 4 && info.ti.getOnCorp())
			{
				Integer iTemp = (Integer) v.elementAt(3);
				if (info.ti.getCorpNum() != iTemp.intValue())
				{
					System.out.println("corpy found");
					traderTargets.add(v.clone());
				}
			}
			else
			{
				String name = (String) v.elementAt(0);
				for (int y = 0; y < (twTemp.size() + 1); y++)
				{
					String chkName = friends[y];
					if (!(name.indexOf(chkName) == 0 && name.length() == chkName.length()))
					{
						System.out.println("found enemy ship by name");
						traderTargets.add(v.clone());
					}
				}
			}
		}
		
		for (int i = 0; i < s.size(); i++)
		{
			Vector v = (Vector)s.elementAt(i);
			if (v.size() == 5 && info.ti.getOnCorp())
			{
				Integer iTemp = (Integer) v.elementAt(4);
				if (info.ti.getCorpNum() != iTemp.intValue())
				{
					System.out.println("non corp ship found");
					shipTargets.add(v.clone());
				}
			}
			else
			{
				String name = (String) v.elementAt(0);
				for (int y = 0; y < (twTemp.size() + 1); y++)
				{
					String chkName = friends[y];
					if (!(name.indexOf(chkName) == 0 && name.length() == chkName.length()))
					{
						System.out.println("found enemy ship by name");
						shipTargets.add(v.clone());
					}
				}
			}
		}
		
		return shipTargets.size() + traderTargets.size();
	}

	List ships;
 	Checkbox cb;
    public Component getDialog()
    {
        Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(5,1));
		ships = new List(4,false);
       	
		Vector s = info.getShipsPresent();
		Vector p = info.getPlayersPresent();
		Vector a = info.getAliensPresent();
		Vector f = info.getFedsPresent();
		
		if (f != null && f.size() != 0)
		{
			for (int i = 0; i < f.size(); i++)
			{
				Vector t = (Vector) f.elementAt(i);
				ships.add((String)t.elementAt(0));
			}
		}
		
		if (a != null && a.size() != 0)
		{
			for (int i = 0; i < a.size(); i++)
			{
				Vector t = (Vector) a.elementAt(i);
				ships.add((String)t.elementAt(0));
			}
		}
		
		if (s != null && s.size() != 0)
		{
			for (int i = 0; i < s.size(); i++)
			{
				Vector t = (Vector) s.elementAt(i);
				ShipType tempST = (ShipType)t.elementAt(2);
				ships.add(tempST.className + " owned by " + (String)t.elementAt(0));
			}
		}
		if (p != null && p.size() != 0)
		{
			for (int i = 0; i < p.size(); i++)
			{
				Vector t = (Vector) p.elementAt(i);
				ships.add((String)t.elementAt(0));
			}
		}
		mainp.add(new Label("Pick a ship to capture"));
		mainp.add(ships);	
		mainp.add(new Label("Or"));
		cb = new Checkbox("Should I capture all enemy ships? (outside off corp/friendlist)", false);
		mainp.add(cb);
        return mainp;
    }

    public boolean evaluateDialog()
    {    
		all = cb.getState();
		if (!all)
		{
			orderNum = ships.getSelectedIndex();
			if(orderNum == -1)
				return false;
			targetName = ships.getSelectedItem();
			int loc = -1;
			if ((loc = targetName.indexOf(" owned by ")) != -1)
			{
				targetShipType = targetName.substring(0,loc);
				targetName = targetName.substring(loc+10);
	
				System.out.println(":" + targetShipType + ":" + targetName + ":");
				ship = true;
			}
		}		
        return true;
    }


}
