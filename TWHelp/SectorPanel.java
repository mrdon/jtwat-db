package TWHelp;

import java.awt.*;
import javax.swing.*;
import javax.swing.text.*;
import javax.swing.text.html.*;
import java.util.Vector;
import java.io.StringReader;

public class SectorPanel extends JPanel
{


    HTMLDocument doc;
    HTMLEditorKit kit;
    public SectorPanel()
    {
        setLayout(new BorderLayout());
        JTextPane sectorText = new JTextPane();
        kit = new HTMLEditorKit();
        doc = (HTMLDocument) kit.createDefaultDocument();        
        sectorText.setEditorKit(kit);
        sectorText.setStyledDocument(doc);        
        sectorText.setEditable(false);

        JScrollPane sp = new JScrollPane(sectorText);
        sp.setPreferredSize(new Dimension(300, 100));
        add(sp);
    }
       
    public void setSector(int s)
    {
        setSector(TWSession.getCurrentSession().getInfo().getSector(s));
    }   
        
    public void setSector(Sector theSector)
    {
        if (theSector == null) return;
    
        try
        {
            doc.remove(0, doc.getLength());
            
            String resultString = "<BODY TEXT=\"#ffffff\" BGCOLOR=\"#000000\">";
            resultString += "<FONT COLOR=\"Lime\">Sector   </FONT><FONT COLOR=\"Yellow\">: </FONT><FONT COLOR=\"Aqua\">"
                         + theSector.number + " </FONT>";
                        
            
            if (theSector.getVisited())
                resultString += "<FONT COLOR=\"Lime\"> (Explored)</FONT><BR>";
            else
                resultString += "<FONT COLOR=\"Red\"> (Unexplored)</FONT><BR>";    


            if (theSector.getBeacon() != null && theSector.getBeacon().length() > 0)
            {
                resultString += "<FONT COLOR=\"Fuchsia\">Beacon  </FONT><FONT COLOR=\"Yellow\">: </FONT>";
                resultString += "<FONT COLOR=\"Red\">" + theSector.getBeacon() + "</FONT><BR>";                   
            }            

            if (theSector.port != null)
            {
                resultString += "<FONT COLOR=\"Fuchsia\">Port   </FONT><FONT COLOR=\"Yellow\">: </FONT>";
                if (theSector.port.name != null && theSector.port.name.length() > 0)
                    resultString += "<FONT COLOR=\"Aqua\">" + theSector.port.name + " </FONT><FONT COLOR=\"Yellow\">, </FONT>";
                resultString += "<FONT COLOR=\"Fuchsia\">Class </FONT><FONT COLOR=\"Aqua\">" + theSector.port.type + " </FONT>";
                resultString += "<FONT COLOR=\"Fuchsia\">(</FONT><FONT COLOR=\"Lime\">" + theSector.port.getTypeString() + "</FONT><FONT COLOR=\"Fuchsia\">)</FONT><BR>";            
            }
            
            if (theSector.getNumFighters() > 0)
            {
                resultString += "<FONT COLOR=\"Fuchsia\">Fighters </FONT><FONT COLOR=\"Yellow\">: </FONT><FONT COLOR=\"Aqua\">" + theSector.getNumFighters() + "</FONT>";
                
                if (theSector.getFighterFriendly())
                   resultString += "<FONT COLOR=\"Fuchsia\">";
                else
                   resultString += "<FONT COLOR=\"Yellow\">";                       
                resultString += " (" + theSector.getFighterOwner() + ")</FONT> ";
                
                resultString += "<FONT COLOR=\"Yellow\">";
                if (theSector.getFighterType() == Sector.FIG_TYPE_DEFENSE)
                    resultString += "[Defensive]";
                else if (theSector.getFighterType() == Sector.FIG_TYPE_OFFENSE)
                    resultString += "[Offensive]";
                else if (theSector.getFighterType() == Sector.FIG_TYPE_TOLL)
                    resultString += "[Toll]";    
                resultString += "</FONT><BR>";                    
            }            
            
            resultString += "<FONT COLOR=\"Lime\">Warps to Sector(s) </FONT><FONT COLOR=\"Yellow\">: </FONT>";
            
            Vector warps = theSector.getWarps();
            
            for (int counter = 0; counter < warps.size(); counter++)
            {
                Sector sec = (Sector) warps.elementAt(counter);
                
                if (sec.getVisited())
                {
                    resultString +=  "<FONT COLOR=\"Aqua\">" + Integer.toString(sec.number) + "</FONT>";
                }
                else
                {
                    resultString += "<FONT COLOR=\"Fuchsia\">(</FONT>" + "<FONT COLOR=\"Red\">" + Integer.toString(sec.number) + "</FONT><FONT COLOR=\"Fuchsia\">)</FONT>";
                }
    
                if (counter < warps.size() - 1)
                    resultString += "<FONT COLOR=\"Lime\"> - </FONT>";
            }
            
            resultString += "<BR></BODY>";            
            
    
            kit.read(new StringReader(resultString), doc, 0);
//            doc.insertString(0,resultString, null);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }
    
    String colorText(String text, String color)
    {
        return "<FONT COLOR=\"" + color + "\">" + text + "</FONT>";
    }
    
}