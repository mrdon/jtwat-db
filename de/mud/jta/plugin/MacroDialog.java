package de.mud.jta.plugin;

import TWHelp.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Hashtable;
import java.util.Enumeration;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.File;
import JSX.*;

public class MacroDialog extends Dialog implements ActionListener, ItemListener
{
    Hashtable savedMacros;

    List macroList;
    TextField descriptionTF, macroTF, keyTF;
    Button execute, newb, editb, deleteb;
    public EditMacroDialog child;

    boolean isRecord;

    public MacroDialog(Frame topFrame)
    {
        super (topFrame, "Macro Manager");
     
        setLayout(new BorderLayout());
        
        macroList = new List();
        macroList.addItemListener(this);        
        add(macroList, BorderLayout.CENTER);        
        

        Panel p = new Panel(new FlowLayout(FlowLayout.CENTER));
        execute = new Button("Execute");
        execute.addActionListener(this);
        p.add(execute);
        p.add(newb = new Button("New..."));
        newb.addActionListener(this);
        p.add(editb = new Button("Edit..."));
        editb.addActionListener(this);
        p.add(deleteb = new Button("Delete"));
        deleteb.addActionListener(this);
        add(p, BorderLayout.SOUTH);
        
        addWindowListener(new WindowAdapter() {
              public void windowClosing(WindowEvent evt) {
                if (child == null) hide();
              }
        });         
        
        Terminal.addKeyListener(new KeyAdapter() 
        {
            public void keyReleased(KeyEvent e)
            {
                int key = e.getKeyCode();
                int mod = e.getModifiers();
                if (key == KeyEvent.VK_CONTROL || key == KeyEvent.VK_SHIFT || key == KeyEvent.VK_ALT)
                {
                    mod = 0;
                }           
                
                Enumeration en = getAllMacros(); 
                while (en.hasMoreElements())
                {
                    Macro m = (Macro) en.nextElement();
                    if (key == m.getKeyCode() && mod == m.getModifiers())
                    {
                        m.execute();
                    }

                }

            }
        });
        
        savedMacros = new Hashtable();   
        loadMacros();                
        fillMacroList();
        enableAll(true);        

        pack();
        TW.centerDlg(this);        
    }   

    boolean firstTime = true;
    public void show()
    {
        if (firstTime)
        {
            firstTime = false;
            TW.centerDlg(this);
        }
        
        super.show();
    }

    //UI FUNCTIONS
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == execute)
        {
            if (getSelectedMacro() != null)
                getSelectedMacro().execute();                        
        }
        else if (e.getSource() == newb)
        {
            if (child == null)
            {
                child = new EditMacroDialog(this, "New Macro...");
                enableAll(false);
                child.show();
            }
        }
        else if (e.getSource() == editb)
        {
            Macro old = getSelectedMacro();
            if (old != null && child == null)
            {
                child = new EditMacroDialog(this, "Edit Macro...", old);
                enableAll(false);
                child.show();
            }
        }
        else if (e.getSource() == deleteb)
        {
            Macro old = getSelectedMacro();
            if (old != null)
            {
                savedMacros.remove(old.getDescription() + old.getKeyText());
                saveMacros();
                fillMacroList();
            }
        }
    }
    
    public void itemStateChanged(ItemEvent e)
    {
        enableAll(true);
    }

    public void fillMacroList()
    {
        macroList.removeAll();
        Enumeration e = getAllMacros();
        while (e.hasMoreElements())
        {
            Macro m = (Macro) e.nextElement();
            macroList.addItem(m.getDescription() + m.getKeyText());
        }
    }
    
    public Macro getSelectedMacro()
    {
        Macro result = null;
        if (macroList.getSelectedItem() != null && !macroList.getSelectedItem().equals(""))
        {
            result = (Macro) savedMacros.get(macroList.getSelectedItem());
        }
        
        return result;
    }

    
    public void enableAll(boolean b)
    {  
        boolean m = b && getSelectedMacro() != null;
        macroList.setEnabled(b);
        execute.setEnabled(m);
        newb.setEnabled(b);
        editb.setEnabled(m);
        deleteb.setEnabled(m);    
    }

    public void returnMacroResult(Macro old, Macro m)
    {    
        if (m != null)
        {
            if (old != null) savedMacros.remove(old.getDescription() + old.getKeyText());
            savedMacros.put(m.getDescription() + m.getKeyText(), m);
            saveMacros();
            fillMacroList();                    
        }           
    }
    
    
    
    //RECORDING FUNCTIONS       
    public void addCharacter(String s)
    {
        if (child != null)
        {
            if (s.charAt(0) == '\n') s = "~";        
            child.appendToMacro(s);
        }   
    }
        
    public boolean isRecording()
    {
        return isRecord;
    }   

    public void setRecording(boolean r)
    {
        isRecord = r;
    }
    
    //MACRO CREATION & EXECUTION FUNCTIONS    

    
    public Enumeration getAllMacros() 
    { 
        return savedMacros.elements(); 
    }            

    public void saveMacros()
    {
        try
        {
            ObjOut out = new ObjOut(new FileOutputStream(TWHelp.AppPaths.file(".jtwatmacros")));
            out.writeObject(savedMacros);    
        } catch (Exception e)
        {
            e.printStackTrace();
        }
        
    }    
    
    public void loadMacros()
    {
        try
        {
            if (TWHelp.AppPaths.file(".jtwatmacros").exists())
            {
                ObjIn in = new ObjIn(new FileInputStream(TWHelp.AppPaths.file(".jtwatmacros")));
                Hashtable t = (Hashtable) in.readObject();
                if (t != null)
                    savedMacros = t;
            }
        } catch (Exception e)
        {
            e.printStackTrace();
        }        
    }
    
}

class EditMacroDialog extends Dialog implements ActionListener, TextListener, ItemListener
{
    TextField descriptionTF, macroTF, keyTF;
    Button save, cancel, record;
    Checkbox hotkey;
    int currentMod, currentKey;
    Macro old;
    MacroDialog parent;
    
    public EditMacroDialog(MacroDialog d, String t)
    {
        this(d, t, null);
    }
    
    public EditMacroDialog(MacroDialog d, String t, Macro m)
    {
        super(d, t, false);
        
        parent = d;
        old = m;
        
        setLayout(new GridLayout(4,1));
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Name: "));
        descriptionTF = new TextField("",20);
        descriptionTF.addTextListener(this);
        if (m != null) descriptionTF.setText(m.getDescription());
        p.add(descriptionTF);        
        add(p);
    
        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Macro:"));
        p.add(macroTF = new TextField("",20));
        macroTF.addTextListener(this);
        if (m != null) macroTF.setText(m.getMacroText());
        p.add(record = new Button("Start Record"));
        record.addActionListener(this);     
        add(p);

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(hotkey = new Checkbox("Use Hot Key (Enter Key Stroke):", (m != null && m.getKeyCode() != 0)));          
        hotkey.addItemListener(this);        
        p.add(keyTF = new TextField("",20));
        keyTF.setEditable(false);
        keyTF.setEnabled(hotkey.getState());
        keyTF.addKeyListener(new KeyAdapter()
        {
            public void keyPressed(KeyEvent e)
            {
                setKeyString(e.getModifiers(), e.getKeyCode());
            }
        });
        if (m != null) setKeyString(m.getModifiers(), m.getKeyCode());
        add(p);

        p = new Panel(new FlowLayout(FlowLayout.CENTER));
        save = new Button("Save");
        save.addActionListener(this);
        if (m == null) save.setEnabled(false);
        p.add(save);
        cancel = new Button("Cancel"); //got to get the size right
        cancel.addActionListener(this);
        p.add(cancel);       
        add(p);
        
        pack();
        TW.centerDlg(this);        
    }
    
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == save)
        {
            Macro result = new Macro(descriptionTF.getText(), macroTF.getText(), currentMod, currentKey);            
            if (currentKey != 0)
                result.setKeyText("    (" + keyTF.getText() + ")");
            
            parent.returnMacroResult(old, result);
            parent.enableAll(true);                               
            parent.child = null;
            dispose();
        } 
        else if (e.getSource() == cancel)
        {
            parent.enableAll(true);
            parent.child = null;
            dispose();
        }            
        else if (e.getSource() == record)
        {
            if (parent.isRecording())
            {
                record.setLabel("Start Record");
                parent.setRecording(false);
            }
            else
            {
                record.setLabel("Stop Record");
                parent.setRecording(true);
            }
        }        
    }
    
    public void textValueChanged(TextEvent e)
    {
        save.setEnabled((descriptionTF.getText().length() > 0 && macroTF.getText().length() > 0));
    }
    
    public void itemStateChanged(ItemEvent e)
    {
        if (hotkey.getState())
        {
            keyTF.setEnabled(true);
        }
        else
        {
            keyTF.setEnabled(false);
            keyTF.setText("");
            currentKey = 0;
            currentMod = 0;            
        }
    }
    
    public void setKeyString(int mod, int key)
    {
        String ks = "";
        if (mod > 0 && key != KeyEvent.VK_CONTROL && key != KeyEvent.VK_SHIFT && key != KeyEvent.VK_ALT)
        {
            ks = KeyEvent.getKeyModifiersText(mod) + "-";
            currentMod = mod;
        }
        else
        {
           currentMod = 0;
        }

        ks += KeyEvent.getKeyText(key);                    
        currentKey = key;
        
        if (key != 0)
            keyTF.setText(ks);
        else
            keyTF.setText("");    
    }      
    
    public void appendToMacro(String s)
    {
        macroTF.setText(macroTF.getText() + s);
    }
    
}



class Macro
{
    String description;
    String macroText;
    String keyText;
    int modifiers;
    int keycode;
    
    public Macro(String d, String m)
    {
        this(d,m, 0, 0);
    }
    
    public Macro(String d, String m, int mod, int k)
    {
        description = d;
        macroText = m;
        modifiers = mod;
        keycode = k;
        keyText = "";
    }
    
    public String getDescription() {return description;}
    public void setDescription(String d) {description = d;}
    public String getMacroText() {return macroText;}
    public void setMacroText(String m) {macroText = m;}
    public int getModifiers() {return modifiers;}
    public void setModifiers(int m) {modifiers = m;}
    public int getKeyCode() {return keycode;}
    public void setKeyCode(int k) {keycode = k;}
    public String getKeyText() {return keyText;}
    public void setKeyText(String m) {keyText = m;}
    

    public void execute()
    {
        String macroString = macroText.replace('~', '\n');        
        TWSession.getCurrentSession().getHelper().writeResponse(macroString);
    }    


}