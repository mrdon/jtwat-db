package de.mud.jta.plugin;


import java.awt.*;
import java.awt.event.*;
import TWHelp.*;
import java.util.Enumeration;
import java.util.Hashtable;

class StorageModuleSelectDialog extends Dialog implements ActionListener
{
    private String selectedItem;
    
    List moduleList;
    Button ok, cancel;
    Hashtable storageClasses;
    
    public StorageModuleSelectDialog(Frame f, String title)
    {
        super(f, title, true);
        
        storageClasses = new Hashtable();
        
        setLayout(new BorderLayout());
        moduleList = new List();
        
        add(moduleList, BorderLayout.CENTER);
            
        Panel p = new Panel(new FlowLayout());
        ok = new Button("Ok");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        
        add(p, BorderLayout.SOUTH);
        setSize(300,250);        
    }    
 
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            selectedItem = (String) storageClasses.get(moduleList.getSelectedItem());
        }
        dispose();
    }
       
    public String getSelection()
    {
        return selectedItem;
    }   
    
    public void addStorageModule(String className)
    {       
        String name = TWSession.getCurrentSession().addAnalysis(className);            

        if (name != null)
        {
            moduleList.addItem(name);
            storageClasses.put(name, className);
        }
    }
}