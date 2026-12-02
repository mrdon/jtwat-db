package TWHelp;

import java.util.Vector;
import java.awt.*;

public class SSMScript extends TWScript
{
    public static String getName() {return "SSM";}
    static public String getCategory() {return "Evil";}
    

	public String getHelpString()
    {
        return "Goes to a sector, sells a product you have in holds, steals it back, then goes to another sector and does the same thing ";
    }
    int stealDiv;
    int sector1, sector2;

    public SSMScript(int s1, int s2, int st)
    {
        sector1 = s1;
        sector2 = s2;
        stealDiv = st;
    }

    public SSMScript()
    {
        stealDiv = 30;
    }

    public void executeScript(Yytoken initialToken)
    {
        if (initialToken.id != Yytoken.MAIN_PROMPT)
        {
            setExitStatus(FAILURE);
            return;
        }

        int a[] = {0, 0, -1};
        TWScript tradeScript = generateTradeScript(a, false);
        TWScript stealScript = generateStealScript(2, info.ti.getExperience() / stealDiv);
        TWScript m1, m2;

        m1 = generateMoveScript(sector1);                    
        m2 = generateMoveScript(sector2);

            boolean success = true;
        while (!checkStopped() && success)
        {
            if (callScript(m1).id != Yytoken.MAIN_PROMPT && m1.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }


            if (info.getCS().port != null)
            {
                if (callScript(tradeScript).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }

                if (checkStopped()) return;

                if (tradeScript.getExitStatus() == SUCCESS)
                {
                    if (callScript(stealScript).id != Yytoken.MAIN_PROMPT)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }

                    if (stealScript.getExitStatus() == StealScript.CAUGHT)
                    { 
                        success = false;
                        return;
                    }
                }                        
            }

            stealScript = generateStealScript(2, info.ti.getExperience() / stealDiv);               

            if (callScript(m2).id != Yytoken.MAIN_PROMPT && m2.getExitStatus() != SUCCESS)
            {
                setExitStatus(FAILURE);
                return;
            }

            if (info.getCS().port != null)
            {
                if (callScript(tradeScript).id != Yytoken.MAIN_PROMPT)
                {
                    setExitStatus(FAILURE);
                    return;
                }

                if (checkStopped()) return;

                if (tradeScript.getExitStatus() == SUCCESS)
                {
                    if (callScript(stealScript).id != Yytoken.MAIN_PROMPT)
                    {
                        setExitStatus(FAILURE);
                        return;
                    }

                    if (stealScript.getExitStatus() == StealScript.CAUGHT)
                    { 
                        success = false;
                        return;
                    }
                }                        
            }
            else
            {
                setExitStatus(FAILURE);
                return;
            }


            stealScript = generateStealScript(2, info.ti.getExperience() / stealDiv);                                               
        }
    }

    TextField s1, s2;    

    public Component getDialog()
    {
        Panel mainp = new Panel(new GridLayout(2,1));

            Panel p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector #1: "));
        s1 = new TextField("", 4);
        p.add(s1);
        mainp.add(p);    

            p = new Panel(new FlowLayout(FlowLayout.LEFT));
        p.add(new Label("Sector #2: "));
        s2 = new TextField("", 4);
        p.add(s2);
        mainp.add(p);    

        mainp.setSize(300, 200);

        return mainp;
    }

    public boolean evaluateDialog()
    {
        if (( sector1 = processInteger(s1.getText(),"sector 1")) == -1)
        	return false;

        if (( sector2 = processInteger(s2.getText(),"sector 2")) == -1)
        	return false;
       
        return true;                  
    }

}
    
