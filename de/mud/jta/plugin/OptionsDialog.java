package de.mud.jta.plugin;

import TWHelp.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Vector;
import java.util.Enumeration;

public class OptionsDialog extends Dialog implements ActionListener, ItemListener
{
    Panel singular;
    TextField s_name, s_value;
    TextArea s_desc;
    
    Panel choice;
    TextField c_name;
    TextArea c_desc;
    Choice c_value;
            
    Panel list;
    TextField l_name, l_valueString;
    TextArea l_desc;
    List l_value;
    Button l_add, l_remove;

    Button save, cancel;

    List optionList;
    Vector options;
    Panel currentOptionPanel;
    public OptionsDialog(Frame f)
    {
        super(f, "Options", true);
    
        setLayout(new BorderLayout());
        
        optionList = new List();
        options = new Vector();
        optionList.addItemListener(this);
        
        //load up the list
        TWOptionManager opmanager = TWSession.getCurrentSession().getOptionManager();
        Enumeration e = opmanager.getAllOptions();
        while (e.hasMoreElements())   
        {
            String k = (String) e.nextElement();
            options.addElement(new TWOption(opmanager.getOption(k))); //we only want copies
            optionList.addItem(opmanager.getOption(k).getName());            
        }
        add(optionList, BorderLayout.NORTH);
        
        singular = new Panel(new GridLayout(3,1));
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Name: "));
        s_name = new TextField("", 20);
        s_name.setEditable(false);
        p.add(s_name);  
        singular.add(p);              
        p = new Panel(new FlowLayout(FlowLayout.LEFT));        
        p.add(new Label("Description: "));        
        s_desc = new TextArea("", 1,40, TextArea.SCROLLBARS_HORIZONTAL_ONLY);
        s_desc.setEditable(false);
        p.add(s_desc);
        singular.add(p);        
        p = new Panel(new FlowLayout(FlowLayout.LEFT));        
        p.add(new Label("Value: "));        
        s_value = new TextField("", 15);
        p.add(s_value);
        singular.add(p);
        
        choice = new Panel(new GridLayout(3,1));
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Name: "));
        c_name = new TextField("", 20);
        c_name.setEditable(false);
        p.add(c_name);  
        choice.add(p);              
        p = new Panel(new FlowLayout(FlowLayout.LEFT));        
        p.add(new Label("Description: "));        
        c_desc = new TextArea("", 1,40, TextArea.SCROLLBARS_HORIZONTAL_ONLY);
        c_desc.setEditable(false);
        p.add(c_desc);
        choice.add(p);        
        p = new Panel(new FlowLayout(FlowLayout.LEFT));        
        p.add(new Label("Value: "));        
        c_value = new Choice();
        p.add(c_value);
        choice.add(p);

        list = new Panel(new BorderLayout());
        Panel listNorth = new Panel(new GridLayout(2,1));
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Name: "));
        l_name = new TextField("", 20);
        l_name.setEditable(false);
        p.add(l_name);  
        listNorth.add(p);              
        p = new Panel(new FlowLayout(FlowLayout.LEFT));        
        p.add(new Label("Description: "));        
        l_desc = new TextArea("", 1,40, TextArea.SCROLLBARS_HORIZONTAL_ONLY);
        l_desc.setEditable(false);
        p.add(l_desc);
        listNorth.add(p);        
        list.add(listNorth, BorderLayout.NORTH);
        p = new Panel(new FlowLayout(FlowLayout.LEFT));        
        l_value = new List();
        l_value.addItemListener(this);
        list.add(l_value, BorderLayout.CENTER);
        p = new Panel(new FlowLayout(FlowLayout.LEFT));                
        l_valueString = new TextField("", 20);
        p.add(l_valueString);
        l_add = new Button("Add");
        l_add.addActionListener(this);
        p.add(l_add);
        l_remove = new Button("Remove");
        l_remove.addActionListener(this);
        p.add(l_remove);
        list.add(p, BorderLayout.SOUTH);
        
        optionList.select(0);
        loadOption((TWOption) options.elementAt(0));
        
        
        p = new Panel(new FlowLayout());
        save = new Button("Save");
        save.addActionListener(this);
        p.add(save);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);        
        p.add(cancel);
        add(p, BorderLayout.SOUTH);
        
        setSize(350, 275);
        TW.centerDlg(this);
    }

    int lastSelected = 0;
    int currentSelected;
    public void itemStateChanged(ItemEvent e)
    {
        if (e.getSource() == optionList)
        {
            if (optionList.getSelectedIndex() != currentSelected)
            {
                lastSelected = currentSelected;
                currentSelected = optionList.getSelectedIndex();
                
                loadOption((TWOption) options.elementAt(currentSelected));                


            }
            
        }
        else if (e.getSource() == l_value)
        {
        }
    }
    
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == save)
        {
            saveOption((TWOption) options.elementAt(currentSelected));
            for (int c = 0; c < options.size(); c++)
            {
                TWSession.getCurrentSession().getOptionManager().addOption((TWOption) options.elementAt(c));
            }
            dispose();
        }
        else if (e.getSource() == cancel)
        {
            dispose();
        }
        else if (e.getSource() == l_add)
        {
            l_value.addItem(l_valueString.getText());
        }
        else if (e.getSource() == l_remove)
        {
            if (l_value.getItemCount() > 0 && l_value.getSelectedIndex() > -1)
            {
                l_value.remove(l_value.getSelectedIndex());
            }
        }
    }
    
    void loadOption(TWOption o)
    {
            System.out.println("VALUE: " + o.getValue());
        if (currentOptionPanel != null) 
        {
            saveOption((TWOption) options.elementAt(lastSelected));        
            remove(currentOptionPanel);                       
        }
        if (o.getType() == TWOption.SINGLE)              
        {
            s_name.setText(o.getName());
            s_desc.setText(o.getDescription());
            s_value.setText((String) o.getValue());
            currentOptionPanel = singular;
            
            //hack - we have to do this or it starts throwing exceptions if you try to use 
            //a textfield that you were just pointing to after it changes.
            add(currentOptionPanel, BorderLayout.CENTER);   
            pack();
            s_value.requestFocus();
            s_value.transferFocus();        
        }
        else if (o.getType() == TWOption.BOOLEAN || o.getType() == TWOption.CHOICE)
        {
            c_name.setText(o.getName());
            c_desc.setText(o.getDescription());
            c_value.removeAll();
            for (int c = 0; c < o.getChoices().length; c++)
            {
                c_value.addItem(o.getChoices()[c]);
            }
	    if (o.getType() == TWOption.CHOICE)
	    {
	            c_value.select((String) o.getValue());
        	 
	    }
	    else
	    {
		    if (((Boolean) o.getValue()).booleanValue())
		    {
			    c_value.select(0);
		    }
		    else
		    {
			    c_value.select(1);
		    }
	    }
            
            //hack
	    currentOptionPanel = choice;
            add(currentOptionPanel, BorderLayout.CENTER);   
            pack();
            c_value.requestFocus();
            c_value.transferFocus();        
            
        }
        else if (o.getType() == TWOption.LIST)
        {
            l_name.setText(o.getName());
            l_desc.setText(o.getDescription());   
            l_valueString.setText("");
            l_value.clear();
            Vector v = (Vector) o.getValue();
            for (int c = 0; c < v.size(); c++)
            {
                l_value.addItem((String) v.elementAt(c));
            }
            if (v.size() > 0)
                l_value.select(0);
            currentOptionPanel = list;                

            //hack
            add(currentOptionPanel, BorderLayout.CENTER);   
            pack();
            l_value.requestFocus();
            l_value.transferFocus();                    
        }

    }
    
    void saveOption(TWOption o)
    {
        if (o.getType() == TWOption.SINGLE)              
        {
            o.setValue(s_value.getText());
        }
        else if (o.getType() == TWOption.BOOLEAN)
	{
		if (c_value.getSelectedIndex() == 0)
		{
			o.setValue(new Boolean(true));
		}
		else
		{
			o.setValue(new Boolean(false));
		}		
	}
	else if (o.getType() == TWOption.CHOICE)
        {
            o.setValue(c_value.getSelectedItem());
        }
        else if (o.getType() == TWOption.LIST)
        {

            Vector v = new Vector();
            for (int c = 0; c < l_value.getItemCount(); c++)
            {
                v.addElement(l_value.getItem(c));
            }
            o.setValue(v);
        }
    }
    
    public void show()
    {
        pack();
        super.show();
    }
}
