package de.mud.jta.plugin;

import java.io.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

import TWHelp.TWClient;

import de.mud.jta.*;
import de.mud.jta.plugin.*;

import com.ibm.bsf.*;
import com.ibm.bsf.util.*;
import de.mud.jta.event.OnlineStatusListener;


public class BSFRunner extends Plugin implements FilterPlugin, VisualPlugin, Runnable, ActionListener, StreamListener
{

    static protected String null4Rexx = ".NIL";

    static BSFRunner theBSFRunner = null;


    FilterPlugin source;
    String theScriptFile;
    Thread theScriptThread;
    BSFManager manager;

    InputStream inputStream;
    OutputStream outputStream;

    public BSFRunner(PluginBus bus, final String id)
    {
        super(bus, id); 

        if (theBSFRunner == null)
            theBSFRunner = this;

        manager = new BSFManager ();

        TW.getTW().addStreamListener(this, true);

        bus.registerPluginListener(new OnlineStatusListener()
            {
            public void online()
            {
                (new Thread(BSFRunner.this)).start();
            }

            public void offline()
            {
            }
        });
    }

    public void run()
    {
        byte[] t, b = new byte[256];
        int n = 0;
        while(n >= 0) 
            n = read(b);
    }

    public void setFilterSource(FilterPlugin source)
    {
        this.source = source;
    }


    Object waitForSynch = new Object();
    boolean waitingForLine = false;
    boolean waitingFor = false;
    char watchString[][] = null;  
    int currentIndex[];
    int matchNumber;
    String lastLine;
    StringBuffer prevLine, currentLine = new StringBuffer();  

    int timeOut = 500;
    public void setTimeout(int t) 
    {
        synchronized (waitForSynch)
        {
            timeOut = t;
        }
    }


    public int waitFor(String toWait[])
    {
        int result = -1;
        synchronized(waitForSynch)
        {
            waitingFor = true;
            watchString = new char[toWait.length][];
            currentIndex = new int[toWait.length];            
            matchNumber = 640;
            currentLine = new StringBuffer();
            
            clearResponseState();

            //new char[toWait.length()];
            for (int counter = 0; counter < toWait.length; counter++)
            {
                watchString[counter] = new char[toWait[counter].length()];
                toWait[counter].getChars(0, toWait[counter].length(), watchString[counter], 0);            
                currentIndex[counter] = -1;            
            }	

            handleIncomingData(backBuffer.toString());


            if (waitingFor)
            {        

                clearBackBuffer();                      
                try
                {

                    waitForSynch.wait(timeOut);
                    synchronized (waitForSynch)
                    {       

                        if (matchNumber == 640)
                        {
                          waitingFor = false;
                        }    
                        result = matchNumber;
                     }
                }
                catch (InterruptedException e)
                {                    
                    return 640;
                }
            }
            else
            {
                result = matchNumber;
            }



        }  

        return result;
    }

    public int waitForLine()
    {
        synchronized(waitForSynch)
        {
            waitingForLine = true;
        
            clearResponseState();
            handleIncomingData(backBuffer.toString());

            if (waitingForLine)
            {
            
                clearBackBuffer();            
                try
                {
                    waitForSynch.wait();
                }
                catch (InterruptedException e)
                {
                    e.printStackTrace();
                    return 640;
                }
            }

        }  

        return 0;
    }


    public String getLastLine()
    {
        return lastLine;
    }

    StringBuffer buffer = new StringBuffer();    
    boolean doBuffer;
    int bufferMax;
    public String setBuffer(int size)
    {
       String result;

        synchronized(waitForSynch)
        {        
            result = buffer.toString();
            buffer = new StringBuffer();
            bufferMax = size;
            if (size > 0)
                doBuffer = true;
            else
                doBuffer = false;    
        }

        return result;
    }

    Vector responseKeys = new Vector();
    Vector responses = new Vector();    
    Vector responseIndex = new Vector();
    public void addResponse(String key, String response)
    {
        synchronized(waitForSynch)
        {
            char keyChars[] = new char[key.length()];
            key.getChars(0, key.length(), keyChars, 0);
            responseKeys.addElement(keyChars);
            responses.addElement(response);           
            responseIndex.addElement(new Integer(-1));
        }
    }
    
    public void clearResponseState()
    {
        synchronized(waitForSynch)
        {
            int size = responseIndex.size();
            responseIndex = new Vector();
            for (int counter = 0; counter < size; counter++)
                responseIndex.addElement(new Integer(-1));
        }
    }
    
    public void removeAllResponses()
    {
        synchronized(waitForSynch)
        {
            responseKeys.removeAllElements();
            responseIndex.removeAllElements();
            responses.removeAllElements();
        }
    }
    
    public void removeResponse(String key)
    {
        synchronized(waitForSynch)
        {
            for (int counter = 0; counter < responseKeys.size(); counter++)
            {
                String k = new String((char[]) responseKeys.elementAt(counter));
                if (k.equals(key))
                {

                    responseKeys.removeElementAt(counter);
                    responses.removeElementAt(counter);
                    responseIndex.removeElementAt(counter);
                }
            }
        }
    }  
    

    StringBuffer backBuffer = new StringBuffer();
    public void clearBackBuffer()
    {
        synchronized (backBuffer)
        {
            backBuffer.delete(0, backBuffer.length());
        }

    }     


    public void handleIncomingData(String checkString)
    {
        synchronized(waitForSynch)
        {

        
            synchronized (backBuffer)
            {
                if (!waitingFor && !waitingForLine)
                {
                    backBuffer.append(checkString);

                }
            }

                for (int counter = 0; (waitingFor || waitingForLine) &&  counter < checkString.length(); counter++)
                {
                    char currentChar = checkString.charAt(counter);
                
                    if (doBuffer && buffer.length() < bufferMax)
                        buffer.append(currentChar);
                    
                    if (currentChar != '\n' && currentChar != '\r')
                        currentLine.append(currentChar);                                           
                    else if (currentChar == '\n')
                    {   

                        prevLine = currentLine;      
                        currentLine = new StringBuffer();                        
                        
//                        if (counter < checkString.length() - 1) //make sure we're not at the end
//                        {
//                            int nextNewLine = checkString.indexOf('\n', counter + 1);
//                            if (nextNewLine > -1)
//                            {
//                                currentLine.append(checkString.substring(counter + 1, nextNewLine));
//                            }
//                            else
//                            {
//                                currentLine.append(checkString.substring(counter + 1));
//                            }                            
//                        }

                        

                        if (waitingForLine)
                        {
                            if (prevLine.length() > 0)
                            {
                                waitForSynch.notifyAll();                                
                                waitingForLine = false;
                            }
                        }
                    }

                    for (int wcounter = 0; waitingFor && wcounter < watchString.length; wcounter++)
                    {
                        if (watchString[wcounter][currentIndex[wcounter] + 1] == currentChar)
                        {
                            currentIndex[wcounter]++;
                            if (currentIndex[wcounter] + 1 == watchString[wcounter].length)
                            {                     
                                waitForSynch.notifyAll();
                                waitingFor = false;
                                if (currentChar != '\n')
                                    lastLine = currentLine.toString();
                                else
                                    lastLine = prevLine.toString();    



                                matchNumber = wcounter;
                                handleResponses(currentChar);
                                if (counter < checkString.length() - 1)                            
                                {

                                    clearBackBuffer();
                                    backBuffer.append(checkString.substring(counter + 1));                                
                                }
                            }
                        }
                        else
                        {
                            currentIndex[wcounter] = -1;
                        }
                    }
      
                    if (waitingFor || waitingForLine)
                    {
                        handleResponses(currentChar);
                    }
                }

        }		
    }


    public void handleResponses(char currentChar)
    {
            for (int wcounter = 0; wcounter < responseKeys.size(); wcounter++)
            {
                char keyString[] = (char[]) responseKeys.elementAt(wcounter);
            int cindex = ((Integer) responseIndex.elementAt(wcounter)).intValue();

            if (keyString[cindex + 1] == currentChar)
            {                            
                cindex++;
                if (cindex + 1 == keyString.length)
                {    

                    cindex = -1;
                    write(((String) responses.elementAt(wcounter)).getBytes());
                }
            }
            else
            {
                cindex = -1;
            }
            
            responseIndex.removeElementAt(wcounter);
            responseIndex.insertElementAt(new Integer(cindex), wcounter);                            
        }


    
    }


    public synchronized int read(byte[] b)
    {
        try
        {                      
            int len = getInputStream().read(b);
            if (len > -1 && theScriptThread != null)
                handleIncomingData(new String(b, 0, len));

            return len;
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        return -1;
    }

    public OutputStream getOutputStream()
    { 

        if (outputStream == null)
        {  
            try
            { 
                TWHelp.StreamPipe pipe = new TWHelp.StreamPipe();
                inputStream = pipe.in;
                outputStream = pipe.out;
            } catch (RuntimeException e)
            { 
                e.printStackTrace();
            }
        }

        return outputStream;
    }

    public InputStream getInputStream()
    { 

        if (inputStream == null)
        {  
            try
            { 
                TWHelp.StreamPipe pipe = new TWHelp.StreamPipe();
                inputStream = pipe.in;
                outputStream = pipe.out;
            } catch (RuntimeException e)
            { 
                e.printStackTrace();
            }
        }

        return inputStream;
    }


    public void closeOutputStream()
    {
        try
        { 
            if (outputStream != null)
            {            
                inputStream.close();
                inputStream = null;
                outputStream.close();
                outputStream = null;
            }
        } catch (IOException e)
        { 
            e.printStackTrace();
        }  
    }



    public void write(byte[] b)
    {
        try
        {
            source.write(b);
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    Menu theMenu = null;
    MenuItem startsc, stopsc;
    public Menu getPluginMenu()
    {
        if (theMenu == null)
        {
            theMenu = new Menu("REXX");
            theMenu.add(startsc = new MenuItem("Start Script..."));
            startsc.addActionListener(this);		
            theMenu.add(stopsc = new MenuItem("Stop Script"));
            stopsc.addActionListener(this);
            stopsc.setEnabled(false);
        }

        return theMenu;	
    }

    public Component getPluginVisual()
    {return null;
    }

    public void actionPerformed(ActionEvent evt)
    {
        if (evt.getSource() == startsc)
        {
            FileDialog dlg = new FileDialog(de.mud.jta.Main.frame, "Run a Script", FileDialog.LOAD);
            dlg.setDirectory(TWHelp.AppPaths.dataDir().getPath());
            dlg.show();
            if (dlg.getDirectory() != null && dlg.getFile() != null)
            {
                startsc.setEnabled(false);
                stopsc.setEnabled(true);            
                theScriptFile = dlg.getDirectory() + dlg.getFile();
                theScriptThread = new Thread(new Runnable()
                    {
                    public void run()
                    {
                        try
                        {
                            manager.exec(manager.getLangFromFilename(theScriptFile), theScriptFile, 0, 0, IOUtils.getStringFromReader(new FileReader(theScriptFile)));
                        }catch(Exception e )
                        {
                            e.printStackTrace();
                        }
                        
                        removeAllResponses();
                        startsc.setEnabled(true);
                        stopsc.setEnabled(false);                        
                        theScriptThread = null;
                    }
                });
                theScriptThread.start();

            }				
        }
        else if (evt.getSource() == stopsc)
        {        
            manager.terminate();
        }	
    }


    /*********************BEGIN EXTERNAL API FUNCTIONS*********************/
    static public void printString(String s)
    {
        //TW.getTW().printString("\r\n" + s);
        Terminal.printString(convertString(s) + "\r\n");
    }

    static public String printString(String args[])
    {
        //TW.getTW().printString("\r\n" + s);
        if (args.length > 0)       
            Terminal.printString(convertString(args[0]) + "\r\n");
        else
            Terminal.printString("\r\n");                
        return null4Rexx;
    }

    static public String printStringNoReturn(String args[])
    {
        //TW.getTW().printString("\r\n" + s);
        Terminal.printString(convertString(args[0]));
        return null4Rexx;      
    }



    static public String readString()
    {
        return (new RexxInput("REX Input:","")).getInput();    
    }

    static public String readString(String args[])
    {
        String q, a;
        if (args.length > 0)
            q = args[0];
        else
            q = "REXX Input:";    

        if (args.length > 1)
            a = args[1];    
        else
            a = "";    
        return (new RexxInput(q,a)).getInput();
    }


    static public String convertString(String toConvert)
    {
        StringBuffer result = new StringBuffer("");

        int len = toConvert.length();
        for (int counter = 0; counter < len; counter++)
        {
            char t = toConvert.charAt(counter);
            if (t == '^' && counter + 1 < len && (toConvert.charAt(counter + 1) == 'm' || toConvert.charAt(counter + 1) == 'M'))
            {
                result.append('\n');
                counter++;
            }
            else
            {	
                result.append(t);
            }
        }

        return result.toString();
    }

    static public String sendString(String args[])
    {

//        theBSFRunner.clearBackBuffer();
        theBSFRunner.write(convertString(args[0]).getBytes());
        return null4Rexx;
    }

    static public String waitForString(String args[])
    {
        String realArgs[] = new String[args.length];
        for (int counter = 0; counter < args.length; counter++)
            realArgs[counter] = convertString(args[counter]);
        int m = theBSFRunner.waitFor(realArgs);
        
        return Integer.toString(m);
    }	

    static public String waitForNextLine(String args[])
    {
        theBSFRunner.waitForLine();
        return theBSFRunner.getLastLine();
    }

    static public String lastLine(String args[])
    {

        return theBSFRunner.getLastLine();
    }

    static public String sleep(String args[])
    {
        long sleepFor = 200;

        if (args.length > 0 && args[0].length() > 0)
        {
            try
            {
                sleepFor = (long) (Float.parseFloat(args[0]) * 1000.0);
            } catch (NumberFormatException ex)
            {
                ex.printStackTrace();
            }
        }


        try
        {
            Thread.currentThread().sleep(sleepFor);
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }

        return null4Rexx;    
    }

    static public String getChoiceButton(String args[])
    {
        if (args.length < 2)
            return null4Rexx;
        else
            return (new RexxButtonInput(args)).getInput();
    }

    static public String getChoiceList(String args[])
    {
        if (args.length < 2)
            return null4Rexx;
        else
            return (new RexxListInput(args)).getInput();
    }

    static public String doMsgBox (String args[])
    {
        int mode = 0;
        if (args.length < 1)
            return "##OK##";
        try
        {
            if (args.length > 1)
            {
                mode = Integer.parseInt(args[1]);
            }
        } catch (NumberFormatException ex)
        {
            ex.printStackTrace();
        }

        if (mode == 0 || mode == 1)
        {
            TW.getTW().showMessageBox(args[0], TWClient.OK);
            return "##OK##";
        }
        else
        {
            int result = TW.getTW().showMessageBox(args[0], TWClient.YES + TWClient.NO);
            if (result == TWClient.YES)
                return "##YES##";            
            else
                return "##NO##";    
        }            
    }

    static public String getScreen(String args[])
    {
        String result = "";

        if (args.length == 3)
        {
            try
            {
                int x = Integer.parseInt(args[0]);
                int y = Integer.parseInt(args[1]);
                int l = Integer.parseInt(args[2]);                                
                result = Terminal.getString(x,y,l);
            }
            catch (NumberFormatException e)
            {
                e.printStackTrace();
            }
        }
        return result;
    }

    public static String clearScreen(String args[])
    {
        Terminal.clearScreen();
        return null4Rexx;
    }
    
    public static String getBuffer(String args[])
    {
        String result = "";
        if (args.length > 0)
        {
            try 
            {
                result = theBSFRunner.setBuffer(Integer.parseInt(args[0]));
            } catch (NumberFormatException e)
            {
                e.printStackTrace();
            }
        }    
        return result;
        
    }
    
    public static String waitAndRespond(String args[])
    {
        if (args.length > 0)
        {
            if (args.length > 1)
            {
                theBSFRunner.addResponse(convertString(args[0]), convertString(args[1]));

            }
            else
            {
                theBSFRunner.removeResponse(convertString(args[0]));
            }
        }

        return null4Rexx;
    }
    
    public static String flashMessage (String args[])
    {
        if (args.length > 0)
            (new RexxFlashMessage(args[0])).show();
        return null4Rexx;
    }

    public static String getZocInfo (String args[])
    {
        if (args.length > 0)
        {

                if (args[0].equalsIgnoreCase("CURSOR-X"))
                {

                      Dimension d = Terminal.theTerminal.terminal.getCursorPosition();
                      return Integer.toString((int) d.getWidth());
                }
                else if (args[0].equalsIgnoreCase("CURSOR-Y"))
                {
                      Dimension d = Terminal.theTerminal.terminal.getCursorPosition();
                      return Integer.toString((int) d.getHeight());

                }
        }
        return null4Rexx;
    }

    public static String doLower (String args[])
    {
	String result = null4Rexx;
	if (args.length > 0)
	{
		result = args[0].toLowerCase();
	}

	return result;
    }
    public static String doUpper (String args[])
    {
	String result = null4Rexx;
	if (args.length > 0)
	{
		result = args[0].toUpperCase();
	}

	return result;
    }


    public static String dummyCall (String args[])
    {
        System.out.println("WARNING: REXX Called An UNSUPPORTED ZOC function.");
        return null4Rexx;
    }
    
    public static String setTimeout(String args[])
    {
        System.out.println("ZOC TIME OUT : " + args[0]);
        theBSFRunner.setTimeout(Integer.parseInt(args[0]) * 1000);
        return null4Rexx;
    }
}

class RexxInput extends Dialog implements ActionListener
{
    Button ok;
    Label question;
    TextField tf;

    public RexxInput(String question, String answer)
    {
        super(de.mud.jta.Main.frame, "REXX Input", true);
        setLayout(new BorderLayout());
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label(question));
        p.add(tf = new TextField(answer, 30));
        add(p, BorderLayout.CENTER);
        p = new Panel(new FlowLayout(FlowLayout.CENTER));
        p.add(ok = new Button("Ok"));
        ok.addActionListener(this);
        add(p, BorderLayout.SOUTH);
        centerDlg();
        pack();
    }

    public void centerDlg()
    {
        Rectangle rect = getParent().getBounds();
        setLocation(getParent().getLocation().x + (int) (rect.getWidth() - getBounds().getWidth()) / 2, getParent().getLocation().y + (int) (rect.getHeight() - getBounds().getHeight()) / 2);    
    }           

    public void actionPerformed(ActionEvent e)
    {
        dispose();
    }

    public String getInput()
    {
        show();
        return tf.getText();
    }

}

class RexxButtonInput extends Dialog implements ActionListener
{
    Button buttons[];
    Label question;
    String response;

    public RexxButtonInput(String answers[])
    {
        super(de.mud.jta.Main.frame, "REXX Input", true);
        setLayout(new BorderLayout());
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label(answers[0]));
        add(p, BorderLayout.CENTER);
        p = new Panel(new FlowLayout(FlowLayout.CENTER));
        buttons = new Button[answers.length - 1];
        for (int counter = 1; counter < answers.length; counter++)
        {
            buttons[counter - 1] = new Button(answers[counter]);
            p.add(buttons[counter - 1]);
            buttons[counter - 1].addActionListener(this);
        }

        add(p, BorderLayout.SOUTH);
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
        for (int counter = 0; counter < buttons.length; counter++)
        {
            if (e.getSource() == buttons[counter])
            {
                response = buttons[counter].getLabel();
                break;
            }
        }

        dispose();
    }

    public String getInput()
    {
        show();
        return response;
    }

}


class RexxListInput extends Dialog implements ActionListener
{
    java.awt.List theList;
    Label question;
    int response;
    Button ok, cancel;

    public RexxListInput(String answers[])
    {
        super(de.mud.jta.Main.frame, "REXX Input", true);
        setLayout(new BorderLayout());
        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label(answers[0]));
        add(p, BorderLayout.NORTH);

        theList = new java.awt.List();
        for (int counter = 1; counter < answers.length; counter++)
        {
            theList.addItem(answers[counter]);
        }
        theList.select(0);       
        add(theList, BorderLayout.CENTER);

            p = new Panel(new FlowLayout(FlowLayout.CENTER));
        p.add(ok = new Button("Ok"));
        ok.addActionListener(this);
        p.add(cancel = new Button("Cancel"));
        cancel.addActionListener(this);
        add(p, BorderLayout.SOUTH);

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
            response = theList.getSelectedIndex();
        }
        else
        {
            response = -1;
        }


        dispose();
    }

    public String getInput()
    {
        show();
        return Integer.toString(response);
    }
}

class RexxFlashMessage extends Window implements Runnable
{
    public RexxFlashMessage(String msg)
    {
//        super(de.mud.jta.Main.frame, "REXX Message", false);    
        super ( de.mud.jta.Main.frame);
        
        setLayout(new FlowLayout(FlowLayout.CENTER));
        add(new Label(msg));
        
        
        setBackground(Color.lightGray);
        
        pack();
        centerDlg();
    }

    public void centerDlg()
    {
        Rectangle rect = getParent().getBounds();
        setLocation(getParent().getLocation().x + (int) (rect.getWidth() - getBounds().getWidth()) / 2, getParent().getLocation().y + (int) (rect.getHeight() - getBounds().getHeight()) / 2);    
    }           

    public void show()
    {
        super.show();
        (new Thread(this)).start();
    }

    public void run()
    {
        try 
        {
            Thread.currentThread().sleep(3000);
            dispose();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }
    }

}
