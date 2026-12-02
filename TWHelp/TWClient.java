package TWHelp;

import java.util.Vector;
import java.awt.Component;
import java.awt.Frame;
import java.io.InputStream;

public interface TWClient extends de.mud.jta.StreamProducer
{
    public static int OK = 1;
    public static int CANCEL = 2;
    public static int YES = 4;
    public static int NO = 8;

    public void write(String s) throws java.io.IOException;
    public void write(byte b[]) throws java.io.IOException;
    public void writeChat(String c);    

    public void updateStatus();
    public void updatePlayerList(Vector list);

    public boolean prepareScript(Component c, String help);
        
    
    public void scriptStarted();    
    public void scriptStopped();
    
    public Frame getFrame();
    
    public boolean isOnline();
    
    public int showMessageBox(String msg, int buttons);
    
}    