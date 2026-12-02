
package TWHelp;

import java.util.*;

public class NearestSectorAnalysis
{
	
	SimpleTree tree;
	Hashtable nodes;
	
	public NearestSectorAnalysis(int r)
	{
		tree = new SimpleTree(r);
		tree.constructTree();
		nodes = (Hashtable) tree.getNodes();
	}

	
	public int getDist(int s)
	{
		Node t = (Node) nodes.get(new Integer(s));
		if (t != null)
			return t.distance;
		else
			return -1;	
	}



	class SimpleTree 
	{
		//Simple Tree is a very basic distance mapper.
		//It contructs a tree downwards from the root.
		//Each sector is added once. 
		//Therefore there is no back tracking off edges.
		
		
		int root;
		Node rNode;
		
		Hashtable nodes;
		
		public SimpleTree (int r)
		{
			nodes = new Hashtable();
			root = r;
			rNode = new Node();
			rNode.number = 1;
			rNode.distance = 0;
			rNode.origin = -1;
			
		}
		
		public Object getNodes()
		{
			return nodes.clone();
		}
		
		public boolean constructTree()
		{
			Vector toCheckSectors = new Vector();
			Hashtable checked = new Hashtable();
			TWInfo info = TWSession.getCurrentSession().getInfo();
			Sector rootSector = info.getSector(root);
			if (rootSector == null)
				return false;
			checked.put(new Integer(rootSector.number), rootSector);
			Vector adjSec = rootSector.getWarps();
			
			if(adjSec != null)
			{
				for (int i = 0; i < adjSec.size(); i++)
				{
					toCheckSectors.add(adjSec.get(i));
					Sector tempSec = ((Sector) adjSec.get(i));
					rNode.outs.add( new Integer(tempSec.number) );
					Node n = new Node();
					n.number = tempSec.number;
					n.origin = rNode.number;
					n.distance = 1;
					nodes.put( new Integer(n.number), n);
					checked.put (new Integer (n.number), n);
				}
			}
			else
				return false;
			nodes.put(new Integer(rNode.number), rNode);
			
			while (toCheckSectors.size() != 0)
			{
				Vector copyTCS = (Vector) toCheckSectors.clone();
				toCheckSectors.clear();
				
				for (int i = 0; i < copyTCS.size(); i++)
				{
					Sector checkSec = (Sector) copyTCS.get(i);
					Node n = (Node) nodes.remove( new Integer(checkSec.number) );
					//checked.put (new Integer (checkSec.number), checkSec);
					
					Vector adjSec2 = checkSec.getWarps(info);
					if (adjSec2 != null)
					{
						for (int y = 0; y < adjSec2.size(); y++)
						{
							Sector innerCheckSec = (Sector) adjSec2.get(y);
							if( innerCheckSec != null && ( checked.get( new Integer (innerCheckSec.number) ) == null ) )
							{
								toCheckSectors.add(innerCheckSec);
								n.outs.add( new Integer(innerCheckSec.number));
								Node n2 = new Node();
								n2.origin = n.number;
								n2.distance = n.distance + 1;
								n2.number = innerCheckSec.number;
								nodes.put( new Integer(n2.number), n2);
								checked.put (new Integer (n2.number), n2);
							}	
						}
					}
					nodes.put( new Integer(n.number), n);
					
				}
			
			}
			return true;
			
		}
	}
	
	class Node
	{
		public int number;
		public int origin;
		public Vector outs;
		public int distance;
		
		public Node()
		{
			outs = new Vector();
		}
	}

}


