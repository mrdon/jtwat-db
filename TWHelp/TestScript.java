
//instead of VECTOR.SIZE use int's perhaps?
//dunno if java keeps a running total of objects
//of if it counts.. no must keep total

package TWHelp;

import java.util.*;
import java.awt.*;
import java.awt.event.*;

public class TestScript extends TWScript
{       

	SuperMoveScript sms;
    public TestScript()
    {
		sms = new SuperMoveScript();
    }
    public static String getName() {return "testscript";}    
	int size = 20000;
    
    public void executeScript(Yytoken initialToken)
    {
		NearestSectorAnalysis test = new NearestSectorAnalysis(1);
		System.out.println(test.getDist(2));
		System.out.println(test.getDist(12));
		System.out.println(test.getDist(22));
		System.out.println(test.getDist(32));
		System.out.println(test.getDist(42));
		System.out.println(test.getDist(10));
    }
	


	
	
	
	
	
	/*
	Vector toCheck;
	Hashtable checked;
	
	//*** Old path plot
	// Only returns distance and uses twinfo.
	
	public int plotPath(int from, int to, int voidSec)
	{
		Vector copy = new Vector();
		toCheck = new Vector();
		checked = new Hashtable(1000);
		boolean found = false;
		int loopCount = 0;
		
		if (from == to)
		{	//found 0
			return 0;
		}
		Integer iFrom = new Integer(from);
		checked.put(iFrom, iFrom);
		toCheckAdd(from);
		loopCount = 1;
		while (!found)
		{
			
			copy = (Vector)toCheck.clone();
			toCheck.clear();
			if (copy.size() == 0)
			{
				return -1;
			}
			if (loopCount > 50)
			{	//not found in 50 warps!
				return -1;
			}
			for (int i = 0; i < copy.size(); i++)
			{
				Integer tInt = (Integer) copy.elementAt(i);
				checked.put(tInt, tInt);
				if (tInt.intValue() == to)
				{
					found = true;
				}
				else
				{
					if(tInt.intValue() != voidSec)
						toCheckAdd(tInt.intValue());
				}
			}
			loopCount++;
		}
		return loopCount;
	}
	
	public void toCheckAdd(int secNum)
	{
		Sector tempSec = info.getSector(secNum);
		if (tempSec != null)
		{
			Vector v = tempSec.getWarps(info);
			if (v != null)
			{
				for (int i = 0; i < v.size(); i++)
				{
					Sector sec = (Sector) v.elementAt(i);
					Integer tint = new Integer(sec.number);
					if(inChecked(tint) == false)
						toCheck.add(tint);
				}
			}
		}
	}
	
	
	public boolean inChecked(Integer tin)
	{
		Integer temp = (Integer) checked.get(tin);
		if (temp == null)
			return false;
		else 
			return true;	
	}
	*/
	
	/***************************/
	//DEAD END FINDING CODE
	
	Vector deadEnds;
	public void plotBubbleFind()
	{
		deadEnds = (Vector) getDeadEndList();
		boolean chkDE = true;
		
		while(chkDE)
		{
			//try{
			if (deadEnds.size() > 0)
			{
				Integer currde = (Integer) deadEnds.elementAt(0);
				deadEnds.remove(currde);
				System.out.println("there is currently " + deadEnds.size() + " de's left");
				System.out.println("currde " + currde.intValue());
				path currpath = plotPath(1, currde.intValue(),0);
				if (currpath != null)
				{
			
					Vector route = (Vector) currpath.getV();
					boolean go = true;
					int offset = 1;
					int voidSec = ((Integer)route.elementAt(offset)).intValue();
					int dest = ((Integer)route.elementAt(route.size()-1)).intValue();
					int start = 1;
					int result;
					int prev = 0;
					
					boolean blocked = false;
					
					while (go)
					{
						result = plotPathDist(start, dest, voidSec);
						
						
						if(result == -1) 
						{	
							System.out.println("bubble door for " + dest + " is " + voidSec);
							System.out.println("distance is " + plotPathDist(voidSec, dest, 0));
							determineDE(dest, voidSec);
							go = false;
					
						}
						else if (result > 0)
						{
							/*if (blocked)
							{
								
							}
							else
							{
								System.out.println("not a dead end");
								System.out.println("dest = " + dest + " voidSec = " + voidSec);
								go = false;
							}*/
							offset++;
							if (offset == (route.size() - 1))
							{
								System.out.println("Not a dead end?");
								go = false;
							} 
							prev = voidSec;
							voidSec = ((Integer)route.elementAt(offset)).intValue();
				
							
						}
						else 
						{
							System.out.println("result is " + result + " means bubble?"); 
							go = false;
						}
					}
					/*}catch(NullPointerException n)
					{
						System.out.println("bad data");
						System.out.println(n);
					}*/
				}		
				else
				{
					System.out.println("path = null, possiable bad");
				}
			
			}
			else
				return;
		}
		
	}
	
	public Vector getDeadEndList()
	{
		Vector temp = new Vector();
		for (int y = 0; y < size; y++)
		{
			Sector tempSec = info.getSector((y+1));
			if (tempSec != null)
			{
				Vector v = tempSec.getWarps(info);
				if (v != null)
				{
					if (v.size() == 1)
					{
						temp.add(new Integer(tempSec.number));
					}
				}
			}
		}
		return temp;
	}
		
	
	
	Hashtable sectors;
	Hashtable next;
	
	public void determineDE(int deadend, int gate)
	{
		sectors = new Hashtable();
		next = new Hashtable();
		sectors.put(new Integer(gate), new Integer(gate));
		donext(deadend);
		boolean go = true;
		Vector copy;
		
		int count = 1;
		
		while (go)
		{	 
			copy = new Vector();
			Enumeration e = next.elements();
			while (e.hasMoreElements())        
	        {           
	            Integer i = (Integer) e.nextElement();
	            copy.add(i);
	        }
			
			next.clear();
			if (copy.size() == 0)
			{
				System.out.println("# of sectors in dead end = " + count);
				return;
			}
			
			for (int i = 0; i < copy.size(); i++)
			{
				Integer tempInt = (Integer) copy.elementAt(i);
				Integer tempChk = (Integer) sectors.get(tempInt);
				if(tempChk == null)
				{	//Confirm sector. It *might* be a one way
					//out of the bubble and not be part of the bubble
					int res = plotPathDist(1, tempInt.intValue(), gate);
					if (res <= 0)
					{
						sectors.put(tempInt, tempInt);
						donext(tempInt.intValue());
						count++;//WRONG!!or right?
						System.out.println(tempInt.intValue());
					}
				}
			}
			
		}	
	
	}
	
	public void donext(int sec)
	{
		if (allSectors[sec-1] == null)
		{	//doesn't exist
			return;
		}
		for (int i = 0; i < allSectors[sec-1].size; i++)
		{
			Integer tempI = new Integer(allSectors[sec-1].array[i]);
			
			Integer chk = (Integer) sectors.get(tempI);
			
			if (chk == null)
			{
				chk = (Integer) next.get(tempI);
				if (chk == null)
				{	
					next.put(tempI, tempI);
					deadEnds.remove(tempI);
				}
			}		
		}
	}
	

//	DataItem allSectors[];

	Vector toCheckpp;
	boolean checkedpp[];
	
	// simply determines IF u can get from sector from to TO with the avoid.
	// Returns distance if succesful or -1 if not
	public int plotPathDist(int from, int to, int voidSec)
	{
		Vector copy = new Vector();
		toCheckpp = new Vector();
		checkedpp = new boolean[size];
		boolean found = false;
		int loopCount = 0;
		
		if (from == to)
		{	//found 0
			return 0;
		}
		
		if(voidSec !=0)
			checkedpp[voidSec-1] = true;
		checkedpp[from - 1] = true;
		toCheckAddpp(from);
		loopCount = 0;
		while (!found)
		{
			
			copy = (Vector)toCheckpp.clone();
			toCheckpp.clear();
			if (copy.size() == 0)
			{
				return -1;
			}
			if (loopCount > 65)
			{	//not found in 50 warps!
				System.out.println("65 is up");
				return -1;
			}
			for (int i = 0; i < copy.size(); i++)
			{
				Integer tInt = (Integer) copy.elementAt(i);
				int currsec = tInt.intValue();
				checkedpp[currsec - 1] = true;
				if (currsec == to)
				{
					found = true;
				}
				else
				{
					toCheckAddpp(currsec);	
				}
			}
			loopCount++;
		}
		return loopCount;
	}
	
	public void toCheckAddpp(int secNum)
	{
		if (allSectors[secNum-1] == null)
		{	//doesn't exist
			return;
		}
		for (int i = 0; i < allSectors[secNum-1].size; i++)
		{
			if (checkedpp[(allSectors[secNum-1].array[i]) -1] == false)
			{
				toCheckpp.add(new Integer(allSectors[secNum-1].array[i]));
			}		
		}
	}
	
	
	public boolean hasWarp(int sec, int nextDoor)
	{
		boolean found = false;
		Sector tempSec = info.getSector(sec);
		if (tempSec != null)
		{
			Vector v = tempSec.getWarps(info);
			if (v != null)
			{	
				for (int i =0; i < v.size(); i++)
				{	
					Sector temp = (Sector) v.elementAt(i);
					if (temp.number == nextDoor)
					{
						found = true;
					}
				}
			}
		}
		return found;
	}
	
	
	DataItem allSectors[];

	Vector toCheck;
	boolean checked[];
	
	//RETURNS path if successful or NULL if not
	
	public path plotPath(int from, int to, int voidSec)
	{
		Vector copy = new Vector();
		toCheck = new Vector();
		checked = new boolean[size];
		boolean found = false;
		int loopCount = 0;
		
		if (from == to)
		{	//found 0
			return null;
		}
		
		if(voidSec !=0)
			checked[voidSec-1] = true;
		checked[from - 1] = true;
		path pt = new path(null);
		pt.origin = from;
		pt.add(from); 
		
		toCheckAdd(pt);
		loopCount = 1;
		while (!found)
		{
			
			copy = (Vector)toCheck.clone();
			toCheck.clear();
			if (copy.size() == 0)
			{
				System.out.println("copy = 0");
				return null;
			}
			if (loopCount > 50)
			{	//not found in 50 warps!
				System.out.println("50 is up");
				return null;
			}
			for (int i = 0; i < copy.size(); i++)
			{
				path p = (path) copy.elementAt(i);
				
				int currsec = p.getCheck();
				
				checked[currsec - 1] = true;
				if (currsec == to)
				{
					found = true;
					Vector vstuff = (Vector)p.root.clone();
					return p;
				}
				else
				{
					toCheckAdd(p);	
				}
			}
			loopCount++;
		}
		return null;
	}
	
	public void toCheckAdd(path p)
	{
		if (allSectors[p.getCheck()-1] == null)
		{	//doesn't exist
			return;
		}
		for (int i = 0; i < allSectors[p.getCheck()-1].size; i++)
		{
			if (checked[(allSectors[p.getCheck()-1].array[i]) -1] == false)
			{
				path pt = new path(p);
				pt.add(allSectors[p.getCheck()-1].array[i]);
				toCheck.add(pt);
			}		
		}
	}
	
	public void cc()
	{
		writeResponse("^");
		int count = 0;
		for (int y = 0; y < size; y++)
		{
			Sector tempSec = info.getSector((y+1));
			if (tempSec != null)
			{
				Vector v = tempSec.getWarps(info);
				if (v != null)
				{
					for(int i = 0; i < v.size(); i++)
					{
						Sector temp = (Sector) v.elementAt(i);
						if(!hasWarp(temp.number, tempSec.number))
						{
							writeResponse("f" + temp.number + "\n" + tempSec.number + "\n");
							count++;
						}	
					}
				}
			}
			if (count > 25)
			{
				writeResponse("?");
				getNextToken();
				count = 0;
			}
		}
		writeResponse("?");
		getNextToken();
		
	}
		
	
	
	public void loadData()
	{
		allSectors = new DataItem[size];
		for (int y = 0; y < size; y++)
		{
			Sector tempSec = info.getSector((y+1));
			if (tempSec != null)
			{
				Vector v = tempSec.getWarps(info);
				if (v != null)
				{
					DataItem temp = new DataItem((y+1),v.size());
					temp.size = v.size();
					temp.fill(v);
					allSectors[y] = temp;
				}
			}
		}
	}
	
	class path
	{
		public int origin;
		public Vector root; //YES YES I KNOW!! it should be ROUTE :)
		
		public path(path p)
		{
			if (p != null)
			{
				root =(Vector) p.getV();
				Integer i = (Integer)root.elementAt(0);
				origin = i.intValue();
			}
			else
			{
				root = new Vector();
				origin = 0;	
			}
		}	
		
		public int getCheck()
		{
			int s = root.size();
			int ii = 0;
			//try{ 
				Integer i =(Integer) root.elementAt(s-1);
			
				ii = i.intValue();
			//}
			//catch(Exception e)
			//{
				//System.out.println("************************************");
				
			//}
			return ii;		
		}
		
		public void add(int num)
		{
			root.add(new Integer(num));
		}		
		
		public Object getV()
		{
			return root.clone();
		}	
	}
	
	class DataItem
	{                               
		public int iData;               
	   	public int array[];
		public int size;
		
		public DataItem(int num, int size)         
	    { 
			iData = num; 
			if(size != 0)
				array = new int[size];
		}
	   
	   	public void fill(Vector v)
		{
			size = v.size();
			for (int i = 0; i < v.size(); i++)
			{
				Sector temp = (Sector) v.elementAt(i);
				array[i] = temp.number;
				
			}
		}
   	}  
	
}
