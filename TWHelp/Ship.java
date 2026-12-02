package TWHelp;

public class Ship
{
    public int number;
    public Sector sector;
    public String name;
    public int fighters;
    public int shields;
    public int hops;
    public boolean corporate;
    public int shiptype;

	
    public String toString()
    {
        return (Integer.toString(number) + " " + Integer.toString(sector.number) + " " + name + " " + corporate + " " + fighters + " " + shields + " " + hops);
    }
}