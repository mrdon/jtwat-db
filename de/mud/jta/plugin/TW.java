/*
 * This file is part of "The Java Telnet Application".
 *
 * This is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 2, or (at your option)
 * any later version.
 *
 * "The Java Telnet Application" is distributed in the hope that it will be 
 * useful, but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this software; see the file COPYING.  If not, write to the
 * Free Software Foundation, Inc., 59 Temple Place - Suite 330,
 * Boston, MA 02111-1307, USA.
 */

package de.mud.jta.plugin;

import java.applet.*;
import de.mud.jta.Plugin;
import de.mud.jta.PluginBus;
import de.mud.jta.PluginConfig;
import de.mud.jta.FilterPlugin;
import de.mud.jta.VisualPlugin;
import de.mud.jta.event.AppletListener;
import de.mud.jta.event.SocketRequest;
import de.mud.telnet.ScriptHandler;
import de.mud.jta.event.OnlineStatusListener;

import java.util.Properties;
import java.util.Hashtable;
import java.util.Vector;
import java.util.Enumeration;

import java.io.*;
import java.net.URL;

import java.awt.*;
import java.awt.event.*;
import TWHelp.*;

import EDU.auburn.VGJ.gui.GraphWindow;
import EDU.auburn.VGJ.VGJ;

import java.lang.reflect.Method;
import de.mud.jta.StreamListener;
import de.mud.jta.StreamProducer;

/*
 * @version $Id: TW.java,v 1.64 2001/08/24 06:15:58 dahammer2 Exp $
 * @author  Matthias L. Jugel, Marcus Meiﬂner
 */

public class TW extends Plugin implements FilterPlugin, VisualPlugin, ActionListener, StreamProducer, StreamListener, TWClient, Runnable
{
 
  static String version = "J-TWAT VERSION " + de.mud.jta.Main.version + " Beta";
  
  static TW onlyTW = null;
  static public TW getTW() {return onlyTW;}
  
  String scripts[] = {"TWHelp.AllInOneTransferScript",
  					  "TWHelp.BustPlanets",
                      "TWHelp.BuyRefurbScript",
					  "TWHelp.BuyPClassScript",
                      "TWHelp.ColonizeScript",
                      "TWHelp.EprobeExplore",
                      "TWHelp.ExploreShipScript",                      
                      "TWHelp.MegaJettisonScript",
                      "TWHelp.SimpleMoveScript",
                      "TWHelp.PlanetSellProductScript",
					  "TWHelp.PlanetWarpInScript",
					  "TWHelp.PhotonEnterScript",
					  "TWHelp.PhotonWatchScript",
					  "TWHelp.PhotonPlanetScript",
					  "TWHelp.PortBuyDownScript",
                      "TWHelp.PortPairTradeScript",                      
                      "TWHelp.SDTScript",
					  "TWHelp.ShipCaptureScript",
                      "TWHelp.SSTScript",
                      "TWHelp.SSTScript2",
                      "TWHelp.SSMScript",
					  "TWHelp.TestScript",
                      "TWHelp.TestScript2",
					  "TWHelp.KillPorts",
                      "TWHelp.ZTM"};
                      
  String analysis[] = {"TWHelp.PortPairAnalysis",
                      "TWHelp.EvilPairAnalysis",
                      "TWHelp.BustAnalysis",
                      "TWHelp.SSSAnalysis",
					  "TWHelp.DeadEndAnalysis",
					  "TWHelp.BubbleAnalysis",
					  "TWHelp.NearestFighterAnalysis",
                      "TWHelp.SectorAnalysis"};
  String storage[] =  {"TWHelp.JTWATFileStorageModule",
                       "TWHelp.CIMFileStorageModule",
                       "TWHelp.HTTPGetStorageModule",
                       "TWHelp.XMLFileStorageModule"};
  static final String defaultStorage = "TWHelp.XMLFileStorageModule";  
 
  PipedOutputStream toHelper;
  PipedInputStream toHelperEndStream;
  
  Applet theapplet;
  Frame theFrame;
  boolean isAppletValue;
  public boolean isApplet() { return isAppletValue; }
   
  ChatDialog chatd = null;
  ChatFrame chatf = null;     
  AnalysisDialog anald = null;
  StorageModuleSelectDialog storaged = null;
  ConnectionDialog connectiond = null;
  MacroDialog macrod = null;
  ViewLogDialog logd = null;

  Panel panel;
  Choice scriptList;
  Hashtable scriptClasses;
  Button run, stop, updateDB, chatb, analdb, macrob, graphb;

  boolean onlineStatus;
      
 public TW(PluginBus bus, final String id) {
    super(bus, id);
 
    final TW theTW = this;
    onlyTW = this;
 
    onlineStatus = false;
 
    System.out.println(version);
    
    //first get our frame if there is one   
    try
    {
      if (de.mud.jta.Main.frame != null)
      {
          theFrame = de.mud.jta.Main.frame;
      }
    } catch (Exception e)
    {
        //just in case this is an applet and they didn't include the Main class
        System.err.println("de.mud.jta.Main class not found -- assuming this is an applet");
    }
    

    //toggle us on and offline    
    bus.registerPluginListener(new OnlineStatusListener() {
      public void online() {
            TWHelper helper = TWSession.getCurrentSession().getHelper();
            onlineStatus = true;
            
            if (connect != null && disconnect != null)
            {
                connect.setEnabled(false);
                disconnect.setEnabled(true);
            }

            if (helper != null && !helper.getOnline())
                helper.setOnline(true);               
                
            (new Thread(TW.this)).start();              
      }

      public void offline() {
          TWHelper helper = TWSession.getCurrentSession().getHelper();      
          onlineStatus = false;
          
          if (connect != null && disconnect != null)
          {
              connect.setEnabled(true);
              disconnect.setEnabled(false);
          }
          if (helper != null && helper.getOnline())
            helper.setOnline(false);
        
          //close all the output streams
          for (int counter = 0; counter < streamListeners.size(); counter++)
          {
              ((StreamListener) streamListeners.elementAt(counter)).closeOutputStream();
          }

          for (int counter = 0; counter < streamListenersFiltered.size(); counter++)
          {
              ((StreamListener) streamListenersFiltered.elementAt(counter)).closeOutputStream();
          }
          
            
      }
    });    
  
    //load our children
    chatf = new ChatFrame("Chat", this);  
    
    if (theFrame != null)
   
    {
        chatd = new ChatDialog(theFrame, "Chat", this);
        anald = new AnalysisDialog(theFrame);
        storaged = new StorageModuleSelectDialog(theFrame, "Save Information");    
        connectiond = new ConnectionDialog(theFrame);
        macrod = new MacroDialog(theFrame);
        logd = new ViewLogDialog(theFrame); 

        for (int counter = 0; counter < analysis.length; counter++)
        {
            anald.addAnalysis(analysis[counter]);
        }    

        for (int counter = 0; counter < storage.length; counter++)
        {            
            storaged.addStorageModule(storage[counter]);
        }    


    }
   
    //this is the panel for the toolbar
    panel = new Panel(new FlowLayout(FlowLayout.LEFT));
        
    //now store all our modules (eventually the modules will be stored in a configuration file)
    //scripts go into the choice owned by this class
    scriptList = new Choice();
	scriptClasses = new Hashtable();    
    Hashtable scriptMenus = new Hashtable();
    for (int counter = 0; counter < scripts.length; counter++)
    {
        String name = TWSession.getCurrentSession().addScript(scripts[counter]);
        if (name != null)
        {
            scriptList.addItem(name);
            scriptClasses.put(name, scripts[counter]);        
            String category;
            if ((category =TWSession.getCurrentSession().getScriptCategory(scripts[counter])) != null)
            {
                Menu cMenu;
                if ((cMenu = (Menu) scriptMenus.get(category)) == null)
                {
                    cMenu = new Menu(category, true);
                    getScriptMenu().add(cMenu);
                    scriptMenus.put(category, cMenu);
                }
                
                MenuItem s = new MenuItem(name);
                s.addActionListener(this);
                cMenu.add(s);
            }
            else
            {
                MenuItem s = new MenuItem(name);
                s.addActionListener(this);
                getScriptMenu().add(s);
            }


        }
    }    
    panel.add(scriptList);



    //make all our buttons 
    run = new Button("RUN");
    run.addActionListener(this);
    panel.add(run);
    stop = new Button("STOP");
    stop.addActionListener(this);
    panel.add(stop);
    stop.setEnabled(false);
    updateDB = new Button("Update DB");
    updateDB.addActionListener(this);
    panel.add(updateDB);
    chatb = new Button("Show Chat");
    chatb.addActionListener(this);
    panel.add(chatb);   
    analdb = new Button("Show Analysis");
    analdb.addActionListener(this);
    panel.add(analdb);   
    macrob = new Button("Show Macro");
    macrob.addActionListener(this);
    panel.add(macrob);
    graphb = new Button("Show Map");
    graphb.addActionListener(this);
    panel.add(graphb);


    //start up the session
    TWSession.getCurrentSession().setClient(this);
    TWSession.getCurrentSession().init();       
    
   

  }


  /**
   * Continuously read from our back end and display the data on screen.
   */
  public void run() {
    byte[] t, b = new byte[256];
    int n = 0;
    while(n >= 0) 
      n = read(b);
  }

  TWStorageModule lastSave = null;
  public void actionPerformed(ActionEvent evt) {
    if (evt.getSource() == stop)
    {
        TWSession.getCurrentSession().getHelper().stopScript();
    }
    else if (evt.getSource() == run)
    {
        try {
            TWScript s = TWSession.getCurrentSession().getNewScript((String) scriptClasses.get(scriptList.getSelectedItem()));
            TWSession.getCurrentSession().getHelper().prepareScript(s);
        } catch (Exception ie) {
            //ie.fillInStackTrace();
            ie.printStackTrace();
        }
    }
    else if (evt.getSource() == updateDB || evt.getSource() == updateDBMenu)
    {
        TWSession.getCurrentSession().getHelper().prepareScript(new DatabaseUpdateScript());
    }       
    else if (evt.getSource() == chatb || evt.getSource() == viewChat)
    {
        flipChat();
    }
    else if (evt.getSource() == analdb || evt.getSource() == viewAnalysis)
    {
        flipAnalysis();
    }
    else if (evt.getSource() == macrob || evt.getSource() == viewMacro)
    {
        flipMacro();
    }
    else if (evt.getSource() == graphb)
    {
        TWSession.getCurrentSession().getMap().flipWindow();
    }
    else if (evt.getSource() == loadDB)
    {
        try
        {
            TWStorageModule tstorage = TWSession.getCurrentSession().getNewStorageModule(defaultStorage);
            if (tstorage.read())              
            {
                lastSave = tstorage;
                saveDB.setEnabled(true);         
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }       
    }
    else if (evt.getSource() == saveDB)
    {
        if (lastSave != null)
        {
            lastSave.write(true);
        }
    }
    else if (evt.getSource() == saveAsDB)
    {
        try
        {
            TWStorageModule tstorage = TWSession.getCurrentSession().getNewStorageModule(defaultStorage);
            if (tstorage.write(false))              
            {
                lastSave = tstorage;
                saveDB.setEnabled(true);         
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }     
    }
    else if (evt.getSource() == importb)
    {
        storaged.setTitle("Import Game");
        storaged.show();
        if (storaged.getSelection() != null)
        {
            try
            {
                TWStorageModule tstorage = TWSession.getCurrentSession().getNewStorageModule(storaged.getSelection());
                tstorage.read();
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
    }
    else if (evt.getSource() == export)
    {
        storaged.setTitle("Export Game");
        storaged.show();
        if (storaged.getSelection() != null)
        {
            try
            {
                TWStorageModule tstorage = TWSession.getCurrentSession().getNewStorageModule(storaged.getSelection());
                tstorage.write();              
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        }
     }
     else if (evt.getSource() == resetHelper)
     {
        TWSession.getCurrentSession().resetSession();
        TWSession.getCurrentSession().init();

        anald.reset();
        analdb.setLabel("Show Analysis");
        chatd.reset();
        chatf.reset();
        chatb.setLabel("Show Chat");
        macrob.setLabel("Show Macro");
     }
     else if (evt.getSource() == connect)
     {
        connectiond.show();
        if (connectiond.getAddress() != null)
        {
            bus.broadcast(new SocketRequest(connectiond.getAddress().getAddress(), connectiond.getAddress().getPort()));
        }
     }
     else if (evt.getSource() == disconnect)
     {
          bus.broadcast(new SocketRequest());             
     }
     else if (evt.getSource() == option)
     {
        (new OptionsDialog(theFrame)).show();        
     }
     else if (evt.getSource() == submitBug)
     {
        (new SubmitBugDialog(theFrame)).show();        
     }
     else if (evt.getSource() == submitFeature)
     {
        (new FeatureRequestDialog(theFrame)).show();        
     }
     else if (evt.getSource() == viewLog)
     {
        if (logd.isShowing())
            logd.hide();
        else
            logd.show();    
     }
     else if (evt.getSource() == startLogging)
     {
        FileDialog dlg = new FileDialog(getFrame(), "Open a File for Logging", FileDialog.LOAD);
        dlg.show();
        
        if (dlg.getDirectory() != null && dlg.getFile() != null)
        {
            startLogging.setEnabled(false);
            stopLogging.setEnabled(true);
            logFileName = dlg.getDirectory() + dlg.getFile();
            addStreamListener(this, true);
        }
     }
     else if (evt.getSource() == stopLogging)
     {
         startLogging.setEnabled(true);
         stopLogging.setEnabled(false);
         removeStreamListener(this);
     }

     
     
     //THIS MUST BE AT THE BOTTOM
     else if (evt.getSource() instanceof MenuItem && scriptClasses.get(((MenuItem) evt.getSource()).getLabel()) != null)
     {
         try {
             TWScript s = TWSession.getCurrentSession().getNewScript((String) scriptClasses.get(((MenuItem) evt.getSource()).getLabel()));             
             TWSession.getCurrentSession().getHelper().prepareScript(s);
         } catch (Exception ie) {
             //ie.fillInStackTrace();
             ie.printStackTrace();
         } 
     }
     else
     {
        System.out.println(evt.getSource());
     }




  }
  
  public Component getPluginVisual() {
    return panel;
  }

  Menu pluginMenu;
  MenuItem connect, disconnect, loadDB, saveDB, saveAsDB, resetHelper, option;
  MenuItem export, importb;
  public Menu getPluginMenu() {
    if (pluginMenu != null)
        return pluginMenu;
        
    pluginMenu = new Menu("File");
    
    connect = new MenuItem("Connect...");
    connect.addActionListener(this);
    pluginMenu.add(connect);
    disconnect = new MenuItem("Disconnect");
    disconnect.addActionListener(this);
    pluginMenu.add(disconnect);    
    resetHelper = new MenuItem("Reset Helper");
    resetHelper.addActionListener(this);
    pluginMenu.add(resetHelper);
    pluginMenu.add(new MenuItem("-"));
    loadDB = new MenuItem("Open Game...");
    loadDB.addActionListener(this);
    pluginMenu.add(loadDB);
    saveDB = new MenuItem("Save Game");
    saveDB.addActionListener(this);
    saveDB.setEnabled(false);
    pluginMenu.add(saveDB);        
    saveAsDB = new MenuItem("Save Game As...");
    saveAsDB.addActionListener(this);
    pluginMenu.add(saveAsDB);    
    pluginMenu.add(new MenuItem("-"));
    pluginMenu.add(importb = new MenuItem("Import..."));
    importb.addActionListener(this);
    pluginMenu.add(export = new MenuItem("Export..."));
    export.addActionListener(this);   
    pluginMenu.add(new MenuItem("-"));
    option = new MenuItem("Game Options...");
    option.addActionListener(this);
    pluginMenu.add(option);   
    
    return pluginMenu;    
  }

  Menu toolMenu;
  MenuItem viewChat, viewAnalysis, viewMacro, updateDBMenu, startLogging, stopLogging;
  public Menu getToolMenu() {
    if (toolMenu != null)
        return toolMenu;
        
    toolMenu = new Menu("Tools");
    
    viewChat = new MenuItem("View Chat");
    viewChat.addActionListener(this);
    toolMenu.add(viewChat);
    viewAnalysis = new MenuItem("View Analysis");
    viewAnalysis.addActionListener(this);
    toolMenu.add(viewAnalysis);    
    viewMacro = new MenuItem("View Macro");
    viewMacro.addActionListener(this);
    toolMenu.add(viewMacro);
    toolMenu.add(new MenuItem("-"));
    updateDBMenu = new MenuItem("Update DataBase");
    updateDBMenu.addActionListener(this);
    toolMenu.add(updateDBMenu);
    toolMenu.add(new MenuItem("-"));
    toolMenu.add(startLogging = new MenuItem("Start Logging..."));
    startLogging.addActionListener(this);
    toolMenu.add(stopLogging = new MenuItem("Stop Logging"));
    stopLogging.addActionListener(this);
    stopLogging.setEnabled(false);


    return toolMenu;    
  }

  Menu debugMenu;
  MenuItem submitBug, submitFeature, viewLog;
  public Menu getDebugMenu() {
    if (debugMenu != null)
        return debugMenu;
        
    debugMenu = new Menu("Debug");
    
    viewLog = new MenuItem("View Error Log");
    viewLog.addActionListener(this);
    debugMenu.add(viewLog);        
    debugMenu.add(new MenuItem("-"));    
    submitBug = new MenuItem("Submit a Bug");
    submitBug.addActionListener(this);
    debugMenu.add(submitBug);
    submitFeature = new MenuItem("Submit a Feature Request");
    submitFeature.addActionListener(this);
    debugMenu.add(submitFeature);

    return debugMenu;    
  }

  Menu scriptMenu;
  public Menu getScriptMenu() {
    if (scriptMenu == null)        
    {
        scriptMenu = new Menu("Scripts");
    }

    return scriptMenu;    
  }
    


  FilterPlugin source;

  public void setFilterSource(FilterPlugin source) {
    this.source = source;
  }


  String longString = new String("");
  public int read(byte[] b) {
    int result = -1;    
    
    try 
    {       
        result = source.read(b);     

        if (result > -1)
        {
            //send out to all our listeners
            for (int counter = 0; counter < streamListeners.size(); counter++)
            {
                OutputStream o = ((StreamListener) streamListeners.elementAt(counter)).getOutputStream();
                o.write(b, 0, result);
                o.flush();                

            }
        
            //take out the ansi stuff and send out to all the listeners that want filtered info
            byte c[] = new byte[b.length];
            int result2 = stripAnsi(b, c, result);
            
            for (int counter = 0; counter < streamListenersFiltered.size(); counter++)
            {
                OutputStream o = ((StreamListener) streamListenersFiltered.elementAt(counter)).getOutputStream();
                o.write(c, 0, result2);
                o.flush();                
            }
        }

    }
    catch (IOException e)
    {
        e.printStackTrace();
    }  
     
    return result;
  }

  
  int NORMAL = 0, ESCAPE = 1, ESCAPE2 = 2, ESCAPE_STRING = 3;
  int ansiState = NORMAL;  
  //hand made lexer to strip out pesky ansi escape codes
  //we don't want the overhead of another lexer, and we can't do it in the full lex
  public int stripAnsi(byte[] b, byte[]c, int amount)
  { 
    int counter, rCounter, numbytes;
    
    numbytes = c.length;
    rCounter = 0;
    for (counter = 0; counter < amount; counter++)
    {
        char current = (char) b[counter];
        switch (ansiState)
        {
            case 0: //NORMAL:
              if (current != 27 && current != 0) //get rid of those pesky nulls              
              {
                  c[rCounter] = b[counter];
                  rCounter++;
              }
              else if (current == 27)
              {
                  ansiState = ESCAPE;
              }
            break;
            case 1: //ESCAPE:
              if (current == '[' || Character.isDigit(current))
              {
                  ansiState = ESCAPE2;
              }
              else if (current == '\"')
              {
                  ansiState = ESCAPE_STRING;

              }
              break;
            case 2: //ESCAPE2
              if (Character.isLetter(current))
              {
                ansiState = NORMAL;
              }
              else if (current == '[' || Character.isDigit(current))
              {
                  ansiState = ESCAPE2;
              }
              else
              {
                ansiState=ESCAPE;
              }
            break;
            case 3: //ESCAPE_STRING:
              if (current == '\"')
              {
                  ansiState = ESCAPE;
              }
            break;
        }
    }
    
    return rCounter;
  }

  public void printString(String s)
  {
      for (int counter = 0; counter < streamListeners.size(); counter++)
      { 
          try
          {
              OutputStream o = ((StreamListener) streamListeners.elementAt(counter)).getOutputStream();
              o.write(s.getBytes());
              o.flush();                
           } catch (IOException e)
           {
                e.printStackTrace();
           }
       }
  }    
  
  public synchronized void write(String s) {
    write(s.getBytes());
  }
  
  public synchronized void write(byte[] b) 
  {
    if (macrod.isRecording())
    {
        macrod.addCharacter(new String(b));
    }
  
    try
    {
        source.write(b);       
    }
    catch (IOException e)
    {
        System.out.println("IOEXCEPTION");
    }
    
  }

  public synchronized void WriteMessage(String s)
  {
    write(s);
  }

  public void writeChat(String s)
  {
    if (chatd == null)          
        chatd = new ChatDialog(theFrame, "Chat", this);
    chatd.addMessage(s);
    if (chatf == null)
    {
        chatf = new ChatFrame("Chat", this);
    }
    chatf.addMessage(s);
  }
  
  public void scriptStarted()
  {
      run.setEnabled(false);
      stop.setEnabled(true);
  }
  
  public void scriptStopped()
  {
    run.setEnabled(true);
    stop.setEnabled(false);
  }
  
  public boolean prepareScript(Component c, String help)
  {
      ScriptDialog d = null;
      boolean result = true;

      if (c != null) 
      {
          d = new ScriptDialog(theFrame, c, help);
          result = d.doDialog();
      }
      return result;
  }
  
  public void updateStatus()
  {
     TWStatus t = TWStatus.getTWStatus();

     if (theapplet != null)     
         theapplet.showStatus(version);

     if (t != null)
     {
        t.updateStatus(TWSession.getCurrentSession().getInfo().ti.toString());
     }
  }
  
  public void updatePlayerList(Vector list)
  {
      if (chatd == null)          
          chatd = new ChatDialog(theFrame, "Chat", this);
      if (chatf == null)
          chatf = new ChatFrame("Chat", this);

      chatd.setPlayerList(list);
      chatf.setPlayerList(list);
  }
      
  public void flipAnalysis()
  {
      if (anald.isShowing())
      {
         anald.hide();
         analdb.setLabel("Show Analysis");
      }
      else
      {
         anald.show();
         analdb.setLabel("Hide Analysis");
      }
  }

  public void flipMacro()
  {
     if (macrod.isShowing())
     {
        macrod.hide();
        macrob.setLabel("Show Macro");
     }
     else
     {
        macrod.show();
        macrob.setLabel("Hide Macro");        
     }
  }

  boolean useDlg = true; 
  public void flipChat()
  {
      if (chatd == null)
          chatd = new ChatDialog(theFrame, "Chat", this);
      if (chatf == null)
          chatf = new ChatFrame("Chat", this);
        
      Window twin;
        
      if (useDlg)
      {
          twin = chatd;
      }
      else
      {
         twin = chatf;
      }
      
      if (twin.isShowing())
      {
        twin.hide();
        chatb.setLabel("Show Chat");
      }
      else
      {
        twin.show();
        chatb.setLabel("Hide Chat");
      }
  }
  
  public void swapChats()
  {
      if (chatd == null)
          chatd = new ChatDialog(theFrame, "Chat", this);
      if (chatf == null)
          chatf = new ChatFrame("Chat", this);

      if (chatd.isShowing())
      {
         chatd.hide();
         chatf.show();
         useDlg = false;
      }
      else
      {
         chatd.show();
         chatf.hide();
         useDlg = true;
      }
  } 

  public Frame getFrame()
  {
    return theFrame;
  }

  Vector streamListeners = new Vector();
  Vector streamListenersFiltered = new Vector();
  public void addStreamListener(StreamListener l, boolean filtered)
  {
    if (filtered)
        streamListenersFiltered.addElement(l);    
    else
        streamListeners.addElement(l);    
  }
  
  public void removeStreamListener(StreamListener l)
  {

    if (streamListeners.contains(l))
    {
        streamListeners.remove(l);
    }
    else
    {
        streamListenersFiltered.remove(l);
    }   
     
    l.closeOutputStream();
  }

  
  public boolean isOnline()
  {
        return onlineStatus;
  }

  public  int showMessageBox(String msg, int buttons)
  {
       MessageBox dlg = new MessageBox(theFrame, msg, buttons);
       dlg.show();
       return dlg.getResult();
  }
  
  public boolean doSaveOnExit()
  {
        int result = showMessageBox("Do you wish to save your game?", TWClient.YES + TWClient.NO + TWClient.CANCEL);
        boolean fresult = false;
        
        if (result == TWClient.YES)
        {
            if (lastSave != null)
            {
                System.out.println("just saving");
                lastSave.write(true);
            }
            else
            {
                try
                {
                    TWStorageModule tstorage = TWSession.getCurrentSession().getNewStorageModule(defaultStorage);
                    tstorage.write();
                }
                catch (Exception e)
                {
                    e.printStackTrace();
                }
            }

            fresult =  true;
        }
        else if (result == TWClient.NO)
        {
            fresult = true;
        }
        else if (result == TWClient.CANCEL)
        {
            fresult = false;
        }
        
        return fresult;
  }
  
  
  String logFileName;
  FileOutputStream logStream;
  public OutputStream getOutputStream()
  {
        if (logStream == null)
        {
            try
            {
                logStream = new FileOutputStream(logFileName, true);
            }
            catch (IOException e)
            {
                e.printStackTrace();
            }            
        }

        return logStream;
  }
  
  public void closeOutputStream()
  {
    if (logStream != null)
    {
        try
        {
            logStream.close();
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }        
        logStream = null;
    }
  }
  
  public static void centerDlg(Window w)
  {
    Rectangle rect = w.getParent().getBounds();
    w.setLocation(w.getParent().getLocation().x + (int) (rect.getWidth() - w.getBounds().getWidth()) / 2, w.getParent().getLocation().y + (int) (rect.getHeight() - w.getBounds().getHeight()) / 2);    
  }             
  
}

class MessageBox extends Dialog implements ActionListener
{
    Button ok,cancel,yes,no;
    int result;

    public MessageBox (Frame f, String msg, int buttons)
    {
        super (f, "J-TWAT Message", true);
        
        setLayout(new GridLayout(2,1));
        
        Panel p = new Panel(new FlowLayout(FlowLayout.CENTER));
        p.add(new Label(msg));
        add(p);


        p = new Panel(new FlowLayout(FlowLayout.CENTER));        
        ok = new Button("Ok");
        ok.addActionListener(this);
        if ((buttons & TWClient.OK) > 0) p.add(ok);
        yes = new Button("Yes");
        yes.addActionListener(this);        
        if ((buttons & TWClient.YES) > 0) p.add(yes);
        no = new Button("No");
        no.addActionListener(this);        
        if ((buttons & TWClient.NO) > 0) p.add(no);
        cancel = new Button("Cancel");
        cancel.addActionListener(this);        
        if ((buttons & TWClient.CANCEL) > 0) p.add(cancel);
        add(p);

        pack();      
        centerDlg();
    }
           
    public void centerDlg()
    {
        Rectangle rect = getParent().getBounds();
        setLocation(getParent().getLocation().x + (int) (rect.getWidth() - getBounds().getWidth()) / 2, getParent().getLocation().y + (int) (rect.getHeight() - getBounds().getHeight()) / 2);    
    }           
           
    public void actionPerformed(ActionEvent e)
    {
        if (e.getSource() == ok)
        {
            result = TWClient.OK;
        }
        else if (e.getSource() == cancel)
        {
            result = TWClient.CANCEL;
        }
        else if  (e.getSource() == yes)
        {
            result = TWClient.YES;        
        }
        else if  (e.getSource() == no)
        {
            result = TWClient.NO;        
        }
        dispose();
    }         

    public int getResult()
    {
        return result;
    }
     
}





