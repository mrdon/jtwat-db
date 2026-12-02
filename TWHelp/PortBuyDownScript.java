


package TWHelp;

import java.awt.*;

public class PortBuyDownScript extends TWScript
{       
    public static String getName() {return "Port Buy Down Script";}        
    static public String getCategory() {return "Planet";}    
	public String getHelpString()
    {
        return "Will buy X amount of product from a port and place it onto the desired planet in the current sector. You can haggle for best or worst price. Useful for those games with mega robbing enabled.";
    }
    int amount[];
	//int a[];
	//int args[][];
    int loops;
	int planetNum;
	boolean haggle;
	boolean overPay;    
    boolean noHaggle;
	
	TWScript pa;
	
    public PortBuyDownScript()
    {
       	haggle = overPay = noHaggle = false;
    }

    public void executeScript(Yytoken initialToken)
    {
        
		System.out.println(amount);
		System.out.println("ere");
        if (amount == null)
            return;
	System.out.println("ere");
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            System.out.println("Main prompt please!");
            setExitStatus(FAILURE);
            return;
        }
        	System.out.println("ere");

        //make sure we both have ports
        if (info.getCS().port == null)
        {
            System.out.println("wrong port");
            setExitStatus(FAILURE);
            return;
        }
	System.out.println("ere");
     	TWScript tws = generateTradeScript((int[]) amount.clone(), false);	
		
	System.out.println("ere");		
		for (int i = 0; i < loops; i++)
		{
			if(noHaggle)
				tws = generateTradeScript((int[]) amount.clone(), false);
			else if(haggle)
				tws = generateTradeScript((int[]) amount.clone(), true);
			else if(overPay)
				tws = generateTradeScript(true, (int[]) amount.clone());
		System.out.println("ere");		
			callScript(tws);
        	System.out.println("ere");
			if ((tws.getExitStatus() != SUCCESS) || checkStopped())
			{
				setExitStatus(FAILURE);
				return;
			}	
			
			System.out.println("ere");
			callScript(pa);
			if ((pa.getExitStatus() != SUCCESS) || checkStopped())
			{
				setExitStatus(FAILURE);
				return;
			}			
		}
		
	
	}
    Checkbox fuel, org, equip, overPaycb, hagglecb, noHagglecb;
	TextField prodamt, planNum;
    public Component getDialog()
    {
        Panel mainp = new Panel();
        mainp.setLayout(new GridLayout(4,1));

        Panel p = new Panel(new GridLayout(4,1));
        p.add(new Label("What product do you wish to buy"));
        CheckboxGroup cbg = new CheckboxGroup();
			
        fuel = new Checkbox("Fuel ore", cbg, false);
		org = new Checkbox("Organics",cbg,false);
		equip = new Checkbox("Equipment",cbg,true);
		p.add(fuel);
		p.add(org);
		p.add(equip);
		mainp.add(p);
		
		
		p = new Panel(new GridLayout(4,1));
		p.add(new Label("How should we haggle?"));
		CheckboxGroup cbg2 = new CheckboxGroup();
		overPaycb = new Checkbox("Haggle for worst price", cbg2, true);
		hagglecb = new Checkbox("Haggle for best price", cbg2, false);
        noHagglecb = new Checkbox("Don't Haggle", cbg2, false);
        p.add(overPaycb);
		p.add(hagglecb);
		p.add(noHagglecb);
		mainp.add(p);
		
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("How much of the product should we buy?"));
		prodamt = new TextField("0", 7);
		p.add(prodamt);
		mainp.add(p);
		
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Which planet do you want to leave the product on?"));
		planNum = new TextField("0", 7);
		p.add(planNum);
		mainp.add(p);
		mainp.setSize(300,350);


        return mainp;
    }

    public boolean evaluateDialog()
    {    
	
	
		amount = new int[3];
    	amount[0] = amount[1] = amount[2] = 0;
		if ((planetNum = processInteger(planNum.getText(),"planet number")) == -1)
			return false;
		
		pa = generatePlanetActionScript(planetNum);
    	
       	if (fuel.getState())
		{
			amount[0] = -1;
			((PlanetActionScript)pa).dropMaxProduct(0);
		}
		else if (org.getState())
		{
				amount[1] = -1;
				((PlanetActionScript)pa).dropMaxProduct(1);
		}
		else if (equip.getState())
		{
			amount[2] = -1;
			((PlanetActionScript)pa).dropMaxProduct(2);
		}
		if(overPaycb.getState())
			overPay = true;
		else if(hagglecb.getState())
			haggle = true;
		else if (noHagglecb.getState())
			noHaggle = true;
		
		int temp;
		if ((temp = processInteger(prodamt.getText(),"product amount")) == -1)
			return false;
		loops = (int) (temp/info.ti.getHolds());
		
		
        return true;
    }


}    
    

     
  