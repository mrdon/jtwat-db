package TWHelp;

import java.util.Vector;
import java.util.Hashtable;
import java.util.Enumeration;



public class BubbleFinder
{

    //pushes a child onto the stack if they aren't already there and aren't part of the parent
    static void pushChildrenTrace(Sector parent, Vector stack, Hashtable checked)
    {
        Vector w = parent.getWarps(false);
        boolean result = true;

        int traceParent = parent.warpTrace;
        checked.put(parent, parent);
        for (int counter = 0; counter < w.size() && result == true; counter++)
        {
            Sector s = (Sector) w.elementAt(counter);
            if (s.number != traceParent && !stack.contains(s) && checked.get(s) == null)
            {
                stack.insertElementAt(s, 0);
            }
        }       
    }


    public static void DoSearch()
    {
        Vector all = new Vector();
        TWInfo info = TWSession.getCurrentSession().getInfo();
        Sector one = info.getSector(1);	

        //if you havn't been to sector 1 yet, you don't need to do this.
        if (one != null)
        {
            //Our first task is to build a tree so that all sectors have a parent heading to warp one
            //To save space we use the Sector objects already in memory
            //Here we clear out the stuff used by the sector objects.
            Enumeration allSects = info.getAllSectors();
            while (allSects.hasMoreElements())
            {
                Sector s = (Sector) allSects.nextElement();
                s.warpTrace = -1;
                s.inBubble = false;
                s.bubbleChecked = false;
            }


            Vector nodeQueue = new Vector();		
            one.warpTrace = 1;
            nodeQueue.addElement(one);		

            //Here we build our tree.  We do a depth first search by using the nodeQueue
            //as a stack.  Each child is assigned the parent sector that it follows to get
            //to sector 1 in a depth first search 
            while (nodeQueue.size() > 0)
            {
                Sector parent = (Sector) nodeQueue.elementAt(0);
                nodeQueue.removeElementAt(0);

                Vector w = parent.getWarps(false);        
                for (int counter = 0; counter < w.size(); counter++)
                {
                    Sector s = (Sector) w.elementAt(counter);
                    if (s.warpTrace == -1)
                    {
                        s.warpTrace = parent.number;
                        nodeQueue.insertElementAt(s, 0);
                    }
                }       
            }
            //nodeQueue is now empty so we don't need to reinitialize
            
            //Prime the search stack by putting in the first level of sectors
            Vector onewarps = one.getWarps(false);
            for (int counter = 0; counter < onewarps.size(); counter++)
            {
                Sector t = (Sector) onewarps.elementAt(counter);
                nodeQueue.addElement(t);						
                t.bubbleChecked = true;
            }

            int theCounter = 1;
            one.bubbleChecked = true;        
            
                
            //now we do a search for a bubble starting at each sector in our tree using a 
            //breadth first search.  If we find a bubble, we don't search underneath that bubble
            //since those sectors belong to a larger one.       
            Hashtable bubblesFound = new Hashtable();                                 
            while (nodeQueue.size() > 0)
            {
                Sector s = (Sector) nodeQueue.elementAt(0);
                nodeQueue.removeElementAt(0);


                Vector result = new Vector();
                Vector sectorStack = new Vector();
                Hashtable beenDone = new Hashtable();

                //start out checking for this bubble by putting the immediate children on the stack to search
                pushChildrenTrace(s, sectorStack, beenDone);

                boolean isBubble = true;	
                int sectorToCheck = s.number;
            
                //check each sector underneath the current candadite doorway, and stop as soon
                //as we find out that its not a bubble
                Vector sectorWarps = s.getWarps(false);
                while (isBubble && sectorStack.size() > 0)
                {
                    Sector t = (Sector) sectorStack.elementAt(0);
                    sectorStack.removeElementAt(0);

                    //This function sees if you HAVE to go through our door to get to sector 1
                    //If you do, fine, add any children to the search stack.  If not, there's another 
                    //way out of this bubble.
                    //TBD: A possible improvement on this would be to allow for multipled doored bubbles
                    //by allowing a certain number of errors before quitting.                      
                    if (t.checkTrace(sectorToCheck))
                    {
                        pushChildrenTrace(t, sectorStack, beenDone);
                        result.addElement(t);
                    }
                    else
                    {
                        if (!sectorWarps.contains(t))
                            isBubble = false;
                    }
                }
                
                //We are a bubble!  Every sector under neath us in the depth tree MUST
                //go through us to get to sector 1!!!!  Now just add this bubble to the rest.
                if (isBubble)
                {
                    info.addBubble(new Bubble(s, result));                    

                    for (int counter = 0; counter < result.size(); counter++)
                    {
                        ((Sector) result.elementAt(counter)).inBubble = true;		
                    }
                }    	  

                //If this sectors neighbors aren't in a bubble, add them to the list
                //off possible doors.
                s.bubbleChecked = true;
                Vector w = s.getWarps(false);
                for (int counter = 0; counter < w.size(); counter++)
                {
                    Sector t = (Sector) w.elementAt(counter);
                    if (!t.inBubble && !t.bubbleChecked)
                    {
                        nodeQueue.addElement(t);						
                        t.bubbleChecked = true;
                    }
                }
                theCounter++;
            }

        }
        else
        {
            System.out.println("No Nodes");
        }
    }
}
