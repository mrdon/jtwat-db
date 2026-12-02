package TWHelp;

// Make it do a sys.out off settings for debugging

import java.util.Vector;
import java.awt.*;
import java.awt.event.*;

public class ColonizeScript extends TWScript implements ActionListener
{       
    public static String getName() {return "Colonize";}
    static public String getCategory() {return "Planet";}    
	public String getHelpString()
    {
        return "Takes colonists from terra and places them on the planet # that you input, and doing the work that you choose(Fuel, organics or equip). If you have a ship with transwarp you can click on twarp. The script will take fuel ore from the planet your colonizing for the trip. You can also use planet teleporter for more turn efficency. The script can alse be set to wait at terra for more colonists which is ideal for competitive games.";
    }
	boolean first = true;
	boolean firstBuy = true;
    int planet, product, thisSector;
	
	int fuelTo, fuelFrom;
	
    boolean twarpTo, twarpFrom; 
	boolean teleport;
	int teleportPlanet;
	boolean doHop;
    boolean warpTo, warpFrom;
	boolean twarpHop, teleportHop;
	int hopSector;
	
	boolean useFuelPlanet;
	int fuelPlanet;
	boolean buyFuelFromPort;
	boolean dontDump = false;
	boolean bat;

	SuperMoveScript sms1, sms2;

    public ColonizeScript()
    {
        planet = -1;
        product = -1;
    }        
    
    public void executeScript(Yytoken initialToken)
    {
        
        int colonists_left;        
        Yytoken t;
        int fuelAmount;
    	
		int colonistsCheck = 0;
	
        if (planet == -1)
            return;           
    
        thisSector = info.getCS().number;
        TWScript pa;
		pa = TWScript.generatePlanetActionScript(planet);
		((PlanetActionScript)pa).dropMaxColonists(product);
		
		TWScript pa2 = TWScript.generatePlanetActionScript(planet);//fuel
		
		
		TWScript init = new PlanetActionScript(planet);
		
		TWScript m1 = TWScript.generateMoveScript(1);
		
		if (teleport)
		{	
			if (teleportHop && doHop)
				m1 = TWScript.generatePlanetTeleportScript(teleportPlanet,hopSector);
			else
				m1 = TWScript.generatePlanetTeleportScript(teleportPlanet,1);
		}
		else if (twarpHop)
			m1 = TWScript.generateMoveScript(hopSector, MoveScript.TWARP);
		else if(twarpTo)
			m1 = TWScript.generateMoveScript(1, MoveScript.TWARP);
		else if(warpTo)
			m1 = TWScript.generateMoveScript(1);
		
		TWScript m2;
		if(twarpFrom)
			m2 = TWScript.generateMoveScript(info.getCS().number, MoveScript.TWARP);   
		else
			m2 = TWScript.generateMoveScript(info.getCS().number);   
		
		TWScript m3 = TWScript.generateMoveScript(1);
		System.out.println(bat);
        TWScript col = TWScript.generateColonistsFromTerraScript(bat);
        TWScript testmove = null, testmove2;
        
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

     
		((PlanetActionScript)init).dropEverything();
		
        int buyFuel = 0;
		boolean noOre = false;

		
        if (twarpTo || twarpFrom || twarpHop)
        {
			if (twarpHop)
	            testmove = generateMoveScript(hopSector, MoveScript.TWARP_TEST);            
	      	else
	      		testmove = generateMoveScript(1, MoveScript.TWARP_TEST);            
				
            if (callScript(testmove).id != Yytoken.MAIN_PROMPT || testmove.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }
			
			fuelAmount = ((MoveScript) testmove).hopsAway() * 3;
            
			if (useFuelPlanet)
			{
				
	            pa = TWScript.generatePlanetActionScript(planet);
				((PlanetActionScript)pa).dropMaxColonists(product);
			
				int f;

				if(teleport)
					f = fuelAmount;
				else if(twarpTo && twarpFrom)
					f = fuelAmount * 2;	
				else if(twarpHop && twarpFrom)
					f = fuelAmount * 2;
				else	
	            	f = fuelAmount;
					
	            

	            pa2 = TWScript.generatePlanetActionScript(fuelPlanet);
				((PlanetActionScript)pa2).setProduct(0,f+30);
			
				//((PlanetActionScript)init).setProduct(0,f+30);
			}
			else if (buyFuelFromPort)
			{
				
				if(teleport)
					buyFuel = fuelAmount;
				else if(twarpTo && twarpFrom)
					buyFuel = fuelAmount * 2;	
				else if(twarpHop && twarpFrom)
					buyFuel = fuelAmount * 2;
				else	
	            	buyFuel = fuelAmount;
					
			
	            pa = TWScript.generatePlanetActionScript(planet);
				((PlanetActionScript)pa).dropMaxColonists(product);
				//((PlanetActionScript)init).setProduct( 0, -(info.ti.getHolds() - (buyFuel - 30)) );
	            
				pa2 = TWScript.generatePlanetActionScript(planet);
				((PlanetActionScript)pa2).setProduct(product,-(info.ti.getHolds() - (buyFuel + 30)));
				System.out.println(-(info.ti.getHolds() - (buyFuel + 30)));
				
			}
			else
			{           
	            
				int f;
				if(teleport)
					f = fuelAmount;
				else if(twarpTo && twarpFrom)
					f = fuelAmount * 2;	
				else if(twarpHop && twarpFrom)
					f = fuelAmount * 2;
				else	
	            	f = fuelAmount;
			
	            pa = TWScript.generatePlanetActionScript(planet);
				((PlanetActionScript)pa).dropMaxColonists(product);
				((PlanetActionScript)pa).setProduct(0,f+30);
				
				//((PlanetActionScript)init).setProduct(0,f+30);
			}
        }
        else
		{
			useFuelPlanet = false;
			noOre = true;
			pa = new PlanetActionScript(planet);
			init = new PlanetActionScript(planet);
			
			((PlanetActionScript)init).dropEverything();
			((PlanetActionScript)pa).dropMaxColonists(product);
		}

		//aim at fuel planet
		
		if(useFuelPlanet)
		{
			if (callScript(init).id != Yytoken.MAIN_PROMPT || init.getExitStatus() != SUCCESS)
		     {
		         setExitStatus(FAILURE);
		         return;
		     } 
			 if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa2.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }
			((PlanetActionScript)pa2).setProduct(0,( ((PlanetActionScript)pa2).getProduct(0) - 30));
		}
		else if (buyFuelFromPort)
		{
			 if (callScript(init).id != Yytoken.MAIN_PROMPT || init.getExitStatus() != SUCCESS)
		     {
			 	System.out.println("err");
		         setExitStatus(FAILURE);
		         return;
		     }
			 System.out.println("ere ere");
			 if (!buyFuelPort(buyFuel))	
		     {
			 	setExitStatus(FAILURE);
				return;
		     }
			 if (!dontDump)
			 {
				 if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa2.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
			 }            
		}
		else if (noOre)
		{
			if (callScript(init).id != Yytoken.MAIN_PROMPT || init.getExitStatus() != SUCCESS)
		     {
		         setExitStatus(FAILURE);
		         return;
		     } 
		}
		else
		{
		     if (callScript(init).id != Yytoken.MAIN_PROMPT || init.getExitStatus() != SUCCESS)
		     {
		         setExitStatus(FAILURE);
		         return;
		     }         
			 if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }   
		}
		
		
        while (!checkStopped() && col.getExitStatus() == SUCCESS)
        {                 
            if (!doHop)
			{
				if (callScript(m1).id != Yytoken.MAIN_PROMPT || m1.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
			}
			else
			{
				if (callScript(m1).id != Yytoken.MAIN_PROMPT || m1.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
				if (callScript(m3).id != Yytoken.MAIN_PROMPT || m1.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
			}

            if (checkStopped() || callScript(col).id != Yytoken.MAIN_PROMPT || col.getExitStatus() == FAILURE)
            {
                setExitStatus(FAILURE);
                return;
            }                                     
			
            int fa = 0;
            if ((twarpTo || twarpFrom || twarpHop) && first)
            {	
				
                testmove2 = generateMoveScript(thisSector, MoveScript.TWARP_TEST);            
                if (checkStopped() || callScript(testmove2).id != Yytoken.MAIN_PROMPT || testmove.getExitStatus() == FAILURE)
                {
                    setExitStatus(FAILURE);
                    return;
                }
                
                //if (((MoveScript) testmove).hopsAway() != ((MoveScript) testmove2).hopsAway())
                
					
				if(teleport)
					fa = ((MoveScript) testmove2).hopsAway() * 3;
				else if(twarpTo && twarpFrom)
					fa = ((MoveScript) testmove).hopsAway() * 3 + ((MoveScript) testmove2).hopsAway() * 3;	
				else if(twarpHop && twarpFrom)
					fa =((MoveScript) testmove).hopsAway() * 3 + ((MoveScript) testmove2).hopsAway() * 3;
				else if(twarpTo || twarpHop)
					fa = ((MoveScript) testmove).hopsAway() * 3;
                else 
					fa = ((MoveScript) testmove2).hopsAway() * 3;
				
				System.out.println("fuel needed" + fa);
			
			}
                
                
            
            if (checkStopped() || callScript(m2).id != Yytoken.MAIN_PROMPT || m2.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }
 		

            if ((twarpTo || twarpFrom || twarpHop) && first)
            {
				
				if (useFuelPlanet)
				{
					pa2 = TWScript.generatePlanetActionScript(fuelPlanet);
					((PlanetActionScript)pa2).setProduct(0,fa);
					init = new PlanetActionScript(fuelPlanet);					
					((PlanetActionScript)init).dropEverything();
				   	((PlanetActionScript)init).setProduct(0,fa - info.ti.getHoldContents(0));
					
					if (callScript(init).id != Yytoken.MAIN_PROMPT || init.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                } 
				}
				else if (buyFuelFromPort)
				{
					//dump colos
					
					System.out.println("ere");
					buyFuel = fa;
					fa = -(info.ti.getHolds() - buyFuel);
		            pa2 = TWScript.generatePlanetActionScript(planet);	
					((PlanetActionScript)pa2).setProduct(0,-(info.ti.getHolds() - buyFuel));
					
					if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                }
					
					if (dontDump)
					{
						if (callScript(generateJettisonScript()).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
		                {
		                    setExitStatus(FAILURE);
		                    return;
		                }
					}
					
					if (!buyFuelPort(buyFuel))
				     {
					 	setExitStatus(FAILURE);
						return;
				     }
					if (!dontDump)
			 		{
						if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
		                {
		                    setExitStatus(FAILURE);
		                    return;
		                }
			 		}
				}
				else
				{

					
					init = new PlanetActionScript( ((PlanetActionScript)init).getPlanet() );
					((PlanetActionScript)init).dropMaxColonists(product);
					int tore = info.ti.getHoldContents(0);
					((PlanetActionScript)init).setProduct(0,fa-tore);
	                
					if (callScript(init).id != Yytoken.MAIN_PROMPT || init.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                } 
				
					/*pa = new PlanetActionScript(planet);
					//((PlanetActionScript)pa).dropMaxColonists(product);
					((PlanetActionScript)pa).setProduct(0,fa);
					if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                } */   
					pa = new PlanetActionScript(planet);
					((PlanetActionScript)pa).dropMaxColonists(product);
					((PlanetActionScript)pa).setProduct(0,fa);      

				}
				first = false;
            }
            else
            {
				
				if (useFuelPlanet)
				{
					if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                } 
					if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                } 
				}	
				else if (buyFuelFromPort)
				{
					if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                }
					
					if (!buyFuelPort(buyFuel))
		     		{
					 	setExitStatus(FAILURE);
						return;
				     }	
					if (!dontDump)
					{
						if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
		                {
		                    setExitStatus(FAILURE);
		                    return;
		                }
					}
				}
				else if (noOre)
				{
					if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
				     {
				         setExitStatus(FAILURE);
				         return;
				     } 
				}
				else
				{
	                if (callScript(pa).id != Yytoken.MAIN_PROMPT || pa.getExitStatus() != SUCCESS)
	                {
	                    setExitStatus(FAILURE);
	                    return;
	                }            
				}
			}
			
			Planet checkPlanet = info.getPlanet(planet);
			if (checkPlanet != null)
			{
				System.out.println("colo's " + colonistsCheck + " " + checkPlanet.getColonistAmount(product));
				
			 	if (checkPlanet.getColonistAmount(product) <= colonistsCheck && colonistsCheck != 0)
				{
					;//return;
				}
				else
				{
					colonistsCheck = checkPlanet.getColonistAmount(product);
				}
			}
        }
    }

	public boolean buyFuelPort( int amount)
	{
		System.out.println("in buy fuel");
		boolean result = false;
		int fuelLeft = 0;
		Port thisPort = info.getPort(info.getCS().number);
		if(thisPort.getTransactionType(0) != 1)
			return false;
		fuelLeft = thisPort.getProductAmount(0);
		System.out.println("ore left " + fuelLeft);
		if (fuelLeft < amount)
		{
			int up = ((info.ti.getHolds())+10)/10;
			if (callScript(generateUpgradePortScript(0,up)).id != Yytoken.MAIN_PROMPT )
	        {
	             setExitStatus(FAILURE);
	             return false;
	        }
		}
		
		int a[] = new int[3];
		
		if (!dontDump)
		{
			a[0] = -1;
			a[1] = a[2] = 0;
		}
        else
		{	
			if (firstBuy)
			{
				firstBuy = false;
				a[0] = amount + 30;
			}
			else	
				a[0] = amount;
			a[1] = a[2] = 0;
		}	
		TWScript tradeScript = generateTradeScript(a);
        if (callScript(tradeScript).id != Yytoken.MAIN_PROMPT)
        {
          	setExitStatus(FAILURE);
          	return false;
        }
		return true;
	}

    TextField planettf;
    Checkbox productcb[];
    Checkbox block;
	
	MoveDialog toTerramd, fromTerramd;
	Button toTerrab, fromTerrab;
	
    public Component getDialog()
    {
		sms1 = new SuperMoveScript();
		sms2 = new SuperMoveScript();
	
        Panel mainp = new Panel(new GridLayout(1,3));
         
        Panel gen = new Panel(new GridLayout(12,1));
        Panel toT = new Panel(new GridLayout(12,1));
        Panel fromT = new Panel(new GridLayout(12,1));
		       
     	
        gen.add(new Label("Planet to Colonize :"));
        planettf = new TextField("0", 4);
        gen.add(planettf);
       
        
        gen.add(new Label("Which product to colonize?"));

        productcb = new Checkbox[3];
        CheckboxGroup cbg = new CheckboxGroup();
        productcb[0] = new Checkbox("F", true, cbg);
        gen.add(productcb[0]);      
        productcb[1] = new Checkbox("O", false, cbg);
        gen.add(productcb[1]);      
        productcb[2] = new Checkbox("E", false, cbg);
        gen.add(productcb[2]);      
        block = new Checkbox("Wait for colonist regen?");
        gen.add(block);
		
		
		gen.add(new Label("To Terra move options"));
		toTerrab = new Button("Select");
		toTerrab.addActionListener(this);
		gen.add(toTerrab);
		
		gen.add(new Label("From Terra move options"));
		fromTerrab = new Button("Select");
		fromTerrab.addActionListener(this);
		gen.add(fromTerrab);
		
		
		mainp.add(gen);
		
        mainp.setSize(200, 200);
        
        return mainp;
    }
    
    public boolean evaluateDialog()
    {
        bat = block.getState();
		System.out.println(bat);
		if (toTerramd == null)
		{
			client.showMessageBox("Choose move option to get to Terra", TWClient.OK);
            setExitStatus(FAILURE);
            return false;
		}
		else if (fromTerramd == null)
		{
			client.showMessageBox("Choose move option to get back from Terra.", TWClient.OK);
            setExitStatus(FAILURE);
            return false;
		}
		
        if ((planet = processInteger(planettf.getText(),"planet")) == -1)
        	return false;
        
        if (productcb[0].getState())
        {
            product = 0;
        }
        else if (productcb[1].getState())
        {
            product = 1;
        }
        else
        {
            product = 2;
        }
		
		System.out.println("Planet = " + planet);
		int temp = toTerramd.getFuelMode();
		if (temp == 0)
		{
			if ((fuelPlanet = processInteger(toTerramd.getFuelPlanet(),"t-warp hop sector")) == -1)
				return false;
			if(fuelPlanet == planet)
				useFuelPlanet = false;
			else
				useFuelPlanet = true;	
			System.out.println("fuel planet = " + fuelPlanet);
			
		}
		else 
		{
			useFuelPlanet = false;
			buyFuelFromPort = true;
			dontDump = !toTerramd.getDumpFuel();
			System.out.println("dump fuel option = " + dontDump);
		}
		
        if (toTerramd.getMoveOption() == 0)
		{
			warpTo = true;
		}
		else if (toTerramd.getMoveOption() == 1)
		{
			twarpTo = true;
		}
        else if (toTerramd.getMoveOption() == 2)
		{
			teleport = true;
			teleportPlanet = planet;
			if ((temp = processInteger(toTerramd.getTeleportPlanet(),"t-warp hop sector")) == -1)
					return false;
			if (temp != planet)
				teleportPlanet = temp;
				
		}
		
		doHop = false;
		if (toTerramd.doHop())
		{
			doHop = true;
			if(twarpTo == true)
				twarpHop = true;
			else
				teleportHop = true;	
			if ((hopSector = processInteger(toTerramd.getHopSector(),"t-warp hop sector")) == -1)
        		return false;
			
				
		}
		
		if (fromTerramd.getMoveOption() == 0)
		{
			warpFrom = true;
		}
		else if (fromTerramd.getMoveOption() == 1)
		{
			twarpFrom = true;
		}
		
        return true;
    }


                
	public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == toTerrab)
        {
            int a[] = new int[3];
			a[0] = 0;
			a[1] = 1;
			a[2] = 2;
			int f[] = new int[2];
			f[0] = 0;
			f[1] = 1;
			toTerramd = new MoveDialog(a, true, f, false, true);
			if ((planet = processInteger(planettf.getText(),"planet",0)) != -1)
			{
				toTerramd.setDefPlanet(planet);
			}
			toTerramd.show();
		}
		else if (e.getSource() == fromTerrab)
		{
			int a[] = new int[2];
			a[0] = 0;
			a[1] = 1;
			
			int f[] = new int[1];
			f[0] = -1;
			fromTerramd = new MoveDialog(a, false, f, false,false);
			fromTerramd.show();
		}
        
     }
    

	public static void main(String args[])
	{

	}
}
