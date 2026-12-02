package de.mud.jta;

public interface StreamProducer
{
	public void addStreamListener(StreamListener l, boolean filter);
	public void removeStreamListener(StreamListener l);
}