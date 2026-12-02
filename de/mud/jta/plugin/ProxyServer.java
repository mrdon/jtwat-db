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

import de.mud.jta.Plugin;
import de.mud.jta.PluginConfig;
import de.mud.jta.FilterPlugin;
import de.mud.jta.VisualPlugin;
import de.mud.jta.PluginBus;

import de.mud.terminal.vt320;

import de.mud.jta.event.ConfigurationListener;
import de.mud.jta.event.OnlineStatusListener;
import de.mud.jta.event.TerminalTypeListener;
import de.mud.jta.event.WindowSizeListener;
import de.mud.jta.event.LocalEchoListener;
import de.mud.jta.event.FocusStatus;
import de.mud.jta.event.ReturnFocusListener;
import de.mud.jta.event.AppletListener;
import de.mud.jta.event.SoundRequest;
import de.mud.jta.event.TelnetCommandRequest;
import de.mud.jta.StreamListener;

import java.awt.*;

import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import java.awt.event.FocusListener;
import java.awt.event.FocusEvent;

import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.ClipboardOwner;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.DataFlavor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;


import java.net.URL;
import java.net.MalformedURLException;
import java.net.ServerSocket;
import java.net.InetAddress;

import java.util.Properties;
import java.util.Hashtable;
import java.util.Enumeration;

/**
 * The terminal plugin represents the actual terminal where the
 * data will be displayed and the gets the keyboard input to sent
 * back to the remote host.
 * <P>
 * <B>Maintainer:</B> Matthias L. Jugel
 *
 * @version $Id: ProxyServer.java,v 1.5 2001/08/07 20:36:02 badboy_tw2002 Exp $
 * @author Matthias L. Jugel, Marcus Meißner
 */
public class ProxyServer extends Plugin 
  implements FilterPlugin, VisualPlugin, ActionListener, StreamListener, Runnable {

  private final static int debug = 0;
  
  private Hashtable connections;
  private int maxConnectionId;
  boolean acceptConnections = false;

  private boolean localecho_overridden = false;

  private int listenport = 23;
  private boolean acceptExternalConnections = false;

  private ServerSocket ss;   
  private Thread server;

  private PipedInputStream inputStream;
  private PipedOutputStream outputStream;

  /**
   * Create a new terminal plugin and initialize the terminal emulation.
   */
  public ProxyServer(final PluginBus bus, final String id) {
    super(bus, id);


    bus.registerPluginListener(new ConfigurationListener() {
      public void setConfiguration(PluginConfig config) {
        configure(config);
      }
    });
    
    connections = new Hashtable();
    maxConnectionId = 0;

    TW.getTW().addStreamListener(this, false);
  }

  private void configure(PluginConfig cfg) {
  }

  public OutputStream getOutputStream() { 
        
      if (outputStream == null) 
      {  
          try 
          { 
              inputStream = new PipedInputStream();
              outputStream = new PipedOutputStream(inputStream);
          } catch (IOException e)
          { 
              e.printStackTrace();
          }
      }
      
      return outputStream;
  }

  public InputStream getInputStream() { 
        
      if (inputStream == null) 
      {  
          try 
          { 
              inputStream = new PipedInputStream();
              outputStream = new PipedOutputStream(inputStream);
          } catch (IOException e)
          { 
              e.printStackTrace();
          }
      }
      
      return inputStream;
  }


  public void closeOutputStream()
  {
	if (outputStream != null)
	{
          try 
          { 
	      inputStream.close();
	      inputStream = null;	
              outputStream.close();
              outputStream = null;
          } catch (IOException e)
          { 
              e.printStackTrace();
          }  
	}
  }


  public Component getPluginVisual() {return null;}

  Menu theMenu;
  MenuItem start, stop;
  public Menu getPluginMenu()
  {
	if (theMenu == null)
	{
		theMenu = new Menu("Proxy");
	        start = new MenuItem("Start Proxy...");
		start.addActionListener(this);
		theMenu.add(start);
		stop = new MenuItem("Stop Proxy");
		stop.addActionListener(this);
		theMenu.add(stop);
		stop.setEnabled(false);
	}
	
	return theMenu;
  }
		

  public void actionPerformed(ActionEvent e)
  {
  	if (e.getSource() == start)
	{
	    if (server == null)
	    {	
    		ProxyPortDialog dlg = new ProxyPortDialog(de.mud.jta.Main.frame, listenport);
    		
	    	if (dlg.doDialog())
		    {
    		 	listenport = dlg.port;
                acceptExternalConnections = dlg.external;
	    		acceptConnections = true;
		    	server = new Thread(this);
    			server.start();
	    		start.setEnabled(false);
		    	stop.setEnabled(true);
    		}   
	    }
	}
	else if (e.getSource() == stop)
	{
	    if (server != null)
	    {
	    	acceptConnections = false;
            
            try
            {
                ss.close();
            } catch (Exception er)
            {
                System.out.println("Error shutting down server socket!!!");
                er.printStackTrace();
            }
            
            ss = null;
            server = null;
            
            Enumeration en = connections.elements();
            while (en.hasMoreElements())
            {
                ((ProxyConnection) en.nextElement()).shutdown();
            }          
            
            connections.clear();
            maxConnectionId = 0;
		    stop.setEnabled(false);
    		start.setEnabled(true);
	    }			
	}
  }

  protected FilterPlugin source;

  public void setFilterSource(FilterPlugin source) {
    this.source = source;
  }

  public int read(byte[] b) throws IOException 
  { 
    //I THINK THE NO TEXT PROBLEM COMES FROM HERE!!! ITS JUST LOOPING! PERHAPS WE SHOULD SLEEP?
  
    
    int len = getInputStream().read(b);

    
    if (server != null && len > 0)	    	
    {
        //our server is running.  Spit out the input to all the listening terminals.
        synchronized (this)
        {
        	try 
	        {
            	    Enumeration e = connections.elements();
	                while (e.hasMoreElements())
    	            {
    	                OutputStream co = ((ProxyConnection) e.nextElement()).getClientOutputStream();
                        if (co != null)
                        {
                            co.write(b, 0, len);
                        }
    	            }                 
    	    }
        	catch (IOException e)
	        {
        	    e.printStackTrace();
                inputStream.close();
                inputStream = null;
                len = -1;
	        }
        }
    }
    
    if (len == 0)
        System.out.println("ZERO READ!!!");
    
    return len;
  }

  public synchronized void write(byte[] b) throws IOException {
    source.write(b);
  }

  public synchronized void removeConnection(int id)
  {
        connections.remove(new Integer(id));
  }

  public void run()
  {
        try 
        {
    		ss = new ServerSocket(listenport);
            InetAddress serverAddress = ss.getInetAddress();
            while (acceptConnections)
            {
                java.net.Socket s = ss.accept();
                
                if (acceptExternalConnections || serverAddress.equals(s.getInetAddress()) || s.getInetAddress().getHostAddress().equals("127.0.0.1"))
                {              
                    ProxyConnection pc = new ProxyConnection(maxConnectionId, s, this);
                    (new Thread(pc)).start();
                    connections.put(new Integer(maxConnectionId), pc);
                    maxConnectionId++;                
                }
                else
                {
                    System.out.println("Refusing connection from " + s.getInetAddress());
                    s.close();
                }
            }                       
		}
        catch (IOException e)
		{
    		if (acceptConnections)
                e.printStackTrace();    
            else
                System.out.println("Server socket closed.");    
        }
        System.out.println("Server thread exiting");
  }
}

class ProxyConnection implements Runnable
{
    java.net.Socket clientSocket;
    OutputStream clientSocketOut;
    InputStream clientSocketIn;
    ProxyServer proxy;
    int id;
    boolean stayConnected = true;   
    
    public ProxyConnection(int i, java.net.Socket s, ProxyServer p)
    {
   
        id = i;
        clientSocket = s;
        proxy = p;
    }
    
    public OutputStream getClientOutputStream() { return clientSocketOut; }

    public synchronized void shutdown()
    {
        System.out.println("shutdown(): Shutting down client " + id + "...");
        try{   
            stayConnected = false;         
            clientSocketOut.close();
    	    clientSocketOut = null;
            clientSocketIn.close();
        	clientSocketIn = null;
            clientSocket.close();
            clientSocket = null;
            proxy.removeConnection(id);
        }
        catch (IOException e)
        {
            System.out.println("shutdown(): Error shutting down client: " + id);
            e.printStackTrace();
        }    
    }

       
    public void run()
    {  
        try
        {
            //these codes tell the client to turn off local echo
            //stolen from the jta telnet protocol handler
            clientSocketOut = clientSocket.getOutputStream();
            clientSocketIn = clientSocket.getInputStream();	        


            byte localOff[] = {(byte) 255, (byte) 251, (byte) 1};
            clientSocketOut.write(localOff);

            byte readBytes[] = new byte[512];
            byte writeBytes[];
            int len = 0;
            while(stayConnected && len >= 0)
            {
            	len = clientSocketIn.read(readBytes);
    	    
                if (len > 0)
                {
                	writeBytes = new byte[len];		
                	int counter2 = 0;
    	            //strip out linefeeds
        	        for (int counter = 0; counter < len; counter++)
            	    {	
                        if (readBytes[counter] == 255)
                        {
                            counter += 3;
                        }		
            	    	else if (readBytes[counter] != 10)
                		{                       
            	    		writeBytes[counter2] = readBytes[counter];
        	        		counter2++;
        		        }
                	}
            	    proxy.write(writeBytes);								
                }
            }   
         } catch (Exception e) {
            System.out.println("run(): Client shutting down: " + e);
         } finally {
            if (stayConnected) shutdown();
         }
    }

    

}

class ProxyPortDialog extends Dialog implements ActionListener
{
	boolean result = false;
    
    public int port;
    public boolean external;
    
	TextField porttf;
	Button ok, cancel;
    Checkbox externalcb;
	
	public ProxyPortDialog(Frame f, int dport)
	{
		super (f, "Start Proxy", true);
		
        port = dport;
        external = false;
        
		setLayout(new BorderLayout());
		Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
		p.add(new Label("Listen on port "));
		p.add(porttf = new TextField(Integer.toString(dport), 5));
		add(p, BorderLayout.NORTH);

		add(externalcb = new Checkbox("Allow external connections: ", false), BorderLayout.CENTER);	

		p = new Panel(new FlowLayout(FlowLayout.CENTER));
		p.add(ok = new Button("Start"));
		ok.addActionListener(this);
		p.add(cancel = new Button("Cancel"));
		cancel.addActionListener(this);
		add(p, BorderLayout.SOUTH);

		pack();
        TW.centerDlg(this);
	}

	public boolean doDialog()
	{
		show();
		return result;
	}

	public void actionPerformed(ActionEvent e)
	{
		if (e.getSource() == ok)
		{
			port = Integer.parseInt(porttf.getText());
            external = externalcb.getState();
            result = true;
		}
		dispose();
	}
}

