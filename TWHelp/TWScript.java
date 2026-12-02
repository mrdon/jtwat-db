package TWHelp;

import java.awt.Component;
import java.util.Vector;
import java.util.Hashtable;

public class TWScript extends TWObject implements Runnable, TWEventListener
{
    static public String getCategory() {return null;}
    
    protected Hashtable arguments;
    public void setAllArguments(Hashtable h)
    {arguments = h;
    }
    public void setDefaultArguments()
    {
    }
    protected void setArgument(String arg, Object o)
    {arguments.put(arg, o);
    }
    protected Object getArgument(String arg)
    {return arguments.get(arg);
    }



    public TWHelper helper = null;
    public TWInfo info = null;
    public TWClient client = null;
    public TWOptionManager options = null;    

    static int SUCCESS = 0;
    static int FAILURE = 1;

    int exitStatus = SUCCESS;



    TWScript()
    {
        arguments = new Hashtable();
        helper = TWSession.getCurrentSession().getHelper();
        info = TWSession.getCurrentSession().getInfo();
        client = TWSession.getCurrentSession().getClient();
        options = TWSession.getCurrentSession().getOptionManager();
    }       

    public void setExitStatus(int s)
    {
        exitStatus = s;
    }
    public int getExitStatus()
    {
        return exitStatus;
    }

    public String getHelpString()
    {
        return "No help on this topic.";
    }

    public Component getDialog()
    {
        return null;
    }

    public boolean evaluateDialog()
    {
        return false;
    }

    public void run()
    {     
        helper.addTWEventListener(this);
        if (helper != null)
        {
            executeScript(helper.getCurrentToken());     
        }
        helper.removeTWEventListener(this);
    }

    public void executeScript(Yytoken initialToken)
    {

    }   

    public void stop()
    {

    }

    public boolean checkStopped()
    {
        return helper.checkStopped();
    }    

    public void handleTWEvent(Yytoken t)
    {
    }

    //convenience functions that pass through to the helper
    public void writeResponse(String s)
    {
        helper.writeResponse(s);
    }
    
    public void writeResponseWait(String s)
    {
        helper.writeResponseWait(s);
    }

    public void writeResponseWait(String s, int n)
    {
        helper.writeResponseWait(s, n);
    }


    public Object getOption(String key)
    {
        return options.getOptionValue(key);
    }

    public int getIntOption(String key)
    {
        return Integer.parseInt((String) options.getOptionValue(key));
    }

    public Yytoken getNextToken()
    {
        return helper.getNextToken();
    }

    public boolean getNextToken(int i, int s)
    {
        return helper.getNextToken(i, s);
    }

    public boolean getNextToken(int i)
    {
        return helper.getNextToken(i);
    }


    public Yytoken getCurrentToken()
    {
        return helper.getCurrentToken();
    }

    public Yytoken callScript(TWScript s)
    {
        return helper.callScript(s);
    }

    public int processInteger(String number)
    {
        return processInteger(number,"",-1);
    }

    public int processInteger(String number, String error)
    {
        return processInteger(number, error, -1);
    }

    public int processInteger(String number, String error, int def)
    {
        StringBuffer newNumber = new StringBuffer();

        for (int i = 0; i < number.length(); i++)
        {
            if (Character.isDigit(number.charAt(i)))
            {
                newNumber.append(number.charAt(i));
            }
        }

        String num = newNumber.toString();
        if (num.length() == 0)
        {
            if (def == -1)
            {
                if (error.length() !=0)
                {
                    String errorMsg = "Please enter a valid number for " + error;
                    client.showMessageBox(errorMsg, TWClient.OK);
                }
                return -1;
            }
            return def;
        }

        Integer res = new Integer(num);
        return res.intValue();

    }

    //standard script library factories
    static public TWScript generateTradeScript()
    {
	  return new TradeScript();
    }

    static public TWScript generateTradeScript(boolean h)
    {
      return new TradeScript(h);
    }

    static public TWScript generateTradeScript(int a[])
    {
        return new TradeScript(a);    
    }

    static public TWScript generateTradeScript(int a[], boolean h)
    {
        return new TradeScript(a, h);    
    }

    static public TWScript generateTradeScript(int a[], boolean h, boolean f)
    {
        return new TradeScript(a, h, f);    
    }

    static public TWScript generateTradeScript(int a[], boolean h, boolean f, boolean pt, int pn)
    {
        return new TradeScript(a, h, f, pt, pn);    
    }

    static public TWScript generateTradeScript(boolean o, int a[])
    {
        return new TradeScript(o,a);    
    }

	static public TWScript generatePlanetTradeScript(int a[], boolean h, boolean f, int pn)
    {
        return new PlanetTradeScript(a, h, f, pn);    
    }
	
	static public TWScript generateShipExamineScript()
	{
		return new ShipExamineScript();
	}
	
    static public TWScript generateMoveScript(int t)
    {
        return new MoveScript(t);    
    }

    static public TWScript generateMoveScript(int t, int m)
    {
        return new MoveScript(t, m);    
    }

    static public TWScript generateMoveScript(int t, int m, boolean h)
    {
        return new MoveScript(t, m, h);    
    }


    static public TWScript generateCIMScript()
    {
        return new CIMScript();    
    }

	static public TWScript generateCIMScript(boolean p, boolean s)
	{
		return new CIMScript(p,s);
	}
	
    static public TWScript generatePlanetActionScript(int p)
    {
        return new PlanetActionScript(p);
    }

    static public TWScript generateColonistsFromTerraScript()
    {
        return new ColonistsFromTerraScript();
    }

    static public TWScript generateColonistsFromTerraScript(boolean bat)
    {
        return new ColonistsFromTerraScript(bat);
    }

    static public TWScript generateStealScript(int p, int a)
    {
        return new StealScript(p, a);
    }   

    static public TWScript generateTransportScript(int s)
    {
        return new TransportScript(s, null);
    }   

    static public TWScript generateTransportScript(int s, String p)
    {
        return new TransportScript(s, p);
    }   

    static public TWScript generateTowScript(int s, String p)
    {
        return new TowScript(s, p);
    }   

    static public TWScript generateStopTowScript()
    {
        return new StopTowScript();
    }   

    static public TWScript generateLeaveFightersScript(int a)
    {
        return generateLeaveFightersScript(a, false, LeaveFightersScript.DEFENSIVE);
    }

    static public TWScript generateLeaveFightersScript(int a, boolean c, int t)
    {
        return new LeaveFightersScript(a, c, t);
    }

    static public TWScript generateRefuelScript(int p)
    {
        return new RefuelScript(p,true);
    }

    static public TWScript generateRefuelScript(int p, boolean g)
    {
        return new RefuelScript(p,g);
    }

    static public TWScript generateRefuelScript(int s, int p, boolean g)
    {
        return new RefuelScript(s, p, g);
    }

    static public TWScript generateJettisonScript()
    {
        return new JettisonScript();
    }

    static public TWScript generateRefurbScript(String shipType)
    {
        return new RefurbScript(shipType);
    }

    static public TWScript generateRefurbScript()
    {
        return new RefurbScript("Merchant Freighter");
    }
    //hammer code
    static public TWScript generateEprobeScript(int sect)
    {
        return new EprobeScript(sect);
    }

    static public TWScript generatePClassPortScript(int holds, int fighters, int shields)
    {
        return new PClassPortScript(holds,fighters,shields,false);
    }

    static public TWScript generatePClassPortScript(int holds, int fighters, int shields, boolean atStardock)
    {
        return new PClassPortScript(holds,fighters,shields,atStardock);
    }

    static public TWScript generateHardwareBuyScript(int a[], int am[])
    {
        return new HardwareBuyScript(a,am);
    }

    static public TWScript generateBuyShipScript()
    {
        return new BuyShipScript();//should buy a furb
    }

    static public TWScript generateBuyShipScript(String sT, boolean bNS, boolean pS, String sN, String pw)
    {
        return new BuyShipScript(sT,  bNS,  pS,  sN,  pw);
    }

    static public TWScript generatePlanetTeleportScript(int planet, int dest)
    {
        return new PlanetTeleportScript(planet,dest);
    }
	
	static public TWScript generateShipAttackScript(String s,int i)
	{
		return new ShipAttackScript(s,i);
	}
	
	static public TWScript generateShipAttackScript(String s,int i, boolean b, ShipType y, ShipType t)
	{
		return new ShipAttackScript(s,i,b, y,t);
	}
	
	static public TWScript generateShipAttackScript(String s,int i, boolean b)
	{
		return new ShipAttackScript(s,i,b);
	}
    
    static public TWScript generateScanScript()
    {
        return new ScanScript();
    }

	static public TWScript generateUpgradePortScript(int t, int a)
	{
		return new UpgradePortScript(t,a);
	}	
}

class CIMScript extends TWScript
{	

	boolean ports, sectors;
    
	CIMScript()
    {
		ports = true;
		sectors = true;
    }

	
	CIMScript(boolean p, boolean s)
	{
		ports = p;
		sectors = s;
	}
    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("Start on the main prompt");
            setExitStatus(FAILURE);
            return;
        }

        helper.setCIMMode(TWHelper.CIMMODE_NORM);
        if ((t = getNextToken()).id != Yytoken.CIM_PROMPT)
        {
            System.out.println("Needs CIM PROMPT");
            System.out.println(t);
            setExitStatus(FAILURE);
            return;
        }

		if (sectors)
		{
        	helper.setCIMMode(TWHelper.CIMMODE_SECTOR);
        	getNextToken();
		}
		if(ports)
		{	
			helper.setCIMMode(TWHelper.CIMMODE_PORT);
        	getNextToken();
		}
		helper.setCIMMode(TWHelper.CIMMODE_END);
    }
}

class TransportScript extends TWScript
{
    int ship;
    String password = null;

    TransportScript(int s, String p)
    {
        ship = s; 
        password = p;    
        if (password == null) password = new String("");
    }


    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("X");

        t = getNextToken();
        if (t.id != Yytoken.TRANSPORT_WHICH_SHIP)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse(Integer.toString(ship) + "\n");

        if ((t = getNextToken()).id == Yytoken.TRANSPORT_PASSWORD)
        {
            writeResponse(password + "\n");
            t = getNextToken();
        }

        if (t.id != Yytoken.TRANSPORT_SUCCESS)
        {
            setExitStatus(FAILURE);
            return;
        }

        getNextToken();     
        writeResponse("Q");
        getNextToken();

    }
}

class TowScript extends TWScript
{
    int ship;
    String password = null;

    TowScript(int s, String p)
    {
        ship = s; 
        password = p;    
        if (password == null) password = new String("");
    }


    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("W");
        t = getNextToken();

        if (t.id != Yytoken.TOW_MANNED)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("N");

        if ((t = getNextToken()).id != Yytoken.TOW_WHICH_SHIP)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse(Integer.toString(ship) + "\n");

        if ((t = getNextToken()).id == Yytoken.TRANSPORT_PASSWORD)
        {
            writeResponse(password + "\n");
            t = getNextToken();
        }

        if (t.id != Yytoken.TOW_SUCCESS)
        {
            setExitStatus(FAILURE);
            return;
        }
        else
        {
            getNextToken();
        }
    }
}

class StopTowScript extends TWScript
{
    StopTowScript()
    {
    }


    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("W");

        if ((t = getNextToken()).id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
    }
}

class RefurbScript extends TWScript
{
    String shipType;
    
	RefurbScript()
	{
		TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
		shipType= (String) opmanager.getOptionValue("REFURB");
	}
	
	RefurbScript(String s)
    {
        shipType = s;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        writeResponse("A");
        t = getNextToken();

            boolean success = false;
        while (t.id == Yytoken.ATTACK_WHO && !success)
        {
            if (((String) t.args.elementAt(1)).indexOf(shipType) > -1 && ((Integer) t.args.elementAt(3)).intValue() == 0)
            {
                writeResponse("Y");
                if (getNextToken().id != Yytoken.ATTACK_AMOUNT)
                {
                    setExitStatus(FAILURE);
                    return;
                }

                writeResponse("5\n");
                getNextToken(Yytoken.MAIN_PROMPT, 5);
                helper.doUpdate(true);
                getNextToken();
                t = getNextToken();               
                success = true;
                //later on handle successful attack, unsuccessful attack
            }
            else
            {
                writeResponse("N");
                t = getNextToken();
            }
        }

        if (!success)
            setExitStatus(FAILURE);
    }
}
        
class LeaveFightersScript extends TWScript
{
    public static int DEFENSIVE = 0;
    public static int OFFENSIVE = 1;
    public static int TOLL = 2;

    int amount;
    boolean corp;
    int type;

    public LeaveFightersScript(int a, boolean c, int t)
    {
        amount = a;
        corp = c;
        type = t;
    }


    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
		System.out.println("exe");
        if (info.getCS().number <= 10 || info.getCS().number == info.getSD() || info.ti.getFighters() < amount)
            return;
        //TODO: too many figs on the ship case
        String responseString = "F" + Integer.toString(amount) + "\n";
        int numskips = 1;
        if (amount > 0)
        {
            if (info.ti.getOnCorp())
            {
                if (corp)
                {
                    responseString += "C";
                }
                else
                {
                    responseString += "P";
                }

                numskips++;
            }

            if (type == DEFENSIVE)
                responseString += "D";
            else if (type == OFFENSIVE)
                responseString += "O";
            else
                responseString += "T";    

            numskips++;                
        }
		System.out.println("writing..");
        writeResponse(responseString);
		
        getNextToken(Yytoken.MAIN_PROMPT, numskips);
    	
	}
}
        
class TradeScript extends TWScript
{//need to remove planet trade stuff
    int amount[];
    int staticamount[];
    
    boolean bestAvailable = false;
    boolean haggle = true;
    boolean forceTrade = true;
    boolean overPay = false;	
    boolean planetTrade = false;
    public boolean fromWarp = false;
    int planetNumber = -1;

    TradeScript()
    {
        this(true);
    }

    TradeScript(boolean h)
    {
       bestAvailable = true;
       haggle = h;
       forceTrade = true;
    }        

    TradeScript(int a[])
    {
        this(a, true, true);
    }

    TradeScript(int a[], boolean h)
    {
        this(a, h, true);
    }       

    TradeScript(int a[], boolean h, boolean f)
    {
        amount = (int[]) a.clone();
        staticamount = (int[]) a.clone();
        haggle = h;
        forceTrade = f;
    }

    TradeScript(int a[], boolean h, boolean f, boolean ptrade, int pn)
    {
        amount = (int[]) a.clone();
        staticamount = (int[]) a.clone();
        haggle = h;
        forceTrade = f;
        planetTrade = ptrade;
        planetNumber = pn;
    }

    TradeScript(boolean o, int a[])
    {	
        amount = (int[]) a.clone();
        staticamount = (int[]) a.clone();
        haggle = false;
        forceTrade = false;
        overPay = true;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t1, t2, t3;
        int productType = -1;
        Sector cs = info.getCS();
        Port port = cs.port;

	  if (bestAvailable)
        {
		//we want to do whatever is best at this port, so sell what we can and 
		//buy what is best.

		staticamount = new int[3];
		amount = staticamount;

		int numAvailableHolds = info.ti.getHoldContents(TraderInfo.EMPTY);		
		if (info.ti.getHoldContents(TraderInfo.EMPTY) < info.ti.getHolds())
		{
			//see if we can sell off anything
			for (int counter = 0; counter < 3; counter++)
			{
				if (port.getTransactionType(counter) == Port.BUY &&
				    info.ti.getHoldContents(counter) > 0)
				{
					staticamount[counter] = info.ti.getHoldContents(counter);
					numAvailableHolds += info.ti.getHoldContents(counter);								
				}
			}
		}
		
		//are we going to have anything to sell?
		if (numAvailableHolds > 0)
		{
			for (int counter = 2; numAvailableHolds > 0 && counter >= 0; counter--) //backwards for most expensive first
			{
				if (port.getTransactionType(counter) == Port.SELL)
				{
					staticamount[counter] = numAvailableHolds;
					numAvailableHolds = 0;					
				}
			}
		}	
		else
		{
			//nothing to do here at this port, exit cleanly
			setExitStatus(SUCCESS);
			return;
		}
        }


        boolean lostBid = false;
        int secondAmount[] = new int[3];
        secondAmount[0] = secondAmount[1] = secondAmount[2] = 0;

        if (amount == null)
            return;

        amount = (int[]) staticamount.clone();

        //port        
        if (initialToken.id != Yytoken.MAIN_PROMPT && initialToken.id != Yytoken.AUTOPILOT_CONTINUE_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

	  if (initialToken.id == Yytoken.AUTOPILOT_CONTINUE_PROMPT)
	  {
		fromWarp = true;
	  }


        //trade                

        if (!planetTrade)
        {
            writeResponse("pt");
            if (!getNextToken(Yytoken.TRANSACTION_AMOUNT, 1))
            {           
                setExitStatus(FAILURE);
                return;           
            }
        }
        else
        {
            writeResponse("pn" + planetNumber + "\n");
            if (!getNextToken(Yytoken.TRANSACTION_AMOUNT, 2))
            {           
                setExitStatus(FAILURE);
                return;           
            }
        }

        t1 = helper.getCurrentToken();

        //cache all we can to send in one big chunk
        //haggling screws us, but if we aren't haggling, we can do the whole deal in one chunk      
        String responseString = "";
        int skipnumber = -1;

        //First we sell
		Planet infoPlanet = new Planet(planetNumber);
		if (planetTrade == true)
		{
			infoPlanet = (Planet) info.getPlanet(planetNumber);
			if(infoPlanet == null)
				return;
		}
		
        for (int prodCounter = 0; prodCounter < 3; prodCounter++)
        {
			
            if (port.getTransactionType(prodCounter) == Port.BUY && port.getProductAmount(prodCounter) > 0 && (info.ti.getHoldContents(prodCounter) > 0 || infoPlanet.getProductAmount(prodCounter) > 0))
            {
				
                //trying to buy some
                if (amount[prodCounter] == 0)
                {
					
                    responseString += "0\n";
                    skipnumber++;             
                }
                else
                {
					
                    int offeredAmount = info.ti.getHoldContents(prodCounter);
                    if (port.getProductAmount(prodCounter) < offeredAmount)
                        offeredAmount = port.getProductAmount(prodCounter);

                    if (amount[prodCounter] == -1)
                    {
                        responseString += "\n";
                        amount[prodCounter] = offeredAmount;                  
                    }
                    else
                    {
                        if (offeredAmount < amount[prodCounter])
                            amount[prodCounter] = offeredAmount;
                        responseString += Integer.toString(amount[prodCounter]) + "\n";
                    }
                    skipnumber++;

                    if (haggle || overPay)
                    {
                        writeResponse(responseString);
                        if (!getNextToken(Yytoken.OFFER_AMOUNT, skipnumber))
                        {
                            setExitStatus(FAILURE);
                            return;
                        }
                       
                        responseString = "";
                        skipnumber = -1;
        
                        if (!doHaggle(overPay, false, getCurrentToken()))
                        {                                                               
                            if (forceTrade)
                            {
                                lostBid = true;
                                secondAmount[prodCounter] = amount[prodCounter];
                                amount[prodCounter] = 0;
                            }
                        }
                        else
                        {                      
                            info.ti.setHoldContents(prodCounter, info.ti.getHoldContents(prodCounter) - amount[prodCounter]);                        
                        }
                    }
                    else
                    {
                        responseString += "\n";
                        skipnumber++;                  
                        info.ti.setHoldContents(prodCounter, info.ti.getHoldContents(prodCounter) - amount[prodCounter]);
                    }
                }                                                
            }
        }

        //now we buy
        for (int prodCounter = 0; prodCounter < 3; prodCounter++)
        {
            if (port.getTransactionType(prodCounter) == Port.SELL && port.getProductAmount(prodCounter) > 0 && info.ti.getHoldContents(TraderInfo.EMPTY) > 0)
            {
                //trying to sell us some
                if (amount[prodCounter] == 0)
                {
                    responseString += "0\n";
                    skipnumber++;             
                }
                else
                {
                    int offeredAmount = info.ti.getHoldContents(TraderInfo.EMPTY);
                    if (port.getProductAmount(prodCounter) < offeredAmount)
                        offeredAmount = port.getProductAmount(prodCounter);

                    if (amount[prodCounter] == -1)
                    {
                        responseString += "\n";
                        amount[prodCounter] = offeredAmount;                  
                    }
                    else
                    {
                        if (offeredAmount < amount[prodCounter])
                            amount[prodCounter] = offeredAmount;
                        responseString += Integer.toString(amount[prodCounter]) + "\n";
                    }
                    skipnumber++;

                    if (haggle || overPay)
                    {
                        writeResponse(responseString);
                        if (!getNextToken(Yytoken.OFFER_AMOUNT, skipnumber))
                        {
                            setExitStatus(FAILURE);
                            return;
                        }
                   
                        responseString = "";
                        skipnumber = -1;
    
                        if (!doHaggle(overPay, true, getCurrentToken()))
                        {                                                               
                           if (forceTrade)
                            {
                                lostBid = true;
                                secondAmount[prodCounter] = amount[prodCounter];
                                amount[prodCounter] = 0;
                            }
                        }
                        else
                        {                      
                            info.ti.setHoldContents(prodCounter, info.ti.getHoldContents(prodCounter) + amount[prodCounter]);                        
                        }
                    }
                    else if (overPay)
                    {
                        responseString += "\n";
                        skipnumber++;
                        info.ti.setHoldContents(prodCounter, info.ti.getHoldContents(prodCounter) + amount[prodCounter]);                                                
                    }
                    else
                    {
                        responseString += "\n";
                        skipnumber++;                  
                        info.ti.setHoldContents(prodCounter, info.ti.getHoldContents(prodCounter) + amount[prodCounter]);                        
                    }
                }                                                
            } 
        }

        if (responseString.length() > 0)
        {            
			writeResponse(responseString);
			if (!fromWarp)
			{
		            if (!getNextToken(Yytoken.MAIN_PROMPT, skipnumber))
      		      {
            		    setExitStatus(FAILURE);
	            	    return;
	      	      }
			}
			else
			{
		            if (!getNextToken(Yytoken.SHUTDOWN_AUTOPILOT_PROMPT, skipnumber))
      		      {
            		    setExitStatus(FAILURE);
	            	    return;
	      	      }
			}


        }

        if (!fromWarp && lostBid && !checkStopped())
        {
            //if we lost the bid, recursively call this until we don't lose
		TradeScript trs = new TradeScript(secondAmount, true, true, planetTrade, planetNumber);
            callScript(trs);
        }
    }              

    private boolean doHaggle(boolean worstPrice, boolean buy, Yytoken t)
    {
        boolean result = true;
        double pricePercent = Double.parseDouble((String) TWSession.getCurrentSession().getOptionManager().getOptionValue("TRADE_FACTOR")); 
        if(planetTrade)
        	pricePercent = 0.96;
    
        if (worstPrice)
            pricePercent = 1.40;
        
    
        int initOffer = ((Integer) t.args.elementAt(0)).intValue();                                                                
        int yourOffer;
       
        if (buy)
            yourOffer = (int) (((double) initOffer) * pricePercent);
        else
            yourOffer = (int) (((double) initOffer) / pricePercent);                    
        writeResponse(Integer.toString(yourOffer) + "\n");    

        while ((t = getNextToken()).id == Yytoken.OFFER_AMOUNT && !checkStopped())
        {
            if (worstPrice)
                pricePercent -= 0.01;
            else    
                pricePercent += 0.01;
    
            if (buy)
                yourOffer = (int) (((double) initOffer) * pricePercent);
            else
                yourOffer = (int) (((double) initOffer) / pricePercent);                    
            writeResponse(Integer.toString(yourOffer) + "\n");    
        }          

        if (t.id == Yytoken.NOT_INTERESTED)
        {                    
            result = false;        
            t = getNextToken();
        }                     
        
        return result;  
    }
}

class StealScript extends TWScript
{
    int product, amount;

    static int CAUGHT = 1000;
    static int EMPTY = 1001;

    StealScript(int p, int a)
    {
        product = p;
        amount = a;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        helper.handlePauses(false);
        writeResponse("pr\ns" + Integer.toString(product + 1));

        if (!getNextToken(Yytoken.STEAL_AMOUNT, 3))
        {
            helper.handlePauses(true);        
            setExitStatus(FAILURE);
            return;
        }
        helper.handlePauses(true);

            t = helper.getCurrentToken();

        int offeredAmount = ((Integer) t.args.elementAt(0)).intValue();
        int onDock = info.getCS().port.getProductOnDock(product);
        if (offeredAmount > onDock)
            offeredAmount = onDock;
        if (amount > offeredAmount)
            amount = offeredAmount;    

        writeResponse(Integer.toString(amount) + "\n");

        if (onDock == 0)
        {
            getNextToken();
            setExitStatus(EMPTY);
            return;
        }

        if (!getNextToken(Yytoken.STEAL_SUCCESS, 0))
        {
            if (getCurrentToken().id == Yytoken.STEAL_FAILURE)
            {
                setExitStatus(CAUGHT);
            }
            else
            {
                setExitStatus(FAILURE);
            }
        }
        else
        {
            info.getCS().port.setProductOnDock(product, onDock - amount);
        	info.ti.setHoldContents(2, (info.ti.getHoldContents(2) + amount) );
		}


        getNextToken();
    }        
}



class MoveScript extends TWScript
{
    static int EXPRESS = 0;
    static int HOLO = 1;
    static int TWARP = 2;
    static int TWARP_TEST = 3;
    static int TWARP_CONTINUE = 4;
    static int TWARP_SAFE = 5;
    static int HOLO_PORT = 6;	

    static int AVOIDED = 1001;

    int target;
    int mode = 0;
    int thops = -1;


    boolean nextDoor = false;    

    boolean haggle = true; //stupid trade script needs this

    MoveScript (int t)
    {
        target = t;
    }

    MoveScript (int t, int m)
    { 
        target = t;
        mode = m;
    }

    MoveScript (int t, int m, boolean h)
    {
        target = t;
        mode = m;
        haggle = h;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;
        String tstr = Integer.toString(target);

        nextDoor = false;
        Vector w = info.getCS().getWarps();              
        for (int counter = 0; counter < w.size(); counter++)
        {
            if (((Sector) w.elementAt(counter)).number == target)
            {
                nextDoor = true;
            }
        }



        //move
        if (initialToken.id != Yytoken.MAIN_PROMPT) return;
        
        if (mode != EXPRESS && (nextDoor || mode == HOLO || mode == HOLO_PORT ))
        {
            callScript(generateScanScript());
            if (nextDoor && !checkSituation()) return;
        }   
             
        
        writeResponse("m" + tstr + "\n");

        if ((t = getNextToken()).id != Yytoken.MAIN_PROMPT)
        {
            if (t.id == Yytoken.ENGAGE_TRANSWARP && (mode == TWARP || mode == TWARP_TEST || mode == TWARP_CONTINUE || mode == TWARP_SAFE))
            {
            
                writeResponse("y");
                if ((t = getNextToken()).id != Yytoken.SECTOR_HOPS)
                {
                    setExitStatus(FAILURE);
                    return;
                }

                thops = ((Integer) t.args.elementAt(0)).intValue();

                t = getNextToken();
                if (mode == TWARP_TEST)
                {
                    if (t.id == Yytoken.BLIND_TRANSWARP || t.id == Yytoken.ENGAGE_TRANSWARP_CONFIRM)
                    {
                        writeResponse("N");
                        getNextToken();
                    }
                    return;
                }
				else if (mode == TWARP_SAFE)
				{
					if (t.id == Yytoken.ENGAGE_TRANSWARP_CONFIRM)
                    {
                        writeResponse("N");
						setExitStatus(SUCCESS);
                        getNextToken();
                    }
					else if (t.id == Yytoken.BLIND_TRANSWARP)
                    {
                        writeResponse("N");
                        getNextToken();
						setExitStatus(FAILURE);
                    }
					return;
				}
                else
                {
                    if (t.id == Yytoken.ENGAGE_TRANSWARP_CONFIRM)
                    {
                        writeResponse("Y");
						info.ti.setHoldContents(0,(info.ti.getHoldContents(0) - (thops * 3)));
                        getNextToken();
                        return;
                    }
                    else if (t.id == Yytoken.BLIND_TRANSWARP)
                    {
                        writeResponse("N");
                        getNextToken();
                        setExitStatus(FAILURE);        
                        return;
                    }
                    else
                    {
                        if (mode != TWARP_CONTINUE)
                        {
                            setExitStatus(FAILURE);
                            return;
                        }
                        else
                        {
                            callScript(generateScanScript());
                            writeResponse("m" + tstr + "\n");
                            t = getNextToken();
                        }

                    }
                }
            }
            else if (mode == TWARP || mode == TWARP_TEST || mode == TWARP_SAFE)
            {
                setExitStatus(FAILURE);
                return;
            }

            //now we're moving

            if (t.id == Yytoken.REALLY_WANT_TO_WARP)
            {        
                writeResponse("n");
                t = getNextToken();
                setExitStatus(AVOIDED);
                return;
            }

            if (t.id == Yytoken.ENGAGE_TRANSWARP)
            {                
                writeResponse("n");
                t = getNextToken();
            }

            if (t.id == Yytoken.CLEAR_AVOIDS)
            {
                writeResponse("n");                  
                t = getNextToken();
                setExitStatus(AVOIDED);
                return;
            }

            if (t.id == Yytoken.ENGAGE_AUTOPILOT_PROMPT)
            {
                if (mode == EXPRESS)
                    writeResponse("e");
                else if (mode == HOLO || mode == HOLO_PORT || mode == TWARP_CONTINUE)
                {
                    if (!checkSituation()) return;
                    writeResponse("s");    
                }
            }

            //at this point we're just going next store, but next store had some figs.
            if (t.id == Yytoken.FIG_ENCOUNTER)
            {
                writeResponse("A100\n");
                getNextToken();				
                getNextToken();				
            }

            if (t.id == Yytoken.MINE_ENCOUNTER)
            {
                writeResponse("N");
            }


            while ((t = getNextToken()).id != Yytoken.MAIN_PROMPT && !checkStopped())
            {
                if (t.id == Yytoken.AUTOPILOT_CONTINUE_PROMPT)
                {

                    if ((mode == HOLO || mode == HOLO_PORT || mode == TWARP_CONTINUE) && info.ti.getScanners() != 0)
                    {
                        callScript(generateScanScript());
                        if (!checkSituation()) return;
                    }

                    if (mode == HOLO_PORT && info.getCS().port != null && !info.ti.isBusted(info.getCS()))
                    {
                           callScript(generateTradeScript(haggle));
                           writeResponse("N");
                    }
                    else
                    {
                            if (mode != TWARP_CONTINUE)
                            {
                                writeResponse("N");
                            }
                            else
                            {
                                writeResponse("Y");
                                getNextToken();
                                TWScript ms = generateMoveScript(target, mode);                        
                                t = callScript(ms);
                                setExitStatus(ms.getExitStatus());
                                return;
                            }
                    }


                }
                else if (t.id == Yytoken.FIG_ENCOUNTER)
                {
                    //we've hit some fighters
                    if (((String) TWSession.getCurrentSession().getOptionManager().getOptionValue("FIGHTER_HANDLING")).equals("Pay/Attack") && 
                        info.getCS().getFighterType() == Sector.FIG_TYPE_TOLL)
                    {
                        //pay the toll
                        writeResponse("py");
                    }
                    else
                    {
                        //attack those bastards!                        
                        writeResponse("A100\n");
                        getNextToken();				
                        getNextToken();	                        
                    }
                }
                else if (t.id == Yytoken.MINE_ENCOUNTER)
                {
                    writeResponse("N");
                }
                else
                {
                    setExitStatus(FAILURE);
                    return;
                }

            }     
        }
    }


    public boolean checkSituation()    
    {
        boolean result = true;

        Sector nextSector = null;
        if (nextDoor)
        {
            nextSector = info.getSector(target);
        }
        else
        {
            for (int counter = 0; counter < info.currentPath.size(); counter++)
            {
                if (((Sector) info.currentPath.elementAt(counter)).equals(info.getCS()))
                    nextSector = (Sector) info.currentPath.elementAt(counter + 1);
            }    
        }

        int density = nextSector.getDensityScan();
        if (nextSector.number > 10 && nextSector.number != info.getSD())
        {

            if (info.ti.getScanners() != TraderInfo.HOLO)                                                                                           
            {
                //we don't have a density scanner, so we have to go off density
                if (density > Integer.parseInt((String) TWSession.getCurrentSession().getOptionManager().getOptionValue("MAX_DENSITY"))) 
                {
                    //retreat!
                    result = false;
                }
            }
            else
            {
                //THIS IF STATEMENT DEFINES A "DANGEROUS" SECTOR.  ADD MINES, PLANETS, ETC AS NEEDED
                if (!nextSector.getFighterFriendly() && (nextSector.getNumFighters() > Integer.parseInt((String) TWSession.getCurrentSession().getOptionManager().getOptionValue("MAX_FIGHTERS")) || nextSector.getNumFighters() > info.ti.getFighters()))
                {
                    result = false;       
                }                   
            }
        }
        
        if (!result)
        {
            //avoid and go around
            if (getCurrentToken().id == Yytoken.AUTOPILOT_CONTINUE_PROMPT)
            {
                writeResponseWait("Y");
                getNextToken(Yytoken.MAIN_PROMPT);
            }
            else if (getCurrentToken().id == Yytoken.ENGAGE_AUTOPILOT_PROMPT)
            {
                writeResponseWait("N");
                getNextToken(Yytoken.MAIN_PROMPT);
            }

            
            //this should be a subscript
            writeResponseWait("CV" + nextSector.number + "\nQ");
            getNextToken(Yytoken.MAIN_PROMPT);
            
		System.out.println(nextSector.number + " " + target);
            if (nextSector.number != target)
            {
                TWScript ms = generateMoveScript(target, mode);                        
                callScript(ms);
                setExitStatus(ms.getExitStatus());              
            }
            else
            {
                setExitStatus(AVOIDED);
            }
        }   
        
        return result;
    }

    public int hopsAway()
    {
        return thops;
    }

}    


class PlanetActionScript extends TWScript
{

    
    int planet;

    int products[];
	int colonists[];
	int shields;
	int fighters;
	Planet p;
	String responseString = "";
    int numskipped = 0;
	int actions = 0;
	
    PlanetActionScript(int p)
    { 
        planet = p;
        products = new int[3];
		colonists = new int[3];
		shields = fighters = 0;
    }


    public void executeScript(Yytoken initialToken)
    {
		if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);            
            return;
        }
		System.out.println("1");
		if (!hasActions())
		{
			return;
		}
		System.out.println("2");
		if (!land(planet))
		{
			setExitStatus(FAILURE);
			return;
		}	
	    System.out.println("3");
        responseString = "";
        numskipped = 0;
        p = info.getCP();
		
		if (!doHolds())
		{
			setExitStatus(FAILURE);
			return;
		}
		doShields();
		doFighters();
	

        responseString += "Q";

        
        writeResponse(responseString);
        if (!getNextToken(Yytoken.MAIN_PROMPT, numskipped))
            setExitStatus(FAILURE);           
    }    
	

	private boolean land(int planet)
	{
		
        Yytoken t;
             
        writeResponse("l");

        t = getNextToken();
        if (t.id == Yytoken.LAND_PROMPT)  //we need to type in a planet number
        {
            writeResponse(Integer.toString(planet) + "\n");
            t = getNextToken();            
            if (t.id != Yytoken.PLANET_PROMPT) //whoops, that planet isn't there
            {
                writeResponse("Q\n");
                setExitStatus(FAILURE);            
                return false;
            }           
        }
        else if (t.id != Yytoken.PLANET_PROMPT)  //no planet in the sector
        {
            setExitStatus(FAILURE);            
            return false;
        }           
	
		return true;
	}
	
	private boolean doHolds()
	{
		for (int counter = 0; counter < 3 && !checkStopped(); counter++)
		{
			if (products[counter] < 0)
			{
				if (!doProduct(counter, products[counter]))
					return false;
			}
			if (colonists[counter] < 0)
			{
				if (!doColonists(counter, colonists[counter]))
					return false;
			}	
		}
		for (int counter = 0; counter < 3 && !checkStopped(); counter++)
		{
			if (products[counter] > 0)
			{
				if (!doProduct(counter, products[counter]))
					return false;
			}
			if (colonists[counter] > 0)
			{
				if (!doColonists(counter, colonists[counter]))
					return false;
			}
		}	
		return true;
	}
	
	private boolean doProduct(int type, int amount)
	{
		actions++;
		responseString += "TN";
        numskipped += 2;

		if (amount < 0)
			responseString += "L";
		else if (amount >0)
			responseString += "T";
	    numskipped++;	
        responseString += Integer.toString(type + 1);
        numskipped++;

        
		int empty = info.ti.getHoldContents(TraderInfo.EMPTY);                            
   		int dumpAmount = 0;
		dumpAmount = amount;
		System.out.println("a" + amount);
        if (amount > 0)
        {
            if (amount == 999)
            {
                dumpAmount = empty;
            }

            if (amount > p.getProductAmount(type))
            {
                dumpAmount = p.getProductAmount(type);
				if (p.getProductAmount(type) == 0)
				{
					return false;
				}
            }

            if (amount > empty)
            {
                dumpAmount = empty;
            }                                              
        }
        else
        {
            if (products[type] == -999 || amount > info.ti.getHoldContents(type))
            {
               dumpAmount = info.ti.getHoldContents(type);                                                
            }
			else
				dumpAmount = -dumpAmount;
        }

        responseString += Integer.toString(dumpAmount) + "\n";
        numskipped++;
        
		System.out.println("d" + dumpAmount);
        if (amount > 0)
        {
            p.setProductAmount(type, p.getProductAmount(type) - dumpAmount);
            info.ti.setHoldContents(type, info.ti.getHoldContents(type) + dumpAmount);
        }
        else
        {
			System.out.println("h" + info.ti.getHoldContents(type));
			
            p.setProductAmount(type, p.getProductAmount(type) + dumpAmount);   
            info.ti.setHoldContents(type, info.ti.getHoldContents(type) - dumpAmount);
		}  
	    return true;                                        
	}
	
	private boolean doColonists( int type, int amount)
	{

		actions++;
        responseString += "SN";
        numskipped += 2;
    
        if (amount < 0)                  
            responseString += "L";
        else
            responseString += "T";    
        numskipped++;    


        responseString += Integer.toString(type + 1);
        numskipped++;

        int empty = info.ti.getHoldContents(TraderInfo.EMPTY);
      	int dumpAmount = amount;
		
        if (amount > 0)
        {
            if (amount == 999)
            {
                dumpAmount = empty;
            }
             

			
            if (amount > p.getColonistAmount(type))
            {
                dumpAmount = p.getColonistAmount(type);
				if (p.getColonistAmount(type) == 0)
				{
					System.out.println("ere");
					return false;
				}
            }

            if (amount > empty)
            {
                dumpAmount = empty;
            }                                              
        }
        else
        {
            if (amount == -999 || amount > info.ti.getHoldContents(TraderInfo.COLONISTS))
            {
				dumpAmount = info.ti.getHoldContents(TraderInfo.COLONISTS);                                                
            }                                              
        }
        
        responseString += Integer.toString(dumpAmount) + "\n";
        numskipped++;
	
        if (amount > 0)
        {
            p.setColonistAmount(type, p.getColonistAmount(type) - dumpAmount);
            info.ti.setHoldContents(TraderInfo.COLONISTS, info.ti.getHoldContents(TraderInfo.COLONISTS) + dumpAmount);
        }
        else
        {
		
            p.setColonistAmount(type, p.getColonistAmount(type) + dumpAmount);                                               
            info.ti.setHoldContents(TraderInfo.COLONISTS, info.ti.getHoldContents(TraderInfo.COLONISTS) - dumpAmount);
		}
  
		return true;
	}
	
	private boolean doShields()
	{
		int amount;
		if (shields != 0)
		{
	        actions++;
			amount = shields;
			System.out.println(amount);
	        responseString += "CG";             
	        numskipped += 2;

	        if (shields < 0)
	            responseString += "T";
	        else
	            responseString += "F";
	        numskipped++;
	            
	        responseString += amount + "\nQ";
	        numskipped += 3;
		}
		return true;
	}
	
	private boolean doFighters()
	{
		int amount;
		if (fighters != 0)
		{
			actions++;
            amount = fighters;
			System.out.println(amount);
            responseString += "MN";
            numskipped += 2;
            if (amount < 0)
            {
                responseString += "L";
                numskipped++;
            }
            else
			{    
                responseString += "T";
				numskipped++;
			}
            responseString += amount + "\n";
            numskipped++;
		}
		return true;
	}
	
	public void setPlanet(int p) 
	{ 
		planet = p;
	}
	public int getPlanet() { return planet;}
	
	
	public boolean hasActions()
	{
		boolean result = false;
		for (int i = 0; i < 3; i++)
		{
			if (products[i] == -999 && info.ti.getHoldContents(i) != 0 )
				result = true;
			else if (products[i] != 0 && products[i] != -999)
				result = true;
			if (colonists[i] != 0 && info.ti.getHoldContents(3) != 0 )
				result = true;	
			else if (colonists[i] != 0 && colonists[i] != -999)
				result = true;
				
		} 
		if (shields != 0)
			result = true;
		if (fighters != 0)
			result = true;
		return result;
	}
	
	public void getMaxProduct(int type) {products[type] = 999;}
	public void dropMaxProduct(int type) {products[type] = -999;}
	public void setProduct(int type, int amount) {products[type] = amount;}
	public int getProduct(int type) {return products[type];}
	
	public void getMaxColonists(int type) { colonists[type] = 999;}
	public void dropMaxColonists(int type) { colonists[type] = -999;}
	public void setColonists(int type, int amount) { colonists[type] = amount;}
	public int getColonists(int type) {return colonists[type];}
	
	public void dropEverything()
	{
		if (info.ti.getHoldContents(TraderInfo.COLONISTS) != 0)
		{
			dropMaxColonists(0);
		}
		System.out.println(info.ti.getHoldContents(TraderInfo.COLONISTS));
		for (int i = 0; i < 3; i++)
		{
			System.out.println(info.ti.getHoldContents(i));
			if (info.ti.getHoldContents(i) != 0)
			{
				dropMaxProduct(i);
			}
		}
	}
	
	public void setFighters(int amount) {fighters = amount;}
	public int getFighters() { return fighters;}
	
	public void setShields(int amount) { shields = amount;}
	public int getShields() { return shields;}
	
	
	public void mergeScript(PlanetActionScript pa)
	{
		
		for (int i = 0; i < 3; i++)
		{
			if (pa.getProduct(i) == -999 || getProduct(i) == -999)
			{
				dropMaxProduct(i);
			}
			else if (pa.getProduct(i) == 999 || getProduct(i) == 999)
			{
				getMaxProduct(i);
			}
			else
			{
				setProduct(i, (getProduct(i) + pa.getProduct(i)));
			}
			
			if ( pa.getColonists(i) == -999 || getColonists(i) == -999)
			{
				dropMaxColonists(i);
			}
			else if ( pa.getColonists(i) == 999 || getColonists(i) == 999)
			{
				getMaxColonists(i);
			}
			else
			{
				setColonists(i, (pa.getColonists(i) + getColonists(i)));
			}
		}
		setFighters(getFighters() + pa.getFighters());
		setShields(getShields() + pa.getShields());
		
	}
	public String toString()
	{
		String s = "";
		for (int i = 0; i < 3; i++)
		{
			s = s + i + " " + getProduct(i) + " " + getColonists(i);
		}
		return s;
	}
		

}    

class ColonistsFromTerraScript extends TWScript
{
    static int TERRA_EMPTY = 1000;
    boolean blockAtTerra;
    public ColonistsFromTerraScript()
    {
        blockAtTerra = false;
    }

    public ColonistsFromTerraScript(boolean bat)
    {
        blockAtTerra = bat;
		System.out.println("bat = " + bat);
    }

    public void executeScript(Yytoken initialToken)
    {   
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);            
            return;
        }

        if (info.getCS().number != 1)
        {  
            setExitStatus(FAILURE);            
            return;
        }

        writeResponse("L");

        if ((t = getNextToken()).id == Yytoken.LAND_PROMPT)
        {
            writeResponse("1\n");
            t = getNextToken();
        }

        if (t.id != Yytoken.TERRA_COLONISTS_LEFT)
        {  
            setExitStatus(FAILURE);            
            return;
        }       

        int colonists_left = ((Integer) t.args.elementAt(0)).intValue();

        if ((t = getNextToken()).id != Yytoken.COLONISTS_LT)
        {  
            setExitStatus(FAILURE);            
            return;
        }       



        if (info.ti.getHoldContents(TraderInfo.EMPTY) <= colonists_left)
        {        
            writeResponse("T\n");
			info.ti.setHoldContents(3,info.ti.getHoldContents(TraderInfo.EMPTY));
			
            getNextToken(Yytoken.MAIN_PROMPT, 1);        
        }
        else
        {
            if(!blockAtTerra)
                writeResponse(Integer.toString(colonists_left) + "\n");
            else
            {
				writeResponse("T0\n");
				getNextToken(Yytoken.MAIN_PROMPT,1);
                
                while (info.ti.getHoldContents(TraderInfo.EMPTY) > colonists_left)
                {
                    if(checkStopped())
                        return;
                    writeResponse("L");

                    if ((t = getNextToken()).id == Yytoken.LAND_PROMPT)
                    {
                        writeResponse("1\n");
                        t = getNextToken();
                    }

                    if (t.id != Yytoken.TERRA_COLONISTS_LEFT)
                    {  
                        setExitStatus(FAILURE);            
                        return;
                    }       

                    colonists_left = ((Integer) t.args.elementAt(0)).intValue();

                    if(info.ti.getHoldContents(TraderInfo.EMPTY) > colonists_left)
                    {
                        writeResponse("q");
                        t = getNextToken();
                        t = getNextToken();
                        if (t.id != Yytoken.MAIN_PROMPT)
                        {  
                            setExitStatus(FAILURE);            
                            return;
                        }
                    }
                    else
                        t = getNextToken();
                }
                writeResponse("T");            

                if ((t = getNextToken()).id != Yytoken.COLONISTS_LT_AMOUNT)
                {  
                    setExitStatus(FAILURE);            
                    return;

                } 
                info.ti.setHoldContents(3,info.ti.getHoldContents(TraderInfo.EMPTY));
				writeResponse("\n");

            }
            getNextToken();                
        }


    }
}


class RefuelScript extends TWScript
{
    int product;
    boolean goback;
    Sector chosenSector = null;


    public RefuelScript(int p, boolean r)
    {
        product = p;
        goback = r;
        chosenSector = null;
    }

    public RefuelScript(int s, int p, boolean r)
    {
        product = p;
        goback = r;
        chosenSector = info.getSector(s);
    }


    public void executeScript(Yytoken initialToken)
    {
        helper.doUpdate(true);
        getNextToken();
        getNextToken();

        if (info.ti.getHolds() == info.ti.getHoldContents(product))
        {
            return;
        }

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);            
            return;
        }

        int orig = info.getCS().number;

       int trade[] = {0,0,0};
       trade[product] = -1;
        if ((chosenSector != null && chosenSector.number != info.getCS().number) ||  info.getCS().port == null || info.getCS().port.getTransactionType(product) != Port.SELL || info.ti.isBusted(info.getCS()) || info.ti.getHolds() - info.ti.getHoldContents(product) > info.getCS().port.getProductAmount(product))
        {                         
            Sector t = null;
            if (chosenSector != null)
                t = chosenSector;
            else
                t = getNearestPort();

            if (t == null)
            {
                setExitStatus(FAILURE);
                return;
            }


            if (callScript(generateMoveScript(t.number)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }

            if (callScript(generateLeaveFightersScript(1,true, LeaveFightersScript.TOLL)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }
        }

        TWScript ps = generateTradeScript(trade, false);
        if (callScript(ps).id != Yytoken.MAIN_PROMPT || ps.getExitStatus() == FAILURE)
        {
            //fails if the ship is full
            //            setExitStatus(FAILURE);
            //return;
        }

        if (goback)
        {
            if (callScript(generateMoveScript(orig)).id != Yytoken.MAIN_PROMPT)
            {
                setExitStatus(FAILURE);
                return;
            }
        }


   }
    
   Sector getNearestPort()
   {
       int np[] = {2,2,2,};
       np[product] = Port.SELL;

   
        Sector t = null;
        
        Vector v = info.getNearestPorts(info.getCS(), 7, np);
        if (v.size() == 0)
        {
            return null;
        }

        for (int tcounter = 0; tcounter < v.size() && t == null; tcounter++)
        {
            Sector tt = (Sector) ((Object[]) v.elementAt(tcounter))[1];
            if (info.ti.getHolds() - info.ti.getHoldContents(product) <= tt.port.getProductAmount(product))
            {
                //check to make sure it is two way
                //THIS NEEDS TO BE ANOTHER FUNCTION
                Vector q = tt.getWarps(info);
                boolean sfound = false;
                int hopnum = 0;
                int stagecounter[] = new int[7];
                stagecounter[0] = q.size();
                int chscounter = 0;
                while (q.size() > 0 && !sfound && hopnum < 7)
                {
                    Sector ts = (Sector) q.elementAt(0);
                    if (ts.number == info.getCS().number)
                        sfound = true;
                    else
                        {
                        if (hopnum < 6)
                            {
                            System.out.println("Adding Sector " + ts);
                            Vector tq = ts.getWarps(info);
                            stagecounter[hopnum + 1] += tq.size();
                            for (int tqcount = 0; tqcount < tq.size(); tqcount++)
                                q.addElement(tq.elementAt(tqcount));
                            chscounter++;
                            if (chscounter == stagecounter[hopnum])
                            {
                                hopnum++;
                                chscounter = 0;
                            }
    
                        }
                    }				
                    q.removeElementAt(0);
                }

                if (sfound)
                    t = tt;
            }
        }
    
        return t;    
    }
    
    
}

class JettisonScript extends TWScript
{
    JettisonScript()
    {
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("j");
        getNextToken();        //we don't have to check, because this is ALWAYS the same.

        writeResponse("y");
        getNextToken();
    }
}	


class UpgradePortScript extends TWScript
{
	int type, amount;
    UpgradePortScript(int type, int amount)
    {
		this.type = type;
		this.amount = amount;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        writeResponse("o"+(type + 1));
		t = getNextToken();
		if (t.id != Yytoken.UPGRADE_AMOUNT)
		{
			setExitStatus(FAILURE);
			return;
		}
		Integer i = (Integer) t.args.elementAt(0);
    	if (amount > i.intValue())
		{
			writeResponse("0\n");
			setExitStatus(FAILURE);
			return;
		}
		else
		{
			writeResponse(amount + "\nq");
			getNextToken();
		}
	}
}	

	
class ShipExamineScript extends TWScript
{
    ShipExamineScript()
    {
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;
		
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
		info.clearShipTypes();
        writeResponse("cc");
		helper.setShipExamine(0);
       	t = getNextToken();
		boolean first = true;
		do
		{
			if (first)
			{
				writeResponse("?");
				first = false;
			}
			t = getNextToken();
			if (t.id != Yytoken.SHIP_EXAMINE)
			{
				setExitStatus(FAILURE);
				return;
			}
			System.out.println("here");

			if (t.args != null)
			{
				Vector v = (Vector)t.args.clone();
				for (int i = 0; i < v.size(); i++)
				{
					int num = info.getShipTypesSize();
					
					String c = (String) v.elementAt(i);
					writeResponse(c);
					t = getNextToken();
					if (t.id != Yytoken.SHIP_EXAMINE)
					{
						setExitStatus(FAILURE);
						return;
					}
					
					int numb = info.getShipTypesSize();
					
					if (num == numb)
					{	//Not a new ship where repeating
						//so exit.
						writeResponse("qq");
						getNextToken();
						return;
					}
				}
			}
			if (info.getMultiShipPages())
			{
				writeResponse("+");
			}
		}while(info.getMultiShipPages());
    	//helper.setShipExamine(1);
		writeResponse("qq");
		getNextToken();	
	}


}
	
	
class EprobeScript extends TWScript
{
    int dest;
    static int NOPROBES = 1101;
    static int PROBEDEST = 1102;
    static int LAUNCHABORT = 1103;
	static int CLEARAVOIDS = 1104;

    EprobeScript(int destination)
    {
        dest = destination;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;


        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        writeResponse("E");

            t= getNextToken();

        if (t.id == Yytoken.NO_PROBES)
        {
            setExitStatus(NOPROBES);
            getNextToken();
            return;
        }	

        writeResponse(dest + "\n");

            t = getNextToken();

        if (t.id == Yytoken.PROBE_DESTROYED)
        {
            setExitStatus(PROBEDEST);
            getNextToken();
            return;
        }
        else if (t.id == Yytoken.LAUNCH_ABORT)
        {
            setExitStatus(LAUNCHABORT);
            getNextToken();
            return;
        }
        else if (t.id == Yytoken.PROBE_CBYS)
        {
            // probe made it to destination.
        }
        else if (t.id == Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
        }
		else if (t.id == Yytoken.CLEAR_AVOIDS)
		{
			writeResponse("n");
			getNextToken();
			//setExitStatus(CLEARAVOIDS);
			//client.showMessageBox("All paths out off this sector are blocked!", TWClient.OK);
		}
        getNextToken();
    }
}

class PClassPortScript extends TWScript
{
    int holds, fighters, shields;
    boolean atStardock = false;

    PClassPortScript(int holds, int fighters, int shields, boolean atStardock)
    {
        this.holds = holds;
        this.fighters = fighters;
        this.shields = shields;
        this.atStardock = atStardock;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;
		System.out.println(fighters);
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("p");

        if ((t = getNextToken()).id != Yytoken.PORT_PROMPT)
        {  
            setExitStatus(FAILURE);            
            return;
        }
        if (atStardock)
        {
            writeResponse("S");
            
            writeResponse("S");
            t = getNextToken();
			t = getNextToken();
            writeResponse("P");
        }
        else
        {
            writeResponse("T");	
        }

        if ((t = getNextToken()).id != Yytoken.PCLASS)
        {  
            setExitStatus(FAILURE);            
            return;
        }

        if (holds != 0)
        {
            writeResponse("A");
            if ((t = getNextToken()).id != Yytoken.SDHOLDS)
            {  
                setExitStatus(FAILURE);            
                return;
            }

            if(holds > info.ti.getTempSectorValue())
            {
                setExitStatus(FAILURE);
                writeResponse("0\n");
                client.showMessageBox("Unable to purchase " + holds + " holds", TWClient.OK);			
                getNextToken();
                quitDock(atStardock);
                return;
            }
            int buyHolds = holds;
            if(holds == -1)
                buyHolds = info.ti.getTempSectorValue();
            writeResponse(buyHolds + "\n");

                t = getNextToken();
            if (t.id == Yytoken.HOLDS_CONFIRM)
            {  
                writeResponse("Y");
                if ((t = getNextToken()).id != Yytoken.PCLASS)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
            }
            else if (t.id != Yytoken.PCLASS)
            {
                setExitStatus(FAILURE);            
                return;
            }	 
        }
        if (fighters != 0)
        {
            writeResponse("b");
            if ((t = getNextToken()).id != Yytoken.SDFIGHTERS)
            {  
                setExitStatus(FAILURE);            
                return;
            }
			int maxBuy = ((Integer)t.args.elementAt(0)).intValue();
			System.out.println(maxBuy);
			
            if(fighters > maxBuy)
            {
                setExitStatus(FAILURE);
                writeResponse("0\n");
                client.showMessageBox("Unable to purchase " + fighters + " fighters", TWClient.OK);			
				
                getNextToken();
                quitDock(atStardock);
                return;
            }
            int buyf = fighters;
            if(fighters == -1)
                buyf = info.ti.getTempSectorValue();
            writeResponse(buyf + "\n");
            if ((t = getNextToken()).id != Yytoken.PCLASS)
            {  
                setExitStatus(FAILURE);            
                return;
            }
        }
        if (shields != 0)
        {
            writeResponse("c");
            if ((t = getNextToken()).id != Yytoken.SDSHIELDS)
            {  
                setExitStatus(FAILURE);            
                return;
            }
            int maxBuy = ((Integer)t.args.elementAt(0)).intValue();
			System.out.println(maxBuy);
            if(shields > maxBuy)
            {
                setExitStatus(FAILURE);
                writeResponse("0\n");
                client.showMessageBox("Unable to purchase " + shields + " shields", TWClient.OK);			
                getNextToken();
                quitDock(atStardock);
                return;
            }
            int buys = shields;
            if(shields == -1)
                buys = info.ti.getTempSectorValue();
            writeResponse(buys + "\n");

            if ((t = getNextToken()).id != Yytoken.PCLASS)
            {  
                setExitStatus(FAILURE);            
                return;
            }
        }
        if (atStardock)
        {
            writeResponse("Q");
            if ((t = getNextToken()).id != Yytoken.SHIPYARD)
            {  
                setExitStatus(FAILURE);            
                return;
            }
            writeResponse("Q");
            if ((t = getNextToken()).id != Yytoken.STARDOCK)
            {  
                setExitStatus(FAILURE);            
                return;
            }
        }
        writeResponse("Q");
        if ((t = getNextToken()).id != Yytoken.MAIN_PROMPT)
        {  
            setExitStatus(FAILURE);            
            return;
        }

    }

    private void quitDock(boolean atSD)
    {
        if (atSD)
        {
            writeResponse("Q");
            getNextToken();			
            writeResponse("Q");
            getNextToken();
        }
        writeResponse("Q");
        getNextToken();
    }
}

class HardwareBuyScript extends TWScript
{


    public static int EPROBES = 1;
    public static int ATOMICS = 2;
    public static int G_TORPS = 3;
    public static int P_TORPS = 4;

    int amounts[];
    int actions[];

    public HardwareBuyScript(int act[], int amts[])
    { 
        actions = (int[]) act.clone();    
        amounts = (int[]) amts.clone();
    }


    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);            
            return;
        }

        Sector c = info.getCS();

        if(c.number != info.getSD())
        {
            setExitStatus(FAILURE);
            return;
        }
       
		writeResponse("psh");
        getNextToken(Yytoken.HARDWARE, 2);  
        int tAmt = 0;
        for (int counter = 0; counter < actions.length; counter++)
        {
            switch (actions[counter])
            {
            case 0:
                break;
            case 1:			   
                writeResponse("e");
                if ((t = getNextToken()).id != Yytoken.EPROBE_BUY)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                tAmt = ((Integer)t.args.elementAt(0)).intValue();
                if (!(tAmt >= amounts[counter]))
                {
                    setExitStatus(FAILURE);
                    exitHW();
					return;
                }
                writeResponse(amounts[counter]+"\n");
                if ((t = getNextToken()).id != Yytoken.HARDWARE)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }


                break;
            case 2:
                writeResponse("a");
                if ((t = getNextToken()).id != Yytoken.ATOMIC)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                tAmt = ((Integer)t.args.elementAt(0)).intValue();
                if (!(tAmt >= amounts[counter]))
                {
                    setExitStatus(FAILURE);
                    exitHW();
                }
                writeResponse(amounts[counter]+"\n");
                if ((t = getNextToken()).id != Yytoken.HARDWARE)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                break;

            case 3:
                writeResponse("t");
                if ((t = getNextToken()).id != Yytoken.GENESIS)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                tAmt = ((Integer)t.args.elementAt(0)).intValue();
                if (!(tAmt >= amounts[counter]))
                {
                    setExitStatus(FAILURE);
                    exitHW();
                }
                writeResponse(amounts[counter]+"\n");
                if ((t = getNextToken()).id != Yytoken.HARDWARE)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                break;

            case 4:
                writeResponse("p");
                if ((t = getNextToken()).id != Yytoken.PTORP_BUY)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                tAmt = ((Integer)t.args.elementAt(0)).intValue();
                if (!(tAmt >= amounts[counter]))
                {
                    setExitStatus(FAILURE);
                    exitHW();
                }
                writeResponse(amounts[counter]+"\n");
                if ((t = getNextToken()).id != Yytoken.HARDWARE)
                {  
                    setExitStatus(FAILURE);            
                    return;
                }
                break;

            }           
        }
        writeResponse("q");
        if ((t = getNextToken()).id != Yytoken.STARDOCK)
        {  
            setExitStatus(FAILURE);            
            return;
        }
        writeResponse("q");
        if ((t = getNextToken()).id != Yytoken.MAIN_PROMPT)
        {  
            setExitStatus(FAILURE);            
            return;
        }


    }   
    private void exitHW()
    {
        Yytoken t;
        client.showMessageBox("Can not buy specified quantity", TWClient.OK);
        writeResponse("0\nqq");
		getNextToken();
		getNextToken();
		getNextToken();
       	return;
    } 

}
class BuyShipScript extends TWScript
{

    boolean buyNewShip;
    char shipLetter;
    boolean personalShip;
    String password;
    String shipName;
	String shipType;

    public BuyShipScript()
    {
    	TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();		
    	shipType= (String) opmanager.getOptionValue("REFURB");
	
        shipLetter = 'h';
        buyNewShip = true;
        personalShip = true;
        shipName = "Get J-twat today!";
        password = "";
    }

    public BuyShipScript(String sT, boolean bNS, boolean pS, String sN, String pw)
    {
        shipLetter = 'h';
        shipType = sT;
		buyNewShip = bNS;
        personalShip = pS;
        shipName = sN;
        password = pw;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);            
            return;
        }

        Sector c = info.getCS();

        if(c.number != info.getSD())
        {
            setExitStatus(FAILURE);
            return;
        }
        helper.handlePauses(false);
        
        writeResponse("pssb");
		getNextToken();
		getNextToken();
		getNextToken();
		getNextToken();
        if (buyNewShip)
        {
            writeResponse("ny");
        }
        else
        {
            writeResponse("y");
            writeResponse("y");
        }

        helper.setShipExamine(0);
		
		getNextToken();
		writeResponse("?");
		getNextToken();
		helper.setShipExamine(1);
		
		Vector tv = (Vector) info.getAllShipTypes();
		int nt = 0;
		if ( tv.size() != 0)
		{
			nt = info.getShipTypeNumber(shipType);			
			ShipType ship = info.getShipType(nt);
			shipLetter = ship.catalog.charAt(0);
		}

        char data[] = {shipLetter};
        writeResponseWait(new String(data),0);

        writeResponseWait("y");
        
        //there should be a check to see if we have enough cash
        
        if (info.ti.getOnCorp())
        {
            if(!personalShip)
            {
                writeResponseWait("c",0);
            }
            else
            {
                writeResponseWait("p",0);
            }
        }
        
//        if (!getNextToken(Yytoken.SHIP_NAME))
//        {            
//            setExitStatus(FAILURE);            
//            return;
//        }
        
        writeResponseWait(shipName + "\n");
        if (password != "")
        {
            writeResponseWait("y" + password + "\n");
        }
        else
        {
            writeResponseWait("n");
        }

        //handle the pause
		
        if (buyNewShip)
            writeResponseWait("\n", 0);
        

        writeResponseWait("qq", 2);
        getNextToken(Yytoken.MAIN_PROMPT);
        
        helper.handlePauses(true);
        
    }
}


      
class PlanetTradeScript extends TWScript
{
    int amount[];
    int staticamount[];
    boolean haggle = true;
    boolean forceTrade = true;
	boolean overPay = false;	
	boolean planetTrade = false;
	int planetNumber = -1;
	
    PlanetTradeScript(int a[], int pn)
    {
        this(a, true, true, pn);
    }

    PlanetTradeScript(int a[], boolean h, int pn)
    {
        this(a, h, true, pn);
    }       

    PlanetTradeScript(int a[], boolean h, boolean f, int pn)
    {
        amount = (int[]) a.clone();
        staticamount = (int[]) a.clone();
        haggle = h;
        forceTrade = f;
		planetNumber = pn;
    }


	PlanetTradeScript(boolean o, int a[], int pn)
	{	
		amount = (int[]) a.clone();
		staticamount = (int[]) a.clone();
		haggle = false;
		forceTrade = false;
		overPay = true;
		planetNumber = pn;
	}
	
    public void executeScript(Yytoken initialToken)
    {
        Yytoken t1, t2, t3;
		if (planetNumber == -1 || planetNumber == 0)
		{
			setExitStatus(FAILURE);
			System.out.println("invalid planet number");
			return;
		}
        int productType = -1;

            boolean lostBid = false;
        int secondAmount[] = new int[3];

        if (amount == null)
            return;

            amount = (int[]) staticamount.clone();

        //port        
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        writeResponse("p");

        //trade                
        if (getNextToken().id != Yytoken.PORT_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }     
		writeResponse("n");
		if (getNextToken().id != Yytoken.NEG_PLANET)
        {
            setExitStatus(FAILURE);
            return;
        }
		writeResponse(planetNumber + "\n");
		t1 = getNextToken();
		if (t1.id != Yytoken.TRANSACTION_AMOUNT)
		{
			setExitStatus(FAILURE);
            return;
		}
            
        //now do all the transactions presented to us       
        while (t1.id == Yytoken.TRANSACTION_AMOUNT && !checkStopped())
        {    
            if (productType != -1)
            {
                amount[productType] = 0; //we just did this product, so set it to 0
            }

            productType = ((Integer)t1.args.elementAt(0)).intValue();

            if (amount[productType] == 0)
            {
                writeResponse("0\n");
                t1 = getNextToken();                
            }
            else
            {
                int offeredAmount = ((Integer)t1.args.elementAt(2)).intValue();              
                if (amount[productType] == -1)
                {
                    writeResponse("\n"); //later do values
                    amount[productType] = offeredAmount;                  
                }
                else
                {
                    if (offeredAmount < amount[productType])
                        amount[productType] = offeredAmount;
                    writeResponse(Integer.toString(amount[productType]) + "\n");
                }

                double pricePercent = 0.96; //starting offering percent
                
				boolean buy = ((Boolean) t1.args.elementAt(1)).booleanValue();                

                    t2 = getNextToken(); //as long as there aren't any screw ups, this is always OFFER_AMOUNT
                if (haggle)
                {
                    int initOffer = ((Integer) t2.args.elementAt(0)).intValue();                                                                
                    int yourOffer;
                    if (buy)
                        yourOffer = (int) (((double) initOffer) * pricePercent);
                    else
                        yourOffer = (int) (((double) initOffer) / pricePercent);                    
                    writeResponse(Integer.toString(yourOffer) + "\n");    

                    while ((t1 = getNextToken()).id == Yytoken.OFFER_AMOUNT && !checkStopped())
                    {
                        pricePercent += 0.01;
                        if (buy)
                            yourOffer = (int) (((double) initOffer) * pricePercent);
                        else
                            yourOffer = (int) (((double) initOffer) / pricePercent);                    
                        writeResponse(Integer.toString(yourOffer) + "\n");    
                    }          

                    if (t1.id == Yytoken.NOT_INTERESTED)
                    {
                        //if we lost the bid, then we don't make any more sales
                        if (forceTrade)
                        {
                            lostBid = true;
                            for (int counter = 0; counter < 3; counter++)
                            {
                                secondAmount[counter] = amount[counter];
                                amount[counter] = 0;
                            }
                        }
                        t1 = getNextToken();
                    }                       
                }
				else if (overPay)
				{
					pricePercent = 1.40;
					int initOffer = ((Integer) t2.args.elementAt(0)).intValue();                                                              
					int yourOffer;
					if (buy)
					    yourOffer = (int) (((double) initOffer) * pricePercent);
					else
					    yourOffer = (int) (((double) initOffer) / pricePercent);                    
					writeResponse(Integer.toString(yourOffer) + "\n");    

					while ((t1 = getNextToken()).id == Yytoken.OFFER_AMOUNT && !checkStopped())
					{
					    pricePercent -= 0.01;
					    if (buy)
					        yourOffer = (int) (((double) initOffer) * pricePercent);
					    else
					        yourOffer = (int) (((double) initOffer) / pricePercent);                    
					    writeResponse(Integer.toString(yourOffer) + "\n");    
					}          

					if (t1.id == Yytoken.NOT_INTERESTED)
					{
					    //if we lost the bid, then we don't make any more sales
					    if (forceTrade)
					    {
					        lostBid = true;
					        for (int counter = 0; counter < 3; counter++)
					        {
					            secondAmount[counter] = amount[counter];
					            amount[counter] = 0;
					        }
					    }
					    t1 = getNextToken();
					}                       
						
				}
                else
                {
                    writeResponse("\n");
                    t1 = getNextToken();
                }
            }    

        }    

        if (lostBid && !checkStopped())
        {
            //if we lost the bid, recursively call this until we don't lose
            callScript(new PlanetTradeScript(secondAmount, true, true, planetNumber));
        }

        if (productType == -1)
            setExitStatus(FAILURE);

    }              
}



class PlanetTeleportScript extends TWScript
{
    int planet;
    int dest;
    PlanetTeleportScript(int planetNum, int dest)
    {
        planet = planetNum;
        this.dest = dest;
    }

    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;

        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        writeResponse("l");

        t = getNextToken();
        if (t.id == Yytoken.LAND_PROMPT)  //we need to type in a planet number
        {
            writeResponse(planet + "\n");
            t = getNextToken();            
            if (t.id != Yytoken.PLANET_PROMPT) //whoops, that planet isn't there
            {
                writeResponse("Q\n");
                setExitStatus(FAILURE);            
                return;
            }           
        }
        else if (t.id != Yytoken.PLANET_PROMPT)  //no planet in the sector
        {
            setExitStatus(FAILURE);            
            return;
        }
        writeResponse("c");
        t = getNextToken();
        if (t.id != Yytoken.CITADEL_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
        writeResponse("b" + dest + "\n");
        t = getNextToken();
        if (t.id != Yytoken.SECTOR_HOPS)
        {
            setExitStatus(FAILURE);
            return;
        }
        t = getNextToken();
        if (t.id == Yytoken.ENGAGE_TRANSWARP_CONFIRM)
        {
            writeResponse("y");
            t = getNextToken();
            if (t.id == Yytoken.MAIN_PROMPT)
            {
                setExitStatus(SUCCESS);
                return;
            }
            else
            {
                setExitStatus(FAILURE);
                return;
            }
        }
        else if (t.id ==Yytoken.BLIND_TRANSWARP_CIT)
        {
            // no ftrs/fed comm
            setExitStatus(FAILURE);
            return;
        }
        else
        {
            setExitStatus(FAILURE);
            return;
        }

    }
}	
   



class ShipAttackScript extends TWScript
{	// This script is somewhat limited by tradewars messenging.
	// You can't be sure if you have failed to defeat your oponet 
	// of if you have destroyed their ship in certain situations.
	// till this is solved any "Capture" scripts will have to operate
	// at a higher level.
	String name;
	int amount;
	boolean isTrader;
	ShipType yours;
	ShipType theirs;
	
	Vector players;
	Vector ships;
	Vector aliens;
	Vector feds;
	
	int UNKNOWN = 3;
	int SHIPDESTROYED = 4;
	int SHIPCAPTURED = 5;

	//113 [[Guwe Qoocif, Merchant Cruiser, 180, 7615]] [Attack Guwe Qoocif's Merchant Cruiser (180-7,615) (Y/N) ] 	//113 [[po3, unmanned Merchant Cruiser, 139, 0]] [Attack po3's unmanned Merchant Cruiser (139-0) (Y/N) ]
	
	ShipAttackScript(String name, int amount, boolean manned, ShipType yours, ShipType theirs)
	{//Attacking a ship. Taking into a account combat scanners
		this.name = name;
		this.amount = amount;
		isTrader = manned;
		this.yours = yours;
		this.theirs = theirs;
	}
	
	ShipAttackScript(String name, int amount, boolean manned)
	{//Attacking a ship, manned or unmanned. DON"T USE YET
		this.name = name;
		this.amount = amount;
		isTrader = manned;
	}
	
	ShipAttackScript(String name, int amount)
	{//attacking trader ONLY . DON"T USE YET
		this.name = name;
		this.amount = amount;
		isTrader = true;
	}
					
	
    public void executeScript(Yytoken initialToken)
    {
        Yytoken t;
		String tempName;
		String tempShip;
		int yourFtrs = 0;
		int theirFtrs = 0;
		System.out.println("here?");
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }
		Vector v = (Vector)info.getAllShipTypes();
		if (v.size() == 0)
		{
			client.showMessageBox("This script requires ship database information", TWClient.OK);
			setExitStatus(FAILURE);
			return;
		}

		int persFtrs = info.ti.getFighters();
		if (persFtrs < amount)
		{
			setExitStatus(FAILURE);
			return;
		}
		
				
		
		writeResponse("a");
		
		t = getNextToken();
		if (t.id != Yytoken.ATTACK_WHO)
		{
			setExitStatus(FAILURE);
			return;
		}
		
		while (t.id == Yytoken.ATTACK_WHO)
		{
			tempName = (String)t.args.elementAt(0);
			tempShip = (String)t.args.elementAt(1);
			if (tempName.equals(name))
			{
				if (tempShip.indexOf("unmanned") != -1 && isTrader == true)
				{
					writeResponse("n");
					t = getNextToken();
					System.out.println("After trader, this is a ship");
				}
				else if (tempShip.indexOf("unmanned") == -1 && isTrader == false)
				{
					writeResponse("n");
					t = getNextToken();
					System.out.println("This isn't a ship, after trader");
				}
				else if (tempShip.indexOf("unmanned") != -1 && isTrader == false)
				{
					System.out.println("this is a ship, we want ships");
					if (tempShip.indexOf(theirs.className) != -1)
					{
						System.out.println("this is our ship!");
						tempShip = (String)t.args.elementAt(1);
						Integer tint = (Integer) t.args.elementAt(2);
						yourFtrs = tint.intValue();
						tint = (Integer)t.args.elementAt(3);
						theirFtrs = tint.intValue();
						if (yourFtrs < amount)
						{
							setExitStatus(FAILURE);
							return;
						}
						writeResponse("y");
						t= getNextToken();
					}
					else
					{
						System.out.println("their ship, wrong class");
						writeResponse("n");
						t = getNextToken();
					}
				}
				else
				{
					System.out.println("This is our trader!");
					tempShip = (String)t.args.elementAt(1);
					Integer tint = (Integer) t.args.elementAt(2);
					yourFtrs = tint.intValue();
					tint = (Integer)t.args.elementAt(3);
					theirFtrs = tint.intValue();
					if (yourFtrs < amount)
					{
						setExitStatus(FAILURE);
						return;
					}
					writeResponse("y");
					t = getNextToken();
				}
			}
			else
			{
				writeResponse("n");
				t = getNextToken();
			}
		}
		System.out.println("A");

		if (t.id != Yytoken.ATTACK_AMOUNT)
		{
			System.out.println(t);
			setExitStatus(FAILURE);
			return;
		}
	
		if (yours != null && (info.ti.getShieldsScan() != -1))
		{	//use scanners. Will add the adjusted ftrs to amount to attack
			amount = getAmount(amount,theirFtrs);
			if(amount > yours.fightersPerAttack)
				amount = yours.fightersPerAttack;
			else if (amount > yourFtrs)
				amount = yourFtrs;	
			info.ti.setShieldsScan(-1);	
		}
		
		writeResponse(amount + "\n");
		
		t = getNextToken();
		if (t.id == Yytoken.SAFETY_OVERRIDE)
		{
			setExitStatus(FAILURE);
			return;
		}
		else if (t.id == Yytoken.FTRS_YOU_LOST)
		{
			System.out.println("on target");
		}
		else
		{
			System.out.println("unexpected token A");
			setExitStatus(FAILURE);
			return;
		}
		
		t = getNextToken();
		if (t.id == Yytoken.ENEMY_FTR_DESTROYED)
		{ //warped out. or didn't die anyway/ic possiable.
			getNextToken();
			setExitStatus(UNKNOWN);
			return;
		}
		else if (t.id == Yytoken.SHIP_DESTROYED)
		{
			getNextToken();
			setExitStatus(SHIPDESTROYED);
			return;
		}
		else if (t.id == Yytoken.SHIP_CAPTURED)
		{	
			getNextToken();
			setExitStatus(SHIPCAPTURED);
			return;
		}
		/*else if (t.id == Yytoken.COMBAT_WON)
		{	//not always occuring
			if (t.id == Yytoken.SHIP_DESTROYED)
			{
				getNextToken();
				setExitStatus(SHIPDESTROYED);
				return;
			}
			else if (t.id == Yytoken.SHIP_CAPTURED)
			{
				getNextToken();
				setExitStatus(SHIPCAPTURED);
				return;
			}
		}*/
		else if (isTrader == false)
		{	//damn twars messenging bug!!
			
			setExitStatus(SHIPDESTROYED);
			return;
		}
		else if (t.id == Yytoken.MAIN_PROMPT)
		{
			setExitStatus(UNKNOWN);
			return;			
		}
		
	}
	
	private int getAmount(int amount, int theirFtrs)
	{
		Float f = new Float(0.0);
		int shieldsAmt = theirs.shields * info.ti.getShieldsScan();
		Integer tInt = new Integer(shieldsAmt);
		float result = ((theirs.defense * tInt.floatValue())/yours.offense)/100;
		Float res = new Float(result);
		if(isTrader)
			return (amount + res.intValue());
		else
			return (amount + (res.intValue()/2));
	}
	
}	

//this is a "smart scan".  It scans if there are unexplored sectors, or interesting densities
class ScanScript extends TWScript
{
    public ScanScript()
    {
    }
    
    public void executeScript(Yytoken initialToken)
    {
        boolean doHolo = false;
        
        //scan can be called from an autopilot prompt or the main prompt
        int prompt = initialToken.id;
        
        if (info.ti.getScanners() == 0)
            return;
        
        //first check if there are any unvisited sectors.  if true, do a scan.
        if (info.ti.getScanners() == TraderInfo.HOLO)
        {
            Vector w = info.getCS().getWarps(info);
    
            for (int counter = 0; counter < w.size() && !doHolo; counter++)
            {   
                if (!((Sector) w.elementAt(counter)).getVisited())       
                    doHolo = true;
            }   
        }
        
        //no scanner/no unvisiteds.  Do a density.
        if (!doHolo)
        {
            writeResponseWait("s");
            if (info.ti.getScanners() == TraderInfo.HOLO)
                writeResponseWait("d");
            getNextToken(prompt);        

            Vector w = info.getCS().getWarps(info);
    
            for (int counter = 0; counter < w.size() && !doHolo; counter++)
            {   
                Sector s = (Sector) w.elementAt(counter);
                if (s.getDensityScan() > 500 && s.number > 10 && s.number != info.getSD())
                {
                    doHolo = (info.ti.getScanners() == TraderInfo.HOLO); //do a holoscan if we have one                       
                }
            }
        }

        if (doHolo)
        {
            writeResponseWait("sh", 2);
            getNextToken(prompt);
        }
    }
}
