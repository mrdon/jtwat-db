package de.mud.jta;

import java.applet.*;

public class TWApplet extends Applet
{
    public void start()
    {
        String args[] = new String[4];
        args[0] = "-config";
        args[1] = getCodeBase() +  getParameter("config");
        args[2] = "-address";
        args[3] = getCodeBase() +  getParameter("address");
        Main.main(args);
    }
}