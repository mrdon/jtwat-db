package TWHelp;

import java.util.Vector;
import java.awt.*;

public class AutoSSMScript extends TWScript
{

    public static String getName() {return "Auto SSM";}
    static public String getCategory() {return "Evil";}
    
    Vector evilPairs;
    int steal_div;
    int hops;
    boolean refurb;
    int minimumHolds;
    int maxHolds;

        

    public AutoSSMScript(Vector e, int st, int h, boolean rf, int mh)
    {
        evilPairs = e;
        steal_div = st;
        hops = h;
        refurb = rf;
        minimumHolds = mh;
    }

    public AutoSSMScript(Vector e)
    {
        evilPairs = e;    
    }

    public void executeScript(Yytoken initialToken)
    {
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        for (int paircounter = 0; paircounter < evilPairs.size(); paircounter++)
        {            
            Sector sector1 = ((Sector[]) evilPairs.elementAt(paircounter))[0];
            Sector sector2 = ((Sector[]) evilPairs.elementAt(paircounter))[1];            

            if (info.ti.isBusted(sector1) || info.ti.isBusted(sector2))
                continue;

            if (checkStopped()) return;
            callScript(generateRefuelScript(2,false));
            if (checkStopped()) return;            
            callScript(generateMoveScript(sector1.number, MoveScript.HOLO));
            if (checkStopped()) return;            
            callScript(generateLeaveFightersScript(1));
            callScript(generateMoveScript(sector2.number, MoveScript.HOLO));
            if (checkStopped()) return;                        
            callScript(generateLeaveFightersScript(1));            
            if (checkStopped()) return;                        
            callScript(generateMoveScript(sector1.number, MoveScript.HOLO));            
            if (checkStopped()) return;                        
        
            boolean outofsectors = false;            
            while (!outofsectors && !checkStopped() && info.ti.getHolds() >= minimumHolds)
            {
                SSMScript ssm = new SSMScript(sector1.number, sector2.number,steal_div);

                if (callScript(ssm).id != Yytoken.MAIN_PROMPT || ssm.getExitStatus() == FAILURE)
                {
                    setExitStatus(FAILURE);
                    return;
                }               

                if (checkStopped()) return;

                if (info.getCS() == sector1)
                    sector1 = sector2;

                if (info.ti.getHolds() >= minimumHolds)
                {
                    Vector v = info.getNearestPorts(sector1, hops, 2,2,Port.BUY);
                    Sector nextSector = null;
                    int max_size = 0;
                    for (int scounter = 0; scounter < v.size(); scounter++)
                    {
                        Sector tsect = (Sector) ((Object[]) v.elementAt(scounter))[1];                        
                        if (max_size < tsect.port.getProductAmount(2))
                        {
                            Vector v2 = info.getNearestPorts(tsect, hops, 2,2,Port.BUY);
                            //verify its not a oneway port...
                            for (int scounter2 = 0; scounter2 < v2.size(); scounter2++)
                            {                
                                if (((Sector) ((Object[]) v2.elementAt(scounter2))[1]).equals(sector1))
                                {
                                    max_size = tsect.port.getProductAmount(2);
                                        nextSector = tsect;                       
                                    break; //get out of this loop
                                }
                            }
                        }
                    }
    
                    if (nextSector != null)
                    {
                        if (checkStopped()) return;
                        callScript(generateRefuelScript(2,false));                    
                        if (checkStopped()) return;                        
                        sector2 = nextSector;                        
                        callScript(generateMoveScript(sector1.number));
                        if (checkStopped()) return;
                        
                    }
                    else
                    {
                        outofsectors = true;
                    }                                
                }       

                if (checkStopped()) return;    
    
            }                                                            
            
            if (info.ti.getHolds() <= minimumHolds)
            {
                callScript(generateMoveScript(1, MoveScript.HOLO));
                callScript(generatePClassPortScript(maxHolds - info.ti.getHolds(),0,0,false));
                callScript(generateRefuelScript(2,false));                
            }
        }
    }

    TextField s1, p1, s2, p2, ss1, ss2, sttf, hopstf, ts, tp,mhtf,rfsecttf, maxshipholdstf;    
    Checkbox refurbcb;

    public Component getDialog()
    {
        Panel mainp = new Panel(new GridLayout(4,1));

        Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Steal Divide"));
        sttf = new TextField("30", 4);
        p.add(sttf);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Hops: "));
        hopstf = new TextField("7", 4);
        p.add(hopstf);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        refurbcb = new Checkbox("Refub when holds get below ", true);
        p.add(refurbcb);
        mhtf = new TextField("210",3);
        p.add(mhtf);
        mainp.add(p);    

        p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("   Ship's max holds:"));
        maxshipholdstf = new TextField("250", 3);
        p.add(maxshipholdstf);
        mainp.add(p);        

        mainp.setSize(450, 150);

        return mainp;
    }

    public boolean evaluateDialog()
    {


        if (sttf.getText() != null && !sttf.getText().equals(""))
        {
            steal_div = (new Integer(sttf.getText())).intValue();
            if (steal_div <= 0)
                steal_div = 1;
        }
        else
        {
            steal_div = 30;
        }     

        if (hopstf.getText() != null && !hopstf.getText().equals(""))
        {
            hops = (new Integer(hopstf.getText())).intValue();
            if (hops <= 0)
                hops = 1;
        }
        else
        {
            hops = 7;
        }     

        refurb = refurbcb.getState();
        if (refurb)
        {
            minimumHolds = 220;
            if (!mhtf.getText().equals(""))
            {             
                minimumHolds = (new Integer(mhtf.getText())).intValue();
            }        
            
            maxHolds = 250;
            if (!maxshipholdstf.getText().equals(""))
            {             
                maxHolds = (new Integer(mhtf.getText())).intValue();
            }        

                
        }

        return true;                  
    }

}
    

