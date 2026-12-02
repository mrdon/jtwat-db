package TWHelp;

import java.awt.Component;
import java.awt.Frame;
import java.io.OutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;
import java.util.Date;

public class TWHelper extends TWObject implements de.mud.jta.StreamListener, Runnable
{
    public static final String JTWAT_COMMAND = "J-TWAT COMMAND :: ";
//    public static final String CLEAR_BUST = "CLEAR_BUST :: ";
//    public static final String REQUEST_BUST = "REQUEST_BUST :: ";


    public static boolean isSingular() {return true;}
    public static String getName() {return "";}
    public Object getPersistantInfo() {return null;}
    public void setPersistantInfo(Object info) {};



    private volatile Yylex lex;

 
    private Yytoken currentToken = null, internalToken = null;
    private int readState = 0;
    private TWScript currentScript = null;
    private Thread currentScriptThread = null;
    
    private volatile boolean stopped = false;
    
    private  TWClient client;
    private InputStream in;
 
    private boolean hasWritten = false;
 
    private Vector tokens;
 
    private boolean specialPauses = true;
    
    private boolean first = true, second = false, third = false;

    StringBuffer sendCache = new StringBuffer("");
    int skipToken = -1;

    volatile OutputStream theOutputStream;
 
    protected TWHelper()
    {              

    }

    volatile InputStream theInputStream = null;
    public void init()
    {
        client = TWSession.getCurrentSession().getClient();

        try
        {
            StreamPipe pipe = new StreamPipe();
            theOutputStream = pipe.out;
            theInputStream = pipe.in;
            client.addStreamListener(this, true);                
            lex = new Yylex(theInputStream);             
            lex.init();                
        }
        catch (Exception e)
        {   
            e.printStackTrace();
        }

        initEventLauncher();
        online = client.isOnline();
            
            
        tokens = new Vector();
    }

    // volatile: written by the UI/socket threads, read in the helper thread's loop
    private volatile boolean online = false;
    private volatile boolean helperGo = true;
    private Object sleepLock = new Object();
    
    
    public OutputStream getOutputStream() {
    
        if (theOutputStream == null)
        {
            try
            {
                StreamPipe pipe = new StreamPipe();
                theOutputStream = pipe.out;
                theInputStream = pipe.in;
                lex = new Yylex(theInputStream);              
                lex.init();                
            }
            catch (Exception e)
            {   
                e.printStackTrace();
            }
        }
    
        return theOutputStream;
    }

    public InputStream getInputStream() {
    
        if (theInputStream == null)
        {
            try
            {
                StreamPipe pipe = new StreamPipe();
                theOutputStream = pipe.out;
                theInputStream = pipe.in;
                lex = new Yylex(theInputStream);              
                lex.init();                
            }
            catch (Exception e)
            {   
                e.printStackTrace();
            }
        }
    
        return theInputStream;
    }
    
    public void closeOutputStream() {
        try
        {
            if (theOutputStream != null)
            {
                theInputStream.close();
                theInputStream = null;
                theOutputStream.close();
                theOutputStream = null;
            }
        } 
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
    
    public synchronized boolean getOnline() {return online;}
    public synchronized void setOnline(boolean o) {
        online = o;
        if (online)
        {
            synchronized (sleepLock) {
                sleepLock.notify();
            }
            
        }
    }

    public void shutdown() {
        helperGo = false;

        synchronized(sleepLock)
        {
            sleepLock.notifyAll();
        }
        if (timerThread != null)       
            timerThread.interrupt();
        
        if (currentScript != null)
        {
            //aww shit, we've gotta wrestle this cowpoke down
            System.out.println("Killing the script");
            killScript();
        }
        
        stopEventLoop = true;
        
        client.removeStreamListener(this);
        
        // Wait (briefly) for the helper thread to finish. This runs on the UI
        // thread, so never wait forever.
        long deadline = System.currentTimeMillis() + 3000;
        while (!exited && System.currentTimeMillis() < deadline)
        {
            if (helperThread != null)
                helperThread.interrupt();
            try
            {
                Thread.sleep(100);
            } catch (InterruptedException e)
            {
                break;
            }
        }
        if (!exited)
            System.out.println("Helper thread did not stop in time; continuing");
    }

    private volatile boolean scriptDead = false;
    private Object deadScriptLock = new Object();
    public void killScript() 
    {
        synchronized (this)
        {
            stopScript();
            scriptDead = true;
            notifyAll();            
        }

        synchronized (deadScriptLock)
        {          
            try {
                System.out.println("Going to sleep while waiting for the script");
                deadScriptLock.wait(5000);  // don't hang the caller if the script never ends
                System.out.println("The script is dead man.");                
            } catch (InterruptedException e)
            {
            e.printStackTrace();
            }
        }        
    }

    volatile boolean exited = false;
    Thread helperThread, timerThread;
    public void run()
    {
        //loop forever, setting the current
        helperThread = Thread.currentThread();
        while (helperGo) 
        {
            if (!online)
            {
                if (currentScript != null)
                {
                    killScript();
                }

            
                synchronized (sleepLock)
                {
                    try {                   
                        System.out.println("GOING TO SLEEP!!!");                    
                        sleepLock.wait();
                        System.out.println("WAKING UP!!!");                        
                    } catch (InterruptedException e)
                    {
                        System.out.println("I GOT INTERUPPTED!!!");                    
                    }
                }                
            }
        
                try {

                    Yytoken y = null;
                    Yylex currentLex = lex;
                    if (currentLex == null)
                    {
                        // The stream broke; getOutputStream() makes a new one on the
                        // next data from the server. Wait instead of spinning.
                        synchronized (sleepLock)
                        {
                            try {
                                sleepLock.wait(250);
                            } catch (InterruptedException ie) {
                                // shutdown() interrupts us; the loop re-checks helperGo
                            }
                        }
                        continue;
                    }
                    currentLex.setInfo(TWSession.getCurrentSession().getInfo());
                    y = currentLex.yylex();

                    
                    if (first && y != null && y.id == Yytoken.MAIN_PROMPT)
                    {
                        doUpdate();
                        writeResponse("I");
                        timerThread = new Thread(new Runnable() {
                            public void run()
                            {
                                while (helperGo)
                                {
                                    try {
                                        Thread.currentThread().sleep(10000);
                                   //     if (currentScript != null) doUpdate();
                                    } catch (InterruptedException e) { break;}
                                }
                                System.out.println("I'm done!!");
                            }
                        });
                        
                        timerThread.start();
                        first = false;
                        second = true;
                    }
                    else if (second && y != null && y.id == Yytoken.MAIN_PROMPT)
                    {
                        writeResponse("V");
                        second = false;
                        third = true;
                    }
                    else if (third && y != null && y.id == Yytoken.MAIN_PROMPT)
                    {
                        writeResponse("CTQ");  //TO DO: Watch for tokens if there are any
                        third = false;
                        lex.setMailCommands(true);                        
                    }   
 

                    if (y != null)          
                    {
                        if (y.id == Yytoken.PAUSE)
                        {
                            if (currentScript != null && specialPauses)
                            {
                                writeResponse("\n");
                            }
                        }
						else if (y.event)
						{
	   	                    System.out.println("Event" + y.toString());                        
                            fireTWEvent(y);
						}
                        else
                        {
    	                    System.out.println(y.toString());
                            setCurrentToken(y);
                        }
                    }
                } catch (Exception e) 
                {
                    try
                    {
                        if (theInputStream != null)
                        {
                            theInputStream.close();
                            theInputStream = null;
                        }
                        theOutputStream = null;
                        lex = null;
                    } catch (IOException ex)
                    {
                        ex.printStackTrace();
                    }
                    finally
                    {
                        if (!(e instanceof IOException))
                        {
                            client.showMessageBox("You have encountered the following exception:" +
                                               e.toString() + 
                                               "  Please submit a bug report so we can fix this error.", TWClient.OK);
                            e.printStackTrace();                                           
                        }
                    }
                }
        }
        exited = true;
        System.out.println("Helper Exited");
    }
 
    private synchronized void setCurrentToken(Yytoken t)
    {
        if (currentScript != null)
        {
                tokens.addElement(t);
                //wake up if its sleeping
                notifyAll();
        }
        currentToken = t;   
        hasWritten = false;         
        readState = 1;
    }
    
    public synchronized Yytoken getCurrentToken()
    {
        return currentToken;
    }
 
    public synchronized Yytoken getNextToken()
    {
        Yytoken result = null;
 
        if (currentScript == null) return null;        

        if (scriptDead) return new Yytoken(Yytoken.DEADTOKEN, null, "", false);
         
        if (tokens.isEmpty())
        {
                try {
                  wait();  //wait to be woken up by the reading thread
                  if (scriptDead) return new Yytoken(Yytoken.DEADTOKEN, null, "",false);                                                          
                } catch (InterruptedException e)
                {
                    return new Yytoken(Yytoken.DEADTOKEN, null, "", false);                
                }
        }
                 
 
        result = (Yytoken) tokens.elementAt(0);
        tokens.removeElementAt(0);
 
        return result;
    }   

    public synchronized boolean getNextToken(int tokenID)
    {      
        if (sendCache.length() > 0)
        {
            writeResponse(sendCache.toString());            
        }

        boolean result = getNextToken(tokenID, skipToken);
        
        sendCache = new StringBuffer("");
        skipToken = -1;
        
        return result;
    }
    
    //OLD--SHOULD NOT BE CALLED
    public synchronized boolean getNextToken(int tokenID, int skipcount)
    {
        int counter = -1;
        
        Yytoken t= new Yytoken(Yytoken.DEADTOKEN, null, "", false);
        while (counter < skipcount && !checkStopped() && t.id != tokenID)
        {
            t = getNextToken();
            counter++;
        }
        
        if (t.id == tokenID && !checkStopped())
            return true;
        else
            return false;            
    }
    
    public synchronized void writeResponse(String w)
    {
        if (w != null && !scriptDead)
        {
                try {
                    client.write(w.getBytes());
                    lex.setWhiteSpaceMask(w);
                } catch (IOException e) {}
        } 
        hasWritten = true;
    }                           
    
    public synchronized void writeResponseWait(String w)
    {
        writeResponseWait(w, 1);
    }
    
    public synchronized void writeResponseWait(String w, int numTokensGenerated)
    {
        sendCache.append(w);
        skipToken += numTokensGenerated;
    }
 
    
 
   public void doUpdate()
   {
      doUpdate(false);
   }
   
    public void doUpdate(boolean t)
    {
        if (t)
        {
            lex.setStatusToken(true);
        }
        
        try {
       //     if (!lex.junkChars)
         //   {
                 client.write("/#");
           // }
//   else
//System.out.println("THERE WAS JUNK");
        } catch (IOException e) {}

    }
 
///////////////////////////////////////////////////////////////////////////////////////////////
//EVENT SECTION
//////////////////////////////////////////////////////////////////////////////////////////////
    Vector eventListeners = new Vector();
    Vector eventQueue = new Vector();
    Object eventSynch = new Object();
    volatile boolean stopEventLoop = false;
    Thread eventLauncher;

    public synchronized void addTWEventListener(TWEventListener l)
    {
        eventListeners.addElement(l);
    }
    
    public synchronized void removeTWEventListener(TWEventListener l)
    {
        eventListeners.removeElement(l);
    }


    public void initEventLauncher()
    {
        eventLauncher  = new Thread(new Runnable() {
            public void run() 
            {
                while (!stopEventLoop)
                {
                    try
                    {
                        synchronized (eventSynch)
                        {
                            eventSynch.wait();                        
                            while (eventQueue.size() > 0)
                            {

                                Yytoken t = (Yytoken) eventQueue.elementAt(0);
System.out.println("EVENT HANDLING " + t);
                                for (int counter = 0; counter < eventListeners.size(); counter++)
                                {
                                    ((TWEventListener) eventListeners.elementAt(counter)).handleTWEvent(t);            
                                }                            
                                eventQueue.removeElementAt(0);
                            }
                        }
                    } catch (InterruptedException e)
                    {
                        System.out.println("EVENT QUEUE WAS INTERUPTED!!!\n" + e);
                    }                
                }
            }                            
        }
        );    
        
        eventLauncher.start(); 
    }   
    
    public void fireTWEvent(Yytoken t)
    {
        synchronized (eventSynch)
        {
            eventQueue.addElement(t);
            eventSynch.notifyAll();
        }
    }
    
////////////////////////////////////////////////////////////////////////////////
//END EVENT SECTION
//////////////////////////////////////////////////////////////////////////////// 

 
    //Note:  Further input to the stream must be blocked until this returns!!!
    public boolean runScript(TWScript s)
    {

//DO SOMETHING IN CASE ITS STILL READING STUFF!!!!!!

        try {
            Thread.currentThread().sleep(100);
        } catch (InterruptedException e) {}


        synchronized (this) {
                if (currentScript != null)
                {
                        return false;
                }

                
                s.setExitStatus(TWScript.SUCCESS);
                currentScript = s;
                tokens.removeAllElements();
                internalToken = null;
                client.scriptStarted();
                currentScriptThread = new Thread(currentScript);
                currentScriptThread.start();

                Thread waiter = new Thread( new Runnable() {
                    public void run()
                    {
                        try 
                        {
                            //this thread waits for the other one to die and then clears the script
                            //this is so you don't have to do anything special in the script code itself
                            currentScriptThread.join();
                            currentScript = null;
                            currentScriptThread = null;
                            stopped = false;
                            turnStopMessageShown = false;
                            client.scriptStopped();
                            synchronized (deadScriptLock)
                            {
                                deadScriptLock.notifyAll();
                            }
                            System.out.println("EXIT");
                        }
                        catch (InterruptedException e)
                        {
                            System.err.println(e);
                        }
                    }
                 });
                 waiter.start();                            
                            
               return true;
        }       
    }
 
    public synchronized void prepareScript(TWScript s)
    {
        if (currentScript == null)
        {
            Component c;
            if ((c = s.getDialog()) != null)
            {
                doUpdate();
//		getNextToken();
//		getNextToken();
            }
            
            if (c == null || (client.prepareScript(c, s.getHelpString()) && s.evaluateDialog()))
            {
                runScript(s);
            }

        }
    }
    
	
    public synchronized void stopScript()
    {
        if (currentScript != null)
        {
            stopped = true;
        }
    }
 
    boolean turnStopMessageShown = false;
    public synchronized boolean checkStopped()
    {
        boolean result = false;
        if (stopped) 
        {
            result =  true;
        }
        else if (TWSession.getCurrentSession().getInfo().ti.getTurns() < TWSession.getCurrentSession().getInfo().getTurnLimit() && TWSession.getCurrentSession().getInfo().ti.getTurns() > 0 )
        {
            if (!turnStopMessageShown) //we only want to show it once per script
            {
                client.showMessageBox("You have gone below " + TWSession.getCurrentSession().getInfo().getTurnLimit() + " turns.", TWClient.OK);
                turnStopMessageShown = true;
            }
            result = true;
        }
        
        return result;
    }
 
    
 
    public Yytoken callScript(TWScript s)
    {
        if (currentScript != null)
        {
                s.setExitStatus(TWScript.SUCCESS);
                s.executeScript(getCurrentToken());
                return getCurrentToken();
        }       
        return null;
    }
    
//    public boolean callScript(TWScript s, Yytoken.id
    
    public void writeChat(String s)
    {
        client.writeChat(s);
    }
    
    public void updateStatus()
    {
        client.updateStatus();
    }
    
    public void updatePlayerList(Vector l)
    {
        client.updatePlayerList(l);
    }
    
   
    static public int CIMMODE_NORM =  0;
    static public int CIMMODE_SECTOR = 1;
    static public int CIMMODE_PORT = 2;
    static public int CIMMODE_END = 5;
  
  public void setShipExamine(int m)
  {
  		lex.setShipExamine(m);
  }
  
    public void setCIMMode(int m)
    {
        lex.setCIMMode(m);
        switch (m)
        {
            case 0:
                writeResponse("^");
                break;
            case 1:
                writeResponse("I");
                break;
            case 2:   
                writeResponse("R");
                break;
            case 5:
                writeResponse("Q");
                break;
        }
    }
    

    
    public void sendRadioCommand(String command, String data)
    {
        writeResponse("'" + JTWAT_COMMAND + command + " :: " + data + "\n");
    }
    
      
        
    public void handlePauses(boolean s)
    {
        specialPauses = s;
    }
    
    public Frame getFrame()
    {
        return client.getFrame();
    }       
}


