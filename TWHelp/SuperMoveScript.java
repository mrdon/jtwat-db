package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Vector;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;

class SuperMoveScript extends TWScript
{
	MoveDialog md;
	
	TWScript moveScript;
	TWScript hopMoveScript;
	TWScript paScript;
	TWScript hopPaScript;
	TWScript portScript;
	TWScript hopPortScript;
	TWScript testMoveScript;
	TWScript testHopMoveScript;
	TWScript importPlanetScript;
	
	int fuel, fuelHop;
	int dumpPlanet, hopDumpPlanet;
	boolean dump, hopDump;
	boolean useImport = false;
	
	public Dialog getDialog(int a[], boolean h, int f[], boolean d, boolean df)
	{
		md = new MoveDialog(a,h,f,d,df);
		return md;
	}
	
	public boolean executeScripts(boolean first)
	{
		//test mode tests and adjusts fuel amounts.
		if (md.getMoveOption() == 0)
		{
			if (importPlanetScript != null)
			{
				paScript = importPlanetScript;
				if (callScript(paScript).id != Yytoken.MAIN_PROMPT || paScript.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return false;
	            }
			}
			if (callScript(moveScript).id != Yytoken.MAIN_PROMPT || moveScript.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return false;
            }
		}
		else 
		{
		
			if (first && testMoveScript != null)
			{	//Test means we have to calculate ore requirement
				if (callScript(testMoveScript).id != Yytoken.MAIN_PROMPT || testMoveScript.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return false;
	            }
				fuel = ((MoveScript) testMoveScript).hopsAway() * 3;
				//WARNING COLO HACK
				if (extraOre)
				{
					if (eo == 0)
						eo = fuel + 30;
					fuel = eo;
				}
				if (paScript != null)
				{
					((PlanetActionScript)paScript).setProduct(0,fuel);
					if (importPlanetScript != null)
					{
						if( ((PlanetActionScript)paScript).getPlanet() == ((PlanetActionScript)importPlanetScript).getPlanet() )
							((PlanetActionScript)paScript).mergeScript((PlanetActionScript)importPlanetScript);
						else
							useImport = true;
					}
				}
				else
				{
					int fuelLeft = 0;
					Port thisPort = info.getPort(info.getCS().number);
					if(thisPort.getTransactionType(0) != 1)
						return false;
					fuelLeft = thisPort.getProductAmount(0);
					if (fuelLeft < fuel)
					{
						if (md.getUpgradePort())
						{
							int up = ((info.ti.getHolds())+10)/10;
							if (callScript(generateUpgradePortScript(0,up)).id != Yytoken.MAIN_PROMPT )
					        {
					             setExitStatus(FAILURE);
					             return false;
					        }
						}
						else
							return false;//not enought fuel
					}
					int a[] = new int[3];
					int dp;
					if (dump)
					{
						a[0] = -1;
						a[1] = a[2] = 0;
						paScript = generatePlanetActionScript(dumpPlanet);
						((PlanetActionScript)paScript).setProduct(0,(-(info.ti.getHolds() - fuel)));
						if (importPlanetScript != null)
						{
							if ( ((PlanetActionScript)paScript).getPlanet() == ((PlanetActionScript)importPlanetScript).getPlanet() )
								((PlanetActionScript)paScript).mergeScript((PlanetActionScript)importPlanetScript);
							else
								useImport = true;
						}
					
					}
				    else
					{	
						a[0] = fuel;
						a[1] = a[2] = 0;
						if (importPlanetScript != null)
						{	
							if(paScript == null)
								paScript = importPlanetScript;
							else	
								((PlanetActionScript)paScript).mergeScript((PlanetActionScript)importPlanetScript);
							
						}
					}	
					portScript = generateTradeScript(a);
				   	
					
				}
			}
			else if (first)
			{
				if (importPlanetScript != null)
				{
					paScript = importPlanetScript;
				}	
			}
			if (md.getMoveOption() == 1)
			{	//t-warp
				if (portScript != null)
				{
					if (callScript(portScript).id != Yytoken.MAIN_PROMPT)
				    {
				      	setExitStatus(FAILURE);
				      	return false;
				    }
					if (paScript != null)
					{
						if (callScript(paScript).id != Yytoken.MAIN_PROMPT || paScript.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return false;
			            }
					}
					
				}
				else
				{
					if (callScript(paScript).id != Yytoken.MAIN_PROMPT || paScript.getExitStatus() != SUCCESS)
			        {
			            setExitStatus(FAILURE);
			            return false;
			        }
					
				}
				if (useImport)
				{
					if (importPlanetScript != null)
					{
						if (callScript(importPlanetScript).id != Yytoken.MAIN_PROMPT || importPlanetScript.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return false;
			            }
					}
				}
				if (callScript(moveScript).id != Yytoken.MAIN_PROMPT || moveScript.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return false;
	            }
			}
			else
			{//hop move option = 2
				if (paScript != null)
				{
					if (callScript(paScript).id != Yytoken.MAIN_PROMPT || paScript.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return false;
		            }
				}
				if (callScript(moveScript).id != Yytoken.MAIN_PROMPT || moveScript.getExitStatus() != SUCCESS)
	            {
	                setExitStatus(FAILURE);
	                return false;
	            }
			}
		
			//Now done first move. if not hop where done
			//else	
		
			if (md.doHop())
			{	//Hop SEctor
			
				if (md.getHopMoveOption() == 0)
				{
		
					if (callScript(hopMoveScript).id != Yytoken.MAIN_PROMPT || hopMoveScript.getExitStatus() != SUCCESS)
		            {
		                setExitStatus(FAILURE);
		                return false;
		            }
				}	
				else if (md.getHopMoveOption() == 1)
				{
					if (first && testHopMoveScript != null)
					{	//Test means we have to calculate ore requirement
						if (callScript(testHopMoveScript).id != Yytoken.MAIN_PROMPT || testHopMoveScript.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return false;
			            }
						fuelHop = ((MoveScript) testHopMoveScript).hopsAway() * 3;
						System.out.println("here");
						if (hopPaScript != null)
						{
							System.out.println("?");
							((PlanetActionScript)hopPaScript).setProduct(0,fuelHop);
						}
						else
						{
							int fuelLeft = 0;
							Port thisPort = info.getPort(info.getCS().number);
							if(thisPort.getTransactionType(0) != 1)
								return false;
							fuelLeft = thisPort.getProductAmount(0);
							if (fuelLeft < fuelHop)
							{
								if (md.getHopUpgradePort())
								{
									int up = ((info.ti.getHolds())+10)/10;
									if (callScript(generateUpgradePortScript(0,up)).id != Yytoken.MAIN_PROMPT )
							        {
							             setExitStatus(FAILURE);
							             return false;
							        }
								}
								else
									return false;//not enought fuel
							}
							
							
							int a[] = new int[3];
							
							if (hopDump)
							{
								a[0] = -1;
								a[1] = a[2] = 0;
								hopPaScript = generatePlanetActionScript(hopDumpPlanet);
								((PlanetActionScript)paScript).setProduct(0,(-(info.ti.getHolds() - fuelHop)));
								
							}
						    else
							{
								a[0] = fuelHop;
								a[1] = a[2] = 0;
							}	
							hopPortScript = generateTradeScript(a);
						}
					}
					if (md.getHopMoveOption() == 1)
					{
						if (hopPortScript != null)
						{
							if (callScript(hopPortScript).id != Yytoken.MAIN_PROMPT)
						    {
						      	setExitStatus(FAILURE);
						      	return false;
						    }
							if (hopPaScript != null)
							{
								if (callScript(hopPaScript).id != Yytoken.MAIN_PROMPT || hopPaScript.getExitStatus() != SUCCESS)
					            {
					                setExitStatus(FAILURE);
					                return false;
					            }
							}
						}
						else
						{
							if (callScript(hopPaScript).id != Yytoken.MAIN_PROMPT || hopPaScript.getExitStatus() != SUCCESS)
					        {
					            setExitStatus(FAILURE);
					            return false;
					        }
						}
						if (callScript(hopMoveScript).id != Yytoken.MAIN_PROMPT || hopMoveScript.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return false;
			            }
					}
					else
					{//hop move option = 2
						if (hopPaScript != null)
						{
							if (callScript(hopPaScript).id != Yytoken.MAIN_PROMPT || hopPaScript.getExitStatus() != SUCCESS)
				            {
				                setExitStatus(FAILURE);
				                return false;
				            }
						}
						if (callScript(hopMoveScript).id != Yytoken.MAIN_PROMPT || hopMoveScript.getExitStatus() != SUCCESS)
			            {
			                setExitStatus(FAILURE);
			                return false;
			            }
					}
				}	
			}
		}
		
		
		return true;
	}
	
	public boolean primeScripts()
	{
		int t;
		if (md.getMoveOption() == 0)
		{	//STANDARD WARP
			
			if (( t = processInteger(md.getDest(),"destination")) == -1)
        			return false;
			moveScript = TWScript.generateMoveScript(t);
		}
		else if (md.getMoveOption() == 1)
		{	//TWARP
		
			switch (md.getFuelMode())
			{	//FUEL FROM PLANET
				case 0:
					if (( t = processInteger(md.getFuelPlanet(),"Fuel Planet")) == -1)
        				return false;
					paScript = generatePlanetActionScript(t);
					
					break;
				case 1:
				//FUEL FROM PORT
					
					Port thisPort = info.getPort(info.getCS().number);
					if (thisPort == null)
					{
						client.showMessageBox("No Port in this sector or no update completed.", TWClient.OK);
						return false;
					}
					if (thisPort.getTransactionType(0) != 1)
					{
						client.showMessageBox("Port does not sell fuel",TWClient.OK);
						return false;
					}
					if (md.getDumpFuel())
					{
						dump = true;
						if (( dumpPlanet = processInteger(md.getDumpPlanet(),"T-warp destination")) == -1)
        					return false;
						//PRIME DUMP SCRIPT****** getPLANET*****
					}
					break;
			}
			if (md.doHop())
			{	//DO HOP
				if (( t = processInteger(md.getHopSector(),"hop destination")) == -1)
        			return false;
				testMoveScript = generateMoveScript(t, MoveScript.TWARP_TEST);
				moveScript = TWScript.generateMoveScript(t, MoveScript.TWARP);
				
				if (( t = processInteger(md.getDest(),"destination")) == -1)
	        			return false;
				if ( md.getHopMoveOption() == 0)
				{
					hopMoveScript = TWScript.generateMoveScript(t);
				}
				else if (md.getHopMoveOption() == 1)
				{
					switch (md.getHopFuelMode())
					{
						case 0:
							if (( t = processInteger(md.getHopFuelPlanet(),"Hop Fuel Planet")) == -1)
	        					return false;
							hopPaScript = generatePlanetActionScript(t);
							break;
						case 1:
							if (( t = processInteger(md.getHopSector(),"hop destination")) == -1)
        						return false;
							Port thisPort = info.getPort(t);
							if (thisPort == null)
							{
								client.showMessageBox("No Port in this sector or no update completed.", TWClient.OK);
								return false;
							}
							if (thisPort.getTransactionType(0) != 1)
							{
								client.showMessageBox("Port does not sell fuel",TWClient.OK);
								return false;
							}
							if (md.getHopDumpFuel())
							{
								hopDump = true;
								if (( hopDumpPlanet = processInteger(md.getHopDumpPlanet(),"T-warp destination")) == -1)
        							return false;
							}
							break;
					}
					if (( t = processInteger(md.getDest(),"destination")) == -1)
        				return false;
					hopMoveScript = TWScript.generateMoveScript(t, MoveScript.TWARP);
					testHopMoveScript = TWScript.generateMoveScript(t,MoveScript.TWARP_TEST);
				}
				else if (md.getHopMoveOption() == 2)
				{
						int p;
						if (( p = processInteger(md.getHopTeleportPlanet(),"Hop Teleport Planet")) == -1)
		        			return false;
						if (( t = processInteger(md.getDest(),"destination")) == -1)
        					return false;		
						hopMoveScript = TWScript.generatePlanetTeleportScript(p, t);
				}
				
			}
			else
			{
				//TWARP Straight there
				if (( t = processInteger(md.getDest(),"T-warp destination")) == -1)
        			return false;
				moveScript = TWScript.generateMoveScript(t,MoveScript.TWARP);
				testMoveScript = TWScript.generateMoveScript(t,MoveScript.TWARP_TEST);
			}
			
		}
		else if (md.getMoveOption() == 2)
		{
		
			
			if (md.doHop())
			{
				if (( t = processInteger(md.getHopSector(),"hop destination")) == -1)
        			return false;
				int p;
				if (( p = processInteger(md.getTeleportPlanet(),"teleport planet")) == -1)
        			return false;	
				moveScript = TWScript.generatePlanetTeleportScript(p, t);
				
				if (( t = processInteger(md.getDest(),"T-warp destination")) == -1)
	        			return false;
				if ( md.getHopMoveOption() == 0)
				{
					hopMoveScript = TWScript.generateMoveScript(t);
				}
				else if (md.getHopMoveOption() == 1)
				{
					switch (md.getHopFuelMode())
					{
						case 0:
							if (( t = processInteger(md.getHopFuelPlanet(),"Hop Fuel Planet")) == -1)
	        					return false;
							hopPaScript = generatePlanetActionScript(t);
							break;
						case 1:
							if (md.getHopDumpFuel())
								hopDump = true;
							break;
					}
					hopMoveScript = TWScript.generateMoveScript(t, MoveScript.TWARP);
					testHopMoveScript = TWScript.generateMoveScript(t,MoveScript.TWARP_TEST);
				}
				else if (md.getHopMoveOption() == 2)
				{
					if (( p = processInteger(md.getHopTeleportPlanet(),"Hop Teleport Planet")) == -1)
	        			return false;	
					if (( t = processInteger(md.getDest(),"hop destination")) == -1)
        				return false;
						
					hopMoveScript = TWScript.generatePlanetTeleportScript(p, t);
				}
			}
			else //straight teleport
			{
				if (( t = processInteger(md.getDest(),"teleport destination")) == -1)
        			return false;
				int p;
				if (( p = processInteger(md.getTeleportPlanet(),"teleport planet")) == -1)
        			return false;	
				moveScript = TWScript.generatePlanetTeleportScript(p, t);
					
			}
		}
		return true;
	}

	public void setImportPlanetScript(TWScript i)
	{
		importPlanetScript = i;
	}
	
	int eo = 0;
	boolean extraOre = false;
	public void setExtraOre(boolean o)
	{
		extraOre = o;
	}
	
	public void setDefSector(int i)
	{
		md.setDefSector(i);
	}
	
	public void setDefPlanet(int i)
	{
		md.setDefPlanet(i);
	}
	
class MoveDialog extends Dialog implements ActionListener, ItemListener
{
    	
    TextField desttf, teleporttf;
	TextField fueltf, dumptf;
	
	Checkbox dumpFuelcb, upgradePortcb;
	JCheckBox hopcb;
	Label movel, fuell, planetl, destl, pfuell, dumpl, moveHopl;
	Button ok, cancel;
	
	Panel options;
	Panel hopp;
	Panel p;
	
	MoveDialog m;
	
	Choice movec;
	Choice fuelc;
	
	boolean chooseHop = false;
	boolean hopOk = false;
	boolean noFuel = false;
	boolean dumpFuel = false;
	boolean hopSecLab = false;
	
	MoveDialog( int a[], boolean h, int f[], boolean d, boolean df)
    {
		this(a,h,f,d,df,false);
	}
							
    MoveDialog( int a[], boolean h, int f[], boolean d, boolean df, boolean hopS)
    {
		super(TWSession.getCurrentSession().getHelper().getFrame(), "Choose Move Option", true);	
       
        setLayout(new GridLayout(13,1));
        movec = new Choice();
		options = new Panel(new GridLayout(6,1));
		
		hopOk = h;
		chooseHop = d;
		dumpFuel = df;
		hopSecLab = hopS;
		if (a.length == 0)
			return;
			
		for (int i =0; i < a.length; i++)
		{
			switch (a[i])
			{
				case 0:
					movec.addItem("Warp");
					break;
				case 1:
					movec.addItem("T-Warp");
					break;
				case 2:
					movec.addItem("Teleport");
					break;	
			}
		}
		
		movel = new Label("Choose move option");
		fuell = new Label("Where should I get fuel from?");
		planetl = new Label("Choose planet");
		pfuell = new Label("Choose planet");
		destl = new Label("Choose final destination");
		moveHopl = new Label("Choose extra step sector");
		dumpFuelcb = new Checkbox("Buy max fuel and dump excess on planet?");
		teleporttf = new TextField("0",6);
		desttf = new TextField("0",6);
		fueltf = new TextField("0",6);
		dumptf = new TextField("0",6);
		upgradePortcb = new Checkbox("Should we upgrade port to get more ore?");
		dumpFuelcb.addItemListener(this);
		dumpl = new Label("Choose planet");
		
		add(movel);
		add(movec);
		if (chooseHop)
		{
			add(destl);
			add(desttf);
		}
		fuelc = new Choice();
		
		for (int i = 0; i < f.length; i++)
		{
			switch (f[i])
			{
				case 0:
					fuelc.addItem("Planet");
					break;
				case 1:
					fuelc.addItem("Port");
					break;
				case -1:
					noFuel = true;
					break;
			}
		}
		
		if (hopOk)
		{
			hopp = new Panel(new FlowLayout(FlowLayout.LEFT));
			hopcb = new JCheckBox("Should we Double Step to the destination?", false);
			hopcb.addActionListener(this);
			hopp.add(hopcb);		
		}
		
		p = new Panel(new FlowLayout(FlowLayout.LEFT));
        ok = new Button("Ok");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        add(p);
		
		if (movec.countItems() > 1)
		{
			movec.select(1);
			selectDiag(1);	
		}
		else
		{
			movec.select(0);	
			selectDiag(0);
		}
		fuelc.addItemListener(this);
		movec.addItemListener(this);
		pack();
    }

	public void selectDiag(int c)
	{
		System.out.println(c);
		removeAll();
		add(movel);
		add(movec);
		if (chooseHop)
		{
			if (!hopSecLab)
				add(destl);
			else
				add(moveHopl);
			add(desttf);
		}
		switch (c)
		{
			case 0:
				break;
			case 1:
				if (!noFuel)
				{
					add(fuell);
					add(fuelc);
					String s = (String) fuelc.getItem(fuelc.getSelectedIndex());	
					if (s.indexOf("Planet") != -1)
					{
						add(pfuell);
						add(fueltf);
					}
					else
					{
						add(upgradePortcb);
						if (dumpFuel)
						{
							add(dumpFuelcb);
							
							if (dumpFuelcb.getState())
							{	
								
								add(dumpl);
								add(dumptf);
							}
						}
					}
				}
				if(hopOk)
					add(hopp);
				break;
			case 2:
				
				add(planetl);
				add(teleporttf);
				/*if (!noFuel)
				{
					add(fuell);
					add(fuelc);
					String s = (String) fuelc.getItem(fuelc.getSelectedIndex());	
					if (s.indexOf("Planet") != -1)
					{
						add(pfuell);
						add(fueltf);
					}
					else 
					{
						if(dumpFuel)
							add(dumpFuelcb);
					}
				}*/
				if(hopOk)
					add(hopp);
				break;
		}
		
		add(p);
		pack();
	}
	public void itemStateChanged(ItemEvent e)
    {
        if (e.getSource() == fuelc)
		{
			selectDiag(movec.getSelectedIndex());
		}      
		else if (e.getSource() == movec)
		{
			selectDiag(movec.getSelectedIndex());
		}          
		else if (e.getSource() == dumpFuelcb)
		{
			selectDiag(movec.getSelectedIndex());
		}
    }  
    public void actionPerformed(ActionEvent e)
    {
		if (e.getSource() == hopcb)
        {
			if (hopcb.isSelected())
			{
				int a[] = new int[3];
				a[0] = 0;
				a[1] = 1;
				a[2] = 2;
				int f[] = new int[2];
				f[0] = 0;
				f[1] = 1;
				m = new MoveDialog(a, false, f, true, false, true);
				m.show();
			}
        }
		
		else if (e.getSource() == ok)
		{
			dispose();
		}
		
		else 
			dispose();
    }
     
	 
	int defPlanet = 0;
	public void setDefPlanet(int p)
	{
		defPlanet = p;
		Integer i = new Integer(p);
		teleporttf.setText(i.toString());
		fueltf.setText(i.toString());
		dumptf.setText(i.toString());
	}
	

	public void setDefSector(int s)
	{
		if (desttf.getText().indexOf("0") != -1 && desttf.getText().length() == 1)
		{
			Integer i = new Integer(s);
			desttf.setText(i.toString());
		}
	}
	
	 
	public int getMoveOption()
	{
		int result = 0;
		String s = (String)movec.getItem(movec.getSelectedIndex());
		if (s.indexOf("Tele") != -1)
		{
			result = 2;
		}
		else if (s.indexOf("T-Warp") != -1)
		{
			result = 1;
		}
		else
		{
			result = 0;
		}
		return result;
	}

	public int getFuelMode()
	{
		int result;
		String s = (String) fuelc.getItem(fuelc.getSelectedIndex());	
		if (s.indexOf("Planet") != -1)
		{
			result = 0;
		}
		else
			result = 1;
		return result;	
	}

	public String getDest()
	{
		return desttf.getText();
	}
	
	public String getFuelPlanet()
	{
		return fueltf.getText();
	}

	public String getTeleportPlanet()
	{
		return teleporttf.getText();
	}

	public boolean getDumpFuel()
	{
		boolean result = false;
		if(dumpFuel)
			result = dumpFuelcb.getState();
		return result;	
	}
	
	public String getDumpPlanet()
	{
		return dumptf.getText();
	}
	
	public String getHopDumpPlanet()
	{
		String result = "";
		if (m != null)
			result = m.getDumpPlanet();
		return result;		
	}
	
	public boolean getUpgradePort()
	{
		boolean result = false;
		result = upgradePortcb.getState();
		return result;
	}
	public boolean getHopUpgradePort()
	{
		if (m != null)
			return m.getUpgradePort();
		return false;	
	}
	
	public boolean getHopDumpFuel()
	{
		if (m != null)
			return m.getDumpFuel();
		return false;
	}
	public boolean doHop()
	{
		return hopcb.isSelected();
	}
	
	public String getHopSector()
	{
		String result = "0";
		if (m != null)
		{
			result = m.getDest();
		}
		return result;
			
	} 
	
	public int getHopFuelMode()
	{
		int result = 0;
		if (m != null)
		{
			result = m.getFuelMode();
		}
		return result;
	}
	
	public int getHopMoveOption()
	{
		int result = 0;
		if (m != null)
		{
			result = m.getMoveOption();
		}
		return result;
	}
	
	public String getHopTeleportPlanet()
	{
		String result = "0";
		if (m != null)
		{
			result = m.getTeleportPlanet();
		}
		return result;
	}
	
	public String getHopFuelPlanet()
	{
		return m.getFuelPlanet();
	}
}












}








/*

		System.out.println(c);
		remove(options);
		remove(p);
		switch (c)
		{
			case 0:
				options.removeAll();
				break;
			case 1:
				options.removeAll();
				options.add(new Label("Where should I get fuel from?"));
				options.add(fuelc);
				if(hopOk)
					options.add(hopp);
				break;
			case 2:
				options.removeAll();
				options.add(new Label("Choose planet"));
				teleporttf = new TextField("0",6);
				options.add(teleporttf);
				options.add(new Label("Where should I get fuel from?"));
				options.add(fuelc);
				if(hopOk)
					options.add(hopp);
				break;
		}
		add(options);
		add(p);
		
		*/