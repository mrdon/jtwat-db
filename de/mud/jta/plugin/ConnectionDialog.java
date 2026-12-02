package de.mud.jta.plugin;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.Vector;
import java.util.StringTokenizer;
import java.net.URL;

class ConnectionDialog extends Dialog implements ActionListener, ItemListener
{
    TextField address, port;
    Button ok, cancel, addb, removeb;
    List addresses;
    Vector addressesData;
    ServerAddress result;
    boolean dirty;

    public ConnectionDialog(Frame f)
    {
        super(f, "Connect...", true);
        
        addressesData = new Vector();
        result = null;
        dirty = false;
        
        setLayout(new BorderLayout());
        
        Panel quickConnect = new Panel(new FlowLayout(FlowLayout.LEFT));
        quickConnect.add(new Label("Address: "));
        address = new TextField("", 20);
        quickConnect.add(address);
        quickConnect.add(new Label("   Port: "));
        port = new TextField("", 6);
        quickConnect.add(port);
        add(quickConnect, BorderLayout.NORTH);
        
        Panel addressBook = new Panel(new BorderLayout());
        Panel addressBookButtons = new Panel(new FlowLayout(FlowLayout.CENTER));
        addb = new Button("Add...");
        addb.addActionListener(this);
        addressBookButtons.add(addb);
        removeb = new Button("Remove");
        removeb.addActionListener(this);
        addressBookButtons.add(removeb);
        addressBook.add(addressBookButtons, BorderLayout.NORTH);
        
        addresses = new List();
        addresses.addItemListener(this);
        addressBook.add(addresses, BorderLayout.CENTER);
        add(addressBook, BorderLayout.CENTER);
        
        Panel okBar = new Panel(new FlowLayout(FlowLayout.CENTER));
        ok = new Button("Connect");
        okBar.add(ok);
        ok.addActionListener(this);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        okBar.add(cancel);
        add(okBar, BorderLayout.SOUTH);
        
        readAddressBook();
        
        pack();
    }
        
           
    public void itemStateChanged(ItemEvent e)    
    {
        ServerAddress a = (ServerAddress) addressesData.elementAt(addresses.getSelectedIndex());        
        
        address.setText(a.getAddress());
        port.setText(Integer.toString(a.getPort()));
    }

    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == addb)
        {
            dirty = true;
            AddAddressDialog dlg = new AddAddressDialog(this);
            dlg.show();
            
            if (dlg.getAddress() != null)
            {
                addressesData.addElement(dlg.getAddress());
                addresses.add(dlg.getAddress().getDescription());
            }
        }
        else if (e.getSource() == removeb)
        {
            dirty = true;
            if (addresses.getSelectedIndex() > -1)
            {
                addressesData.removeElementAt(addresses.getSelectedIndex());
                addresses.remove(addresses.getSelectedIndex());
            }
        }
        else if (e.getSource() == ok)
        {
            if (dirty) writeAddressBook();
            result = new ServerAddress("", address.getText(), port.getText());
            dispose();
        }
        else if (e.getSource() == cancel)
        {
            if (dirty) writeAddressBook();        
            result = null;
            dispose();
        }
    }

    ServerAddress getAddress()
    {
        return result;
    }
    
    void writeAddressBook()
    {
        try
        {
            PrintStream fout = new PrintStream(new FileOutputStream(TWHelp.AppPaths.file(".jtwataddresses")));
        
            for (int counter = 0; counter < addressesData.size(); counter++)
            {
                fout.println(((ServerAddress) addressesData.elementAt(counter)).toString());
            }
        }
        catch (Exception e)
        {
            System.out.println("Could not write addresses to disk.");
            e.printStackTrace();
        }
    }
    
    void readAddressBook()
    {
        try
        {
            BufferedReader fin;
        
            if (de.mud.jta.Main.addressBookURL != null)
                fin = new BufferedReader(new InputStreamReader(new URL(de.mud.jta.Main.addressBookURL).openStream()));
            else    
                fin = new BufferedReader(new InputStreamReader(new FileInputStream(TWHelp.AppPaths.file(".jtwataddresses"))));

            
            String line;
            while ((line = fin.readLine()) != null)
            {
                StringTokenizer tokenizer = new StringTokenizer(line, "\t");
                String d = tokenizer.nextToken();
                String a = tokenizer.nextToken();
                String p = tokenizer.nextToken();
                addressesData.addElement(new ServerAddress(d,a,p));
                addresses.add(d);
            }        
        }
        catch (Exception e)
        {
            System.out.println("Could not read addresses from disk.");
            e.printStackTrace();
        }
    }
    
    
 
}



class ServerAddress
{
    String description;
    String address;
    int port;
    
    public ServerAddress(String d, String a, String p)
    {
        this(d, a, Integer.parseInt(p));
    }
    
    public ServerAddress(String d, String a, int p)
    {
        description = d;
        address = a;
        port = p;
    }
 
    public String getDescription() { return description; }
    public String getAddress() { return address; }
    public int getPort() { return port; }
    
    public String toString()
    {
        return description + "\t" + address + "\t" + port;
    }
}

class AddAddressDialog extends Dialog implements ActionListener
{
    TextField description, address, port;
    Button ok, cancel;
    ServerAddress result;
    
    public AddAddressDialog(Dialog f)
    {
        super(f, "Add Address...", true);
        
        result = null;
        
        setLayout(new GridLayout(4,1));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Description: "));
        description = new TextField("", 20);
        p.add(description);
        add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Address: "));
        address = new TextField("", 20);
        p.add(address);
        add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Port: "));
        port = new TextField("", 5);
        p.add(port);
        add(p);
        
        p = new Panel(new FlowLayout(FlowLayout.CENTER));
        ok = new Button("Add");
        ok.addActionListener(this);
        p.add(ok);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);
        p.add(cancel);
        add(p);
        
        setSize(275,250);
    }
        
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            result = new ServerAddress(description.getText(), address.getText(), port.getText());
            dispose();
        }
        else if (e.getSource() == cancel)
        {
            result = null;
            dispose();
        }
    }
    
    public ServerAddress getAddress()
    {
        return result;
    }

}