package lanoxkododev.genome;

import java.util.ArrayList;

public class EncodingSequence {

	private String offsetReading;
	private ArrayList<String> aminoAcids;
	private ArrayList<String> genome;
	private long startPosition;
	private long endPosition;
	
	public EncodingSequence(String offsetReadingIn, ArrayList<String> aminoAcidsIn, ArrayList<String> genomeIn,long startIn, long endIn)
	{
		offsetReading = offsetReadingIn;
		aminoAcids = aminoAcidsIn;
		genome = genomeIn;
		startPosition = startIn;
		endPosition = endIn;
	}
	
	public String getOffset()
	{
		return offsetReading;
	}
	
	public ArrayList<String> getAminoAcidSequence()
	{
		return aminoAcids;
	}
	
	public ArrayList<String> getGenomeSequence()
	{
		return genome;
	}
	
	public String getAminoAcidAsString()
	{
		StringBuilder result = new StringBuilder();
		for (String aminoAcid : aminoAcids)
		{
			result.append(aminoAcid);
		}
		return result.toString();
	}
	
	public String getGenomeAsString()
	{
		StringBuilder result = new StringBuilder();
		for (String codon : genome)
		{
			result.append(codon);
		}
		return result.toString();
	}
	
	public long getStart()
	{
		return startPosition;
	}
	
	public long getEnd()
	{
		return endPosition;
	}
}
