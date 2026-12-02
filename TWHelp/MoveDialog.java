package TWHelp;

import java.awt.*;
import java.awt.event.*;
import java.util.Vector;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;

class MoveDialog extends Dialog implements ActionListener, ItemListener
{
    	
    TextField desttf, teleporttf;
	TextField fueltf;
	
	Checkbox dumpFuelcb;
	JCheckBox hopcb;
	Label movel, fuell, planetl, destl, pfuell;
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
												
    MoveDialog(int a[], boolean h, int f[], boolean d, boolean df)
    {
		super(TWSession.getCurrentSession().getHelper().getFrame(), "Choose Move Option", true);	
        
        setLayout(new GridLayout(13,1));
        movec = new Choice();
		options = new Panel(new GridLayout(6,1));
		
		hopOk = h;
		chooseHop = d;
		dumpFuel = df;
		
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
		destl = new Label("Choose a destination for the hop");
		dumpFuelcb = new Checkbox("Buy max fuel and dump excess on planet?");
		teleporttf = new TextField("0",6);
		desttf = new TextField("0",6);
		fueltf = new TextField("0",6);
		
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
			hopcb = new JCheckBox("Should we hop here on route?", false);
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
			add(destl);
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
						if(dumpFuel)
							add(dumpFuelcb);
					}
				}
				if(hopOk)
					add(hopp);
				break;
			case 2:
				
				add(planetl);
				add(teleporttf);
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
						if(dumpFuel)
							add(dumpFuelcb);
					}
				}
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
    }  
    public void actionPerformed(ActionEvent e)
    {
		if (e.getSource() == hopcb)
        {
			if (hopcb.isSelected())
			{
				
				int a[] = new int[1];
				a[0] = 0;
				//a[1] = 1;
				
				int f[] = new int[1];
				f[0] = -1;
				m = new MoveDialog(a, false, f, true,false);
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
	
	public void setDefPlanet( int p )
	{
		Integer i = new Integer(p);
		teleporttf.setText(i.toString());
		fueltf.setText(i.toString());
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