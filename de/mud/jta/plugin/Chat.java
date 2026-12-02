package de.mud.jta.plugin;


import java.awt.*;
import java.awt.event.*;
import TWHelp.*;
import java.util.Enumeration;
import java.util.Vector;

class ChatDialog extends Dialog implements ActionListener, KeyListener, ItemListener
{
    TextArea ta;
    TextField tf;
    Button send;
    Checkbox fed, sub, priv;
    Checkbox win, dlg;
    Panel p1, p2, p2a, p2b, p3;
    TW tw;
    List playerList;
    Vector players;
    
    public ChatDialog(Frame f, String s, TW t)
    {
        super(f, s, false);
        
        p3 = new Panel();
        p3.setLayout(new GridLayout(3,1));
        CheckboxGroup cgb = new CheckboxGroup();
        fed = new Checkbox("FedComm", cgb, true);
        sub = new Checkbox("SubSpace", cgb, false);
        priv = new Checkbox("Private", cgb, false);       
        p3.add(fed);
        p3.add(sub);
        p3.add(priv);
        
        
        p2b = new Panel(new FlowLayout(FlowLayout.LEFT));
        CheckboxGroup cgb2 = new CheckboxGroup();
        win = new Checkbox("Show as Window", cgb2, false);
        win.addItemListener(this);
        dlg = new Checkbox("Show as Dialog", cgb2, true);
        dlg.addItemListener(this);
        p2b.add(win);
        p2b.add(dlg);
        
        p1 = new Panel();
        p1.setLayout(new BorderLayout());
        p2a = new Panel();
        p2a.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        tf = new TextField("", 60);
        tf.addKeyListener(this);
        send = new Button("Send");
        send.addActionListener(this);
        p2a.add(tf);
        p2a.add(send);
        p2a.add(p3);
        
        p2 = new Panel(new BorderLayout());
        p2.add(p2a, BorderLayout.CENTER);
        p2.add(p2b, BorderLayout.SOUTH);
        
        ta = new TextArea("", 5, 80, TextArea.SCROLLBARS_BOTH);
        ta.setEditable(false);
        playerList = new List();
        p1.add(ta, BorderLayout.CENTER);
        p1.add(p2, BorderLayout.SOUTH);
        p1.add(playerList, BorderLayout.EAST);
        add(p1);
        
        tw = t;
        
        addWindowListener(new WindowAdapter() {
              public void windowClosing(WindowEvent evt) {
                hide();
              }
        });         
        
        pack();
    }

    boolean firstTime = true;

    
    void addMessage(String msg)
    {
        ta.append(msg + "\n");
    }
    
    void setPlayerList(Vector p)
    {
        players = p;
        String selected = playerList.getSelectedItem();        
        if (selected == null)
            selected = new String("");
        playerList.clear();

        for (int counter = 0; counter < players.size(); counter++)
        {
            String t = ((String[]) players.elementAt(counter))[0];
            playerList.add(t);
            if (selected.equals(t))
                playerList.select(counter);
        }
    }
    
    public void actionPerformed(ActionEvent evt) 
    {
        if (tf.getText().equals(""))
            return;
        if (fed.getState())
        {
            tw.WriteMessage("`" + tf.getText() + "\n");
            tf.setText("");       
        }
        else if (sub.getState())   
        {
            tw.WriteMessage("'" + tf.getText() + "\n");
            tf.setText("");       
        }
        else
        {   
            int i;
            if ((i = playerList.getSelectedIndex()) > -1)
            {
               tw.WriteMessage("=" + ((String[]) players.elementAt(i))[1] + "\n" + tf.getText() + "\n\n");            
               tf.setText("");       
            }
        }        
    }

    public void keyTyped(KeyEvent e)
    {
        if (e.getKeyChar() == '\n')
        {
            actionPerformed(null);
        }
        
    }
    public void keyPressed(KeyEvent e) {}
    public void keyReleased(KeyEvent e) {}
    
    public void itemStateChanged(ItemEvent e)
    {
        tw.swapChats();
    }

    boolean firstTimeShown = true;    
    public void show()
    {
        if (firstTimeShown)
        {
            firstTimeShown = false;
            TW.centerDlg(this);
        }

        dlg.setState(true);
        win.setState(false);
        super.show();
    }

    public void reset()
    {
        playerList.clear();
        ta.setText("");
        hide();
    }
}
  
class ChatFrame extends Frame implements ActionListener, KeyListener, ItemListener
{
    TextArea ta;
    TextField tf;
    Button send;
    Checkbox fed, sub, priv;
    Checkbox win, dlg;
    Panel p1, p2, p2a, p2b, p3;
    TW tw;
    List playerList;
    Vector players;
    
    public ChatFrame(String s, TW t)
    {
        super(s);
        p3 = new Panel();
        p3.setLayout(new GridLayout(3,1));
        CheckboxGroup cgb = new CheckboxGroup();
        fed = new Checkbox("FedComm", cgb, true);
        sub = new Checkbox("SubSpace", cgb, false);
        priv = new Checkbox("Private", cgb, false);       
        p3.add(fed);
        p3.add(sub);
        p3.add(priv);

        p2b = new Panel(new FlowLayout(FlowLayout.LEFT));
        CheckboxGroup cgb2 = new CheckboxGroup();
        win = new Checkbox("Show as Window", cgb2, false);
        win.addItemListener(this);
        dlg = new Checkbox("Show as Dialog", cgb2, true);
        dlg.addItemListener(this);
        p2b.add(win);
        p2b.add(dlg);

        
        p1 = new Panel();
        p1.setLayout(new BorderLayout());
        p2a = new Panel();
        p2a.setLayout(new FlowLayout(FlowLayout.LEFT));
        
        tf = new TextField("", 60);
        tf.addKeyListener(this);
        send = new Button("Send");
        send.addActionListener(this);
        p2a.add(tf);
        p2a.add(send);
        p2a.add(p3);
        
        p2 = new Panel(new BorderLayout());
        p2.add(p2a, BorderLayout.CENTER);
        p2.add(p2b, BorderLayout.SOUTH);
        
        ta = new TextArea("", 5, 80, TextArea.SCROLLBARS_BOTH);
        ta.setEditable(false);
        playerList = new List();
        p1.add(ta, BorderLayout.CENTER);
        p1.add(p2, BorderLayout.SOUTH);
        p1.add(playerList, BorderLayout.EAST);
        add(p1);
        
        tw = t;
        
        addWindowListener(new WindowAdapter() {
              public void windowClosing(WindowEvent evt) {
                hide();
              }

        });         
        
        pack();          
    }

    void setPlayerList(Vector p)
    {
        players = p;
        String selected = playerList.getSelectedItem();        
        if (selected == null)
            selected = new String("");
        playerList.clear();

        for (int counter = 0; counter < players.size(); counter++)
        {
            String t = ((String[]) players.elementAt(counter))[0];
            playerList.add(t);
            if (selected.equals(t))
                playerList.select(counter);
        }
    }

    
    void addMessage(String msg)
    {
        ta.append(msg + "\n");
    }
    
    public void actionPerformed(ActionEvent evt) 
    {
        if (tf.getText().equals(""))
            return;
        if (fed.getState())
        {
            tw.WriteMessage("`" + tf.getText() + "\n");
            tf.setText("");       
        }
        else if (sub.getState())   
        {
            tw.WriteMessage("'" + tf.getText() + "\n");
            tf.setText("");       
        }
        else
        {   
            int i;
            if ((i = playerList.getSelectedIndex()) > -1)
            {
               tw.WriteMessage("=" + ((String[]) players.elementAt(i))[1] + "\n" + tf.getText() + "\n\n");            
               tf.setText("");       
            }
        }        
    }
    
    public void keyTyped(KeyEvent e)
    {
        if (e.getKeyChar() == '\n')
        {
            actionPerformed(null);
        }
    }
    public void keyPressed(KeyEvent e) {}
    public void keyReleased(KeyEvent e) {}
    public void itemStateChanged(ItemEvent e)
    {
        tw.swapChats();
    }

    public void show()
    {
        dlg.setState(false);
        win.setState(true);
        super.show();
    }

    public void reset()
    {
        playerList.clear();
        ta.setText("");
        hide();
    }

}