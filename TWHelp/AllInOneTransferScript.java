

package TWHelp;

import java.awt.*;
import java.awt.event.*;

public class AllInOneTransferScript extends TWScript implements ActionListener, ItemListener
{
    public static String getName() {return "All In One Mover";}    
    static public String getCategory() {return "Planet";}
	public String getHelpString()
    {
        return "No help on this topic.";
    }
    
	int amountOne, amountTwo, fromOne, fromTwo, tooOne, tooTwo;
    boolean sameSector = true;
	int move1, move2;
    
	int loops , maxLoops;
	
	PlanetActionScript pa1, pa2, pa3, pa4, temp;
	
    public void executeScript(Yytoken initialToken)
    {
		boolean first = true;
		loops = 0;
		
		
		while (!checkStopped() & checkLoops())
		{
			loops++;
			if (sameSector)	
			{
			
				if (pa4 != null)
				{
					if (first && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
					{
						temp = new PlanetActionScript(((PlanetActionScript)pa4).getPlanet());
						((PlanetActionScript)temp).dropEverything();
						if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return;
			            }
	//getNextToken();
					}
					
					if (callScript(pa4).id != Yytoken.MAIN_PROMPT || pa4.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
	//getNextToken();
				}

				if (pa4 == null && first && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
				{
					temp = new PlanetActionScript(((PlanetActionScript)pa1).getPlanet());
					((PlanetActionScript)temp).dropEverything();
					if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
	//getNextToken();
				}
				
				if (callScript(pa1).id != Yytoken.MAIN_PROMPT || pa1.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return;
	            }
	
			
			
				if (pa3 != null)
				{
					if (first && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
					{
						temp = new PlanetActionScript(((PlanetActionScript)pa3).getPlanet());
						((PlanetActionScript)temp).dropEverything();
						if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return;
			            }
	//getNextToken();					
					}

					if (callScript(pa3).id != Yytoken.MAIN_PROMPT || pa3.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
	//getNextToken();				
				}

				if (pa3 == null && first && pa2 != null && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
				{
					temp = new PlanetActionScript(((PlanetActionScript)pa2).getPlanet());
					((PlanetActionScript)temp).dropEverything();
					if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
	//getNextToken();			
				}
		 
				
				
				if (pa2 != null)
				{
				
					if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa2.getExitStatus() != SUCCESS)
		            {
						System.out.println("here");
		                setExitStatus(FAILURE);
		                return;
		            }
		
				}
				first = false;
				
			}
			else
			{
				if (pa4 != null)
				{
					if (first && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
					{
						temp = new PlanetActionScript(((PlanetActionScript)pa4).getPlanet());
						((PlanetActionScript)temp).dropEverything();
						if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return;
			            }
	//getNextToken();
					}
					
					if (callScript(pa4).id != Yytoken.MAIN_PROMPT || pa4.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
				}

				if (pa4 == null && first && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
				{
					temp = new PlanetActionScript(((PlanetActionScript)pa1).getPlanet());
					((PlanetActionScript)temp).dropEverything();
					if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
				}
	
			
				if (smsOne.executeScripts(first) == false)
				{
					setExitStatus(FAILURE);
					return;
				}
				if (pa3 != null)
				{
					if (first && (info.ti.getHolds() != info.ti.getHoldContents(4) ) )
					{
						temp = new PlanetActionScript(((PlanetActionScript)pa3).getPlanet());
						((PlanetActionScript)temp).dropEverything();
						if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return;
			            }
					}
				}

				if (pa3 == null && first & pa2 != null && (info.ti.getHolds() != info.ti.getHoldContents(4) ))
				{
					temp = new PlanetActionScript(((PlanetActionScript)pa2).getPlanet());
					((PlanetActionScript)temp).dropEverything();
					if (callScript(temp).id != Yytoken.MAIN_PROMPT || temp.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return;
		            }
	//getNextToken();			
				}
		 
				
				
				if (pa2 != null)
				{
				
					if (pa3 != null)
					{
						if (callScript(pa2).id != Yytoken.MAIN_PROMPT || pa2.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return;
			            }
					}
				}
				
				if (smsTwo.executeScripts(first) == false)
				{
					setExitStatus(FAILURE);
					return;
				}
				first = false;
			}
		}

    }
   
   
   	public boolean checkLoops()
	{
		if (loops > maxLoops)
			return false;
		else 
			return true;
	}
 
   
   
   	public boolean primeScripts()
	{
	
		if (amountTwo != 0)
		{
			pa1 = new PlanetActionScript(fromOne);//8 1
			pa2 = new PlanetActionScript(tooOne);//5 2
			if (move1 > 2)
			{
				((PlanetActionScript)pa1).getMaxColonists(move1-3);
				((PlanetActionScript)pa2).dropMaxColonists(putColo1c.getSelectedIndex());
			}
			else
			{
				((PlanetActionScript)pa1).getMaxProduct(move1);	
				((PlanetActionScript)pa2).dropMaxProduct(move1);
			}
			
			pa3 = new PlanetActionScript(fromTwo);//6 3
		   	pa4 = new PlanetActionScript(tooTwo);	//8 4
			if (move2 > 2)
			{
				((PlanetActionScript)pa3).getMaxColonists(move2-3);
				((PlanetActionScript)pa4).dropMaxColonists(putColo2c.getSelectedIndex());
			}
			else
			{
				((PlanetActionScript)pa3).getMaxProduct(move2);	
				((PlanetActionScript)pa4).dropMaxProduct(move2);
			}
			if (tooTwo == fromOne)
			{
				((PlanetActionScript)pa1).mergeScript((PlanetActionScript)pa4);
				pa4 = null;
			}
			if (tooOne == fromTwo)
			{
				((PlanetActionScript)pa2).mergeScript((PlanetActionScript)pa3);
				pa3 = null;
			}
			
			if (amountTwo > amountOne)
			{
				maxLoops = amountTwo / info.ti.getHolds();
			}
			else
				maxLoops = amountOne / info.ti.getHolds();
		}
		else
		{
			maxLoops = amountOne / info.ti.getHolds();
			pa1 = new PlanetActionScript(fromOne);
			pa2 = new PlanetActionScript(tooOne);
			if (move1 > 2)
			{
				((PlanetActionScript)pa1).getMaxColonists(move1-3);
				((PlanetActionScript)pa2).dropMaxColonists(putColo1c.getSelectedIndex());
			}
			else
			{
				((PlanetActionScript)pa1).getMaxProduct(move1);	
				((PlanetActionScript)pa2).dropMaxProduct(move1);
			}
			
		}
		
		System.out.println(pa1.toString());
		System.out.println(pa2.toString());
		return true;
	}

	

   
    SuperMoveScript smsOne, smsTwo;
	
    Panel transOnep, transTwop;
	Panel fromOnep, fromTwop;

	Panel mainp;
	
	Panel pb;
	
	Checkbox sameSectorcb;
	Checkbox returnProductcb;
	
	TextField amountOnetf, amountTwotf;
	TextField fromOnetf, fromTwotf;
	TextField tooOnetf, tooTwotf;
	
	Button moveOneb, moveTwob;
	
	Choice pc1, pc2;
	Choice p1, p2;
    
	Label putColo1, putColo2;
	Choice putColo1c, putColo2c;
	Panel putColo1p, putColo2p;
		
	public Component getDialog()
    {
        mainp = new Panel(new GridLayout(10, 1));
		pb = new Panel(new FlowLayout(FlowLayout.LEFT));
	   	transOnep = new Panel(new FlowLayout(FlowLayout.LEFT));
		fromOnep = new Panel(new FlowLayout(FlowLayout.LEFT));
		
		putColo1p = new Panel(new FlowLayout(FlowLayout.LEFT));
		putColo2p = new Panel(new FlowLayout(FlowLayout.LEFT));
		
		
		transOnep.add(new Label("Transfer "));
		amountOnetf = new TextField("0",6);
		transOnep.add(amountOnetf);
		transOnep.add(new Label("amount off"));
		pc1 = new Choice();
		pc1.add("Product");
		pc1.add("Colonist");
		pc1.select(0);
		pc1.addItemListener(this);
		p1 = new Choice();
		p1.add("Fuel");
		p1.add("Organics");
		p1.add("Equipment");
		p1.select(0);
		transOnep.add(pc1);
		transOnep.add(p1);
		
	   	fromOnep.add(new Label("from planet"));
		fromOnetf = new TextField("0",4);
		fromOnep.add(fromOnetf);

	   	fromOnep.add(new Label("to planet"));
		tooOnetf = new TextField("0",4);
		fromOnep.add(tooOnetf);
		
		putColo1 = new Label("Put colonists working on");
		putColo1c = new Choice();
		putColo1c.add("Fuel");
		putColo1c.add("Organics");
		putColo1c.add("Equipment");
		putColo1c.select(0);
		putColo1p.add(putColo1);
		putColo1p.add(putColo1c);
		
		sameSectorcb = new Checkbox("Planets in same sector");
		sameSectorcb.setState(true);
		sameSectorcb.addItemListener(this);
		moveOneb = new Button("Warping too");
		moveOneb.addActionListener(this);
		moveTwob = new Button("Warping from");
		moveTwob.addActionListener(this);
		moveOneb.setEnabled(false);
		moveTwob.setEnabled(false);
	
		returnProductcb = new Checkbox("Should we bring product back?");
		returnProductcb.setState(false);
		returnProductcb.addItemListener(this);
		
		transTwop = new Panel(new FlowLayout(FlowLayout.LEFT));
		fromTwop = new Panel(new FlowLayout(FlowLayout.LEFT));
		
		transTwop.add(new Label("Transfer "));
		amountTwotf = new TextField("0",6);
		transTwop.add(amountTwotf);
		transTwop.add(new Label("amount off"));
		pc2 = new Choice();
		pc2.add("Product");
		pc2.add("Colonist");
		pc2.addItemListener(this);
		p2 = new Choice();
		
		p2.add("Fuel");
		p2.add("Organics");
		p2.add("Equipment");
		pc2.select(0);
		p2.select(0);
		transTwop.add(pc2);
		transTwop.add(p2);
	   
	   	fromTwop.add(new Label("from planet"));
		fromTwotf = new TextField("0",4);
		fromTwop.add(fromTwotf);
	   	fromTwop.add(new Label("to planet"));
		tooTwotf = new TextField("0",4);
		fromTwop.add(tooTwotf);
		
		
		putColo2 = new Label("Put colonists working on");
		putColo2c = new Choice();
		putColo2c.add("Fuel");
		putColo2c.add("Organics");
		putColo2c.add("Equipment");
		putColo2c.select(0);
		putColo2p.add(putColo2);
		putColo2p.add(putColo2c);
								  
		
		
		smsOne = new SuperMoveScript();
        smsTwo = new SuperMoveScript();
		mainp.add(transOnep);
		mainp.add(putColo1p);
		mainp.add(fromOnep);
		//mainp.add(tooOnep);
		
		pb.add(sameSectorcb);
		pb.add(moveOneb);
		pb.add(moveTwob);
		mainp.add(pb);
	
		mainp.add(returnProductcb);
		
		mainp.add(transTwop);
		mainp.add(putColo2p);
		mainp.add(fromTwop);
	
		
		putColo2p.setVisible(false);
		putColo1p.setVisible(false);
		constructDialog();
		
        return mainp;              
    }   
    
	public void constructDialog()
	{
		
		if(returnProductcb.getState() == true)
		{
		
			if (tooTwotf.getText().indexOf("0") != -1 && tooTwotf.getText().length() == 1)
			{
				tooTwotf.setText(fromOnetf.getText());
			}	
			if (fromTwotf.getText().indexOf("0") != -1 && fromTwotf.getText().length() == 1)
			{
				fromTwotf.setText(tooOnetf.getText());
			}
			if (amountTwotf.getText().indexOf("0") != -1 && amountTwotf.getText().length() == 1)
			{
				amountTwotf.setText(amountOnetf.getText());
			}
			
			transTwop.setVisible(true);
			fromTwop.setVisible(true);
		}
		else
		{
			
			transTwop.setVisible(false);
			fromTwop.setVisible(false);
		}
	}
	
    public boolean evaluateDialog()
    {
     	move1 = move2 = 0;
     	if ((amountOne = processInteger(amountOnetf.getText(),"first amount to take")) == -1)
    		return false;
		if ((fromOne = processInteger(fromOnetf.getText(),"first planet to take from")) == -1)
    		return false;
		if ((tooOne = processInteger(tooOnetf.getText(),"first planet to drop at")) == -1)
    		return false;
		
		sameSector = sameSectorcb.getState();
		
		if ((amountTwo = processInteger(amountTwotf.getText(),"second amount to take")) == -1)
    		return false;
		if ((fromTwo = processInteger(fromTwotf.getText(),"second planet to take from ")) == -1)
    		return false;
		if ((tooTwo = processInteger(tooTwotf.getText(),"planet to drop second load")) == -1)
    		return false;
		
		
		switch (pc1.getSelectedIndex())
		{
			case 0:
				move1 = p1.getSelectedIndex();
				break;
			case 1:
				move1 = p1.getSelectedIndex() + 3;
				break;
		}
		if (amountTwo != 0)
		{
			switch (pc2.getSelectedIndex())
			{
				case 0:
					move2 = p2.getSelectedIndex();
					break;
				case 1:
					move2 = p2.getSelectedIndex() + 3;
					break;
			}
		}

		primeScripts();
		if (!sameSector)
		{
			
			smsOne.setImportPlanetScript(pa1);
			if (!smsOne.primeScripts())
				return false;
			if(pa3 != null)	
				smsTwo.setImportPlanetScript(pa3);
			else
				smsTwo.setImportPlanetScript(pa2);
			if (!smsTwo.primeScripts())
				return false;
		}
		
        return true;        
    }
    
	public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == moveOneb )
        {
            int a[] = new int[3];
			a[0] = 0;
			a[1] = 1;
			a[2] = 2;
			int f[] = new int[2];
			f[0] = 0;
			f[1] = 1;
			Dialog d = smsOne.getDialog(a, true, f, true, false);
			if ( (fromOne = processInteger(fromOnetf.getText(),"first planet to take from",0)) != -1 )
			{
				smsOne.setDefPlanet(fromOne);
			}
			
			d.show();
		}
		else if (e.getSource() == moveTwob )
        {
            int a[] = new int[3];
			a[0] = 0;
			a[1] = 1;
			a[2] = 2;
			int f[] = new int[2];
			f[0] = 0;
			f[1] = 1;
			Dialog d = smsTwo.getDialog(a, true, f, true, false);
			
			fromTwo = processInteger(fromTwotf.getText(),"second planet to take from ",0);
    		if (fromTwo != 0)
			{
				smsTwo.setDefPlanet(fromTwo);
			}
			else if ( (fromOne = processInteger(fromOnetf.getText(),"first planet to take from",0)) != -1 )
			{
				smsTwo.setDefPlanet(fromOne);
			}
			smsTwo.setDefSector(info.getCS().number);
			d.show();
		}
	}
    	
	public void itemStateChanged(ItemEvent e)
    {
        if (e.getSource() == sameSectorcb)
		{
			if (sameSectorcb.getState())
			{
				moveOneb.setEnabled(false);
				moveTwob.setEnabled(false);
			}
			else
			{
				moveOneb.setEnabled(true);
				moveTwob.setEnabled(true);
			}
		}
		else if (e.getSource() == returnProductcb)
		{
			constructDialog();
		}
		else if (e.getSource() == pc1)
		{
			if (pc1.getSelectedIndex() == 1)
			{
				putColo1p.setVisible(true);
			}
			else
			{
				putColo1p.setVisible(false);	
			}
		}
		else if (e.getSource() == pc2)
		{
			if (pc2.getSelectedIndex() == 1)
			{
				putColo2p.setVisible(true);
			}
			else
			{
				putColo2p.setVisible(false);
			}
		}
		
	}
}	