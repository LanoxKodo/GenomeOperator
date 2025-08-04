package lanoxkododev.genome;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.event.HyperlinkEvent;
import javax.swing.event.HyperlinkListener;

import lanoxkododev.uioverrides.ProgressBarOverride;
import lanoxkododev.uioverrides.ScrollBarUiOverride;
import lanoxkododev.uioverrides.ScrollPaneUiOverride;

/**
 * @author Lanox Kodo (https://github.com/LanoxKodo/GenomeOperator)
 * 
 * Work In Progress program - not meant for any serious work currently, see the following banter.
 * 
 * GenomeOperator is an application for translating genetic code into a (future) variety of data and associations.
 * This app might not have a practical use in the genetic-related fields for the time being, however it is useful to me as I continue
 * self-teaching myself all things pertaining to genetic topics at a deeper level beyond "DNA is double helixed, it stores genes"
 * 
 * Currently, this app works by reading genetic files (tested with FASTA files only at the moment), and converting the data into the resultant amino acids,
 * there are no real checks for whether things are encoding or not, that is planned when I delve further.
 *  
 * The application has a bias for assuming all express-able segments to start with Met/M, I am aware that Leu/L (via TTG/UUG) and Valv/V (via GTG/GUG) 
 * also can be possible starting sections. I am further aware that there may be shorter and/or longer segments that pertain to different processes of 
 * genetic code that might produce something useful, such as short peptides and the such; thus this really is aimed directly at alleged expressible 
 * segments in genetic data. Again, this is designed to match my current focus of learning all things genetic-based, as such the program may expand as 
 * I find other angles to add onto the existing framework here.
 */
public class GenomeOperator extends JPanel implements ActionListener {
	
	private static final long serialVersionUID = 1L;
	private final String appName = "Genome Operator";
	private boolean uncertaintiesDetected = false;
	private long startTime;
	
	private JButton infoButton, inputFileButton, outputFilePathButton, startButton, cancelButton;
	private JDialog infoWindow = null;
	private JFrame frame;
	private JLabel inputFileLabel, outputFolderLabel;
	private JPanel headerPanel, uiPanel, headerInputLocationPanel, headerOutputLocationPanel;
	private JProgressBar progressBar;
	private JScrollPane scrollPane;
	private JTextArea textArea;
	private String fileName;
	private String specifiedInputFilePath = "";
	private String specifiedOutputFilePath = "";
	private String baseOutputPath = "";
	private String workingPath = "";
	private char systemFolderSymbol = 0;
	private SwingWorker<Void, String> worker;
	private UpdateListener listener;
	private String fontName;

	public static void main(String[] args)
	{
		SwingUtilities.invokeLater(GenomeOperator::new);
	}
	
	public GenomeOperator()
	{
		fontName = "Linux Libertine G";
		initUI();
	}
	
	private void processFastaFile(String filePath)
	{
		listener = message -> SwingUtilities.invokeLater(() -> textArea.append(message + "\n"));
		worker = new SwingWorker<>()
		{
			@Override
			protected Void doInBackground() throws Exception
			{
				startTime = System.nanoTime();
				
				try (BufferedReader reader = new BufferedReader(new FileReader(filePath)))
				{
					String line;
					int totalLines = countLines(filePath);
					int currentLine = 0;
					
					String startingText = "⯈Beginning creation of temporary files";
					listener.update(startingText);
					
					String currentScaffold = "";
					ArrayList<String> basePairs = new ArrayList<>();
					while ((line = reader.readLine()) != null)
					{
						if (isCancelled())
						{
							listener.update("Processing has been cancelled.");
							break;
						}
						
						if (line.startsWith(">"))
						{
							listener.update("Now processeing: " + line.substring(1));
							currentScaffold = line;
							
							if (!currentScaffold.isEmpty()) writeData(workingPath, currentScaffold.substring(1), basePairs); //createTempFile
							basePairs.clear();
						}
						else basePairs.add(line);
						
						setProgress((int) ((++currentLine / (double) totalLines) * 100));
					}

					if (basePairs.size() > 0)
					{
						writeData(workingPath, currentScaffold.substring(1), basePairs); //createTempFile
						basePairs.clear();
					}
				}
				catch (IOException e)
				{
					listener.update("Error trying to read file: " + e.getMessage());
					return null;
				}
				
				try
				{
					System.out.println(workingPath);
					SortedSet<String> files = Stream.of(new File(workingPath).listFiles())
						.filter(check -> !check.isDirectory())
						.map(File::getName)
						.collect(Collectors.toCollection(TreeSet::new));
					
					int total = files.size();
					int count = 0;
					
					listener.update("\n⯈Beginning Transcription Phase");
					for (String file : files)
					{
						listener.update(String.format("(%s/%s) %s", (count + 1), total, file));
						count++;
						
						try (BufferedReader br = new BufferedReader(new FileReader(workingPath + systemFolderSymbol + file)))
						{
							StringBuilder sb = new StringBuilder();
							String line;
							
							while ((line = br.readLine()) != null) sb.append(line);
							
							transcribe(file.substring(0, file.substring(0).length()-4), sb.toString());
						}
						catch (IOException e) { e.printStackTrace(); }
						
						try
						{
							new File(workingPath + systemFolderSymbol + file).delete();
						}
						catch (Exception e)
						{
							e.printStackTrace();
						}
						
						setProgress((int) ((count / (double) total) * 100));
					}
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
				
				return null;
			}
			
			@Override
			protected void process(java.util.List<String> chunks)
			{
				for (String message : chunks) textArea.append(message + "\n");
			}
			
			@Override
			protected void done()
			{
				progressBar.setValue(100);
				
				long endTime = System.nanoTime();
				long elapsedTimeNano = endTime - startTime;
		        
				long totalSeconds = elapsedTimeNano / 1000000000;
				long totalMillis = elapsedTimeNano / 1000000;
				long hours = totalSeconds / 3600;
				long minutes = (totalSeconds % 3600) / 60;
				long seconds = totalSeconds % 60;
				long milliseconds = totalMillis % 1000;
		        
		        listener.update(String.format("\n⯈Processing complete!\nTotal time spent: %s\n\n", String.format("%02d:%02d:%02d.%03d", hours, minutes, seconds, milliseconds)));
		        
				File workingDir = new File(workingPath);
				if (workingDir.exists()) workingDir.delete();
		        
		        interactableFlip(inputFileButton);
				interactableFlip(outputFilePathButton);
				interactableFlip(startButton);
				interactableFlip(cancelButton);
			}
		};
		
		worker.addPropertyChangeListener(event -> {
			if ("progress".equals(event.getPropertyName())) progressBar.setValue((Integer) event.getNewValue());
		});
		
		worker.execute();
	}
	
	private void cancelProcessing()
	{
		if (worker != null && !worker.isDone())
		{
			worker.cancel(true);
			interactableFlip(startButton);
			interactableFlip(cancelButton);
		}
	}
	
	private int countLines(String filePath) throws IOException
	{
		try (BufferedReader reader = new BufferedReader(new FileReader(filePath)))
		{
			return (int) reader.lines().count();
		}
	}
	
	private void transcribe(String scaffold, String data)
	{
		String reversedData = new StringBuilder(data.toString()).reverse().toString();
		reversedData = reversedData.replace('A', 't').replace('T', 'a').replace('C', 'g').replace('G', 'c').toUpperCase();

		ArrayList<EncodingSequence> sequences = new ArrayList<>();
		
		sequences.addAll(transcribeHelper(scaffold, data, "_ORF+"));
		sequences.addAll(transcribeHelper(scaffold, reversedData, "_ORF-"));
		
		if (uncertaintiesDetected)
		{
			listener.update("      Incomplete data, non-ATGC base pairs, found during transcription.");
			uncertaintiesDetected = false;
		}
		
		ArrayList<ArrayList<EncodingSequence>> massSequences = new ArrayList<>();
		ArrayList<EncodingSequence> scaffold_p1 = new ArrayList<>();
		ArrayList<EncodingSequence> scaffold_p2 = new ArrayList<>();
		ArrayList<EncodingSequence> scaffold_p3 = new ArrayList<>();
		ArrayList<EncodingSequence> scaffold_m1 = new ArrayList<>();
		ArrayList<EncodingSequence> scaffold_m2 = new ArrayList<>();
		ArrayList<EncodingSequence> scaffold_m3 = new ArrayList<>();
		
		for (EncodingSequence sequence : sequences)
		{
			switch (sequence.getOffset())
			{
				case "_ORF+1":
					scaffold_p1.add(sequence);
					break;
				case "_ORF+2":
					scaffold_p2.add(sequence);
					break;
				case "_ORF+3":
					scaffold_p3.add(sequence);
					break;
				case "_ORF-1":
					scaffold_m1.add(sequence);
					break;
				case "_ORF-2":
					scaffold_m2.add(sequence);
					break;
				case "_ORF-3":
					scaffold_m3.add(sequence);
					break;
			}
		}
		
		if (scaffold_p1.size() > 0) massSequences.add(scaffold_p1);
		if (scaffold_p2.size() > 0) massSequences.add(scaffold_p2);
		if (scaffold_p3.size() > 0) massSequences.add(scaffold_p3);
		if (scaffold_m1.size() > 0) massSequences.add(scaffold_m1);
		if (scaffold_m2.size() > 0) massSequences.add(scaffold_m2);
		if (scaffold_m3.size() > 0) massSequences.add(scaffold_m3);

		massSequences.forEach(sequenceArray -> {
			writeAminoAcidFile(baseOutputPath, scaffold, sequenceArray);
		});
	}
	
	private void writeData(String path, String fileName, ArrayList<String> data)
	{
		try
		{
			FileWriter writer = new FileWriter(path + systemFolderSymbol + fileName + ".txt");
			
			for (String segment : data) writer.write(segment + System.lineSeparator());
			
			writer.close();
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
	
	private void writeAminoAcidFile(String path, String fileName, ArrayList<EncodingSequence> data)
	{
		try
		{
			FileWriter writer = new FileWriter(path + systemFolderSymbol + "AminoAcids" + systemFolderSymbol + fileName + ".txt");
			
			for (int a = 0; a < data.size(); a++)
			{
				writer.write(String.format("Location [%s - %s]\n", data.get(a).getStart(), data.get(a).getEnd()));
				writer.write(data.get(a).getAminoAcidSequence().toString());
				
				if (!(a == (data.size() - 1))) writer.write("\n\n");
			}
			
			writer.close();
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
	
	private ArrayList<EncodingSequence> transcribeHelper(String scaffold, String input, String ORF_type)
	{
		ArrayList<EncodingSequence> sequences = new ArrayList<>();
		
		ArrayList<String> openReadingFrame = new ArrayList<>();
		ArrayList<String> genomeParts = new ArrayList<>();
		
		boolean isEncoding = false;
		long startPosition = 0;
		
		for (int offset = 0; offset < 1; offset++)
		{
			for (int i = offset; i < input.length(); i += 3)
			{
				if (i + 3 > input.length()) break;
				
				String codon = input.substring(i, i + 3);
				String aminoAcid = getAminoAcid(codon);
				
				if (aminoAcid.contains("?")) uncertaintiesDetected = true;
				else if (aminoAcid.contains("*"))
				{
					if (isEncoding)
					{
						sequences.add(new EncodingSequence(ORF_type + (offset + 1), new ArrayList<>(openReadingFrame), new ArrayList<>(genomeParts), startPosition, i - 3));
						isEncoding = false;
						openReadingFrame.clear();
						genomeParts.clear();
						startPosition = 0;
					}
				}
				else
				{
					if (aminoAcid.equals("(Met/M)") && isEncoding == false)
					{
						isEncoding = true;
						startPosition = i;
					}
					
					if (isEncoding)
					{
						openReadingFrame.add(aminoAcid);
						genomeParts.add(codon);
					}
				}
			}
			
			if (!openReadingFrame.isEmpty() || !genomeParts.isEmpty())
			{
				openReadingFrame.clear();
				genomeParts.clear();
			}
		}
		
		return sequences;
	}
	
	/**
	 * Interpret the resulting Amino Acid from the base Pairs given. Based on data viewable from:
	 * 
	 * https://en.wikipedia.org/wiki/DNA_and_RNA_codon_tables
	 * https://web.archive.org/web/20201129044637/https://www.yourgenome.org/facts/what-does-dna-do
	 * 
	 * <br><br>Because RNA and DNA differ only with U and T respectively, table includes both since the ending amino acids result in the same designation
	 * 
	 * @param codon - String consisting of 3 characters, ie nucleotides
	 * @return aminoAcid - the resulting aminoAcid from the given inputs. Output will return either successful translations or un-determinable results, 
	 * for which the latter will have the format of (xxx/?) where 'x' are the base pairs given and the '?' being the identifier for the improbable entry.
	 */
	private String getAminoAcid(String codon)
	{
		String aminoAcid = "";
		
		switch (codon)
		{
			case "TTT", "TTC", "UUU", "UUC" -> aminoAcid = "(Phe/F)";
			case "TTA", "TTG", "UUA", "UUG" -> aminoAcid = "(Leu/L)";
			case "TCT", "TCC", "TCA", "TCG", "UCU", "UCC", "UCA", "UCG" -> aminoAcid = "(Ser/S)";
			case "TAT", "TAC", "UAU", "UAC" -> aminoAcid = "(Tyr/Y)";
			case "TAA", "UAA" -> aminoAcid = "(TAA/*)";
			case "TAG", "UAG" -> aminoAcid = "(TAG/*)";
			case "TGT", "TGC", "UGU", "UGC" -> aminoAcid = "(Cys/C)";
			case "TGA", "UGA" -> aminoAcid = "(TGA/*)";
			case "TGG", "UGG" -> aminoAcid = "(Trp/W)";
			case "CTT", "CTC", "CTA", "CTG", "CUU", "CUC", "CUA", "CUG" -> aminoAcid = "(Leu/L)";
			case "CCT", "CCC", "CCA", "CCG", "CCU" -> aminoAcid = "(Pro/P)";
			case "CAT", "CAC", "CAU" -> aminoAcid = "(His/H)";
			case "CAA", "CAG" -> aminoAcid = "(Gln/Q)";
			case "CGT", "CGC", "CGA", "CGG", "CGU" -> aminoAcid = "(Arg/R)";
			case "ATT", "ATC", "ATA", "AUU", "AUC", "AUA" -> aminoAcid = "(Ile/I)";
			case "ATG", "AUG" -> aminoAcid = "(Met/M)";
			case "ACT", "ACC", "ACA", "ACG", "ACU" -> aminoAcid = "(Thr/T)";
			case "AAT", "AAC", "AAU" -> aminoAcid = "(Asn/N)";
			case "AAA", "AAG" -> aminoAcid = "(Lys/K)";
			case "AGT", "AGC", "AGU" -> aminoAcid = "(Ser/S)";
			case "AGA", "AGG" -> aminoAcid = "(Arg/R)";
			case "GTT", "GTC", "GTA", "GTG", "GUU", "GUA" -> aminoAcid = "(Val/V)";
			case "GCT", "GCC", "GCA", "GCG", "GCU" -> aminoAcid = "(Ala/A)";
			case "GAT", "GAC", "GAU" -> aminoAcid = "(Asp/D)";
			case "GAA", "GAG" -> aminoAcid = "(Glu/E)";
			case "GGT", "GGC", "GGA", "GGG", "GGU" -> aminoAcid = "(Gly/G)";
			default -> aminoAcid = "[" + codon + "/?]";
		}
		
		return aminoAcid;
	}
	
	private void initUI()
	{
		try
		{
			UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
		}
		catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e)
		{
			e.printStackTrace();
		}
		
		frame = new JFrame(appName);
		frame.setMinimumSize(new Dimension(650, 250));
		
		//Panels
		headerPanel = new JPanel(new GridLayout(3, 1));
		uiPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		headerInputLocationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		headerOutputLocationPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		
		//Buttons
		infoButton = new JButton("  Info  ");
		inputFileButton = new JButton("  Select File  ");
		outputFilePathButton = new JButton("  Select Output Folder  ");
		startButton = new JButton("  Start Processing  ");
		cancelButton = new JButton("  Cancel Operation  ");
		
		infoButton.setName("inputButton");
		inputFileButton.setName("inputFileButton");
		outputFilePathButton.setName("outputFilePathButton");
		startButton.setName("startButton");
		cancelButton.setName("cancelButton");
		
		//Configure the previous components
		configureComponent(headerPanel, null, null, false, false);
		configureComponent(uiPanel, null, null, false, false);
		configureComponent(headerInputLocationPanel, null, null, false, false);
		configureComponent(headerOutputLocationPanel, null, null, false, false);
		configureComponent(infoButton, "#00B0E2", "#062028", false, true);
		configureComponent(inputFileButton, "#a600ff", "#1e0829", false, true);
		configureComponent(outputFilePathButton, "#a600ff", "#1e0829", false, true);
		configureComponent(startButton, "#15d119", "#0c290d", false, false);
		configureComponent(cancelButton, "#ff0000", "#270808", false, false);
		
		//Labels
		inputFileLabel = new JLabel();
		inputFileLabel.setText("Input File:");
		inputFileLabel.setFont(new Font(fontName, Font.PLAIN, 16));
		inputFileLabel.setForeground(Color.decode("#c2a37f"));
		
		outputFolderLabel = new JLabel();
		outputFolderLabel.setText("Output Folder:");
		outputFolderLabel.setFont(new Font(fontName, Font.PLAIN, 16));
		outputFolderLabel.setForeground(Color.decode("#c2a37f"));
		
		//Other UI Parts
		textArea = new JTextArea(20, 60);
		textArea.setEditable(false);
		textArea.setFont(new Font(fontName, Font.PLAIN, 12));
		textArea.setForeground(Color.WHITE);
		textArea.setBackground(Color.decode("#775f43"));
		
		scrollPane = new JScrollPane(textArea);
		scrollPane.setForeground(Color.WHITE);
		scrollPane.setUI(new ScrollPaneUiOverride());
		scrollPane.getHorizontalScrollBar().setUI(new ScrollBarUiOverride());
		scrollPane.getVerticalScrollBar().setUI(new ScrollBarUiOverride());
		scrollPane.setBorder(null);
		
		progressBar = new JProgressBar();
		progressBar.setBorder(BorderFactory.createLineBorder(Color.BLACK, 0));
		progressBar.setBackground(Color.decode("#524841"));
		progressBar.setUI(new ProgressBarOverride());
		
		//Adding Zone
		uiPanel.add(infoButton);
		uiPanel.add(inputFileButton);
		uiPanel.add(outputFilePathButton);
		uiPanel.add(startButton);
		uiPanel.add(cancelButton);

		headerInputLocationPanel.add(inputFileLabel);
		headerOutputLocationPanel.add(outputFolderLabel);
		
		headerPanel.add(uiPanel);
		headerPanel.add(headerInputLocationPanel);
		headerPanel.add(headerOutputLocationPanel);

		frame.add(headerPanel, BorderLayout.NORTH);
		frame.add(scrollPane, BorderLayout.CENTER);
		frame.add(progressBar, BorderLayout.SOUTH);
		
		//Finishing Calls
		//TODO - update with per-OS font assignment.
		frame.setFont(new Font(fontName, Font.PLAIN, 24));
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.pack();
		frame.setVisible(true);
	}
	
	private void configureComponent(JComponent component, String colorF, String colorB, boolean useBlackBorder, boolean doesStartEnabled)
	{
		component.setFont(new Font(fontName, Font.PLAIN, 16));

		if (component instanceof JPanel) component.setBackground(Color.decode("#2c251d"));
		else
		{
			component.setForeground(Color.decode(colorF));
			component.setBackground(Color.decode(colorB));
			component.setEnabled(doesStartEnabled);

			if (useBlackBorder || !doesStartEnabled) component.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
			else component.setBorder(BorderFactory.createLineBorder(Color.decode(colorF)));

			if (component instanceof JButton) ((JButton) component).addActionListener(this);
			if (component instanceof JCheckBox) ((JCheckBox) component).addActionListener(this);
			if (component instanceof JComboBox) ((JComboBox<?>) component).addActionListener(this);
		}
	}

	@Override
	public void actionPerformed(ActionEvent event)
	{
		if (event.getSource() == startButton)
		{
			interactableFlip(inputFileButton);
			interactableFlip(outputFilePathButton);
			interactableFlip(startButton);
			interactableFlip(cancelButton);
			
			baseOutputPath = "";
			workingPath = "";
			
			if (specifiedInputFilePath.contains("\\") && specifiedInputFilePath.contains("/"))
			{
				listener.update("Unable to determine system filepath folder symbol, defaulting to '/'");
				systemFolderSymbol = '/';
			}
			else if (specifiedInputFilePath.contains("\\")) systemFolderSymbol = '\\';
			else if (specifiedInputFilePath.contains("/")) systemFolderSymbol = '/';
			
			fileName = specifiedInputFilePath.substring(specifiedInputFilePath.lastIndexOf(systemFolderSymbol) + 1, specifiedInputFilePath.lastIndexOf("."));
			baseOutputPath = specifiedOutputFilePath + "/" + fileName;
			
			workingPath = (baseOutputPath.charAt(baseOutputPath.length() - 1) == systemFolderSymbol) ? baseOutputPath + "WorkingDir" : baseOutputPath + systemFolderSymbol + "WorkingDir";
			
			File outputDir = new File(baseOutputPath);
			if (!outputDir.exists()) outputDir.mkdir();

			File workingDir = new File(workingPath);
			if (!workingDir.exists()) workingDir.mkdir();
			
			File aminoAcidsDir = new File(baseOutputPath + systemFolderSymbol + "AminoAcids");
			if (!aminoAcidsDir.exists()) aminoAcidsDir.mkdir();
			
			processFastaFile(specifiedInputFilePath);
		}
		else if (event.getSource() == inputFileButton)
		{
			JFileChooser fc = new JFileChooser();
			fc.setFileSelectionMode(JFileChooser.FILES_ONLY);
			int returnValue = fc.showOpenDialog(null);

			if (returnValue == JFileChooser.APPROVE_OPTION)
			{
				specifiedInputFilePath = fc.getSelectedFile().getAbsolutePath();
				inputFileLabel.setText("Input File: " + specifiedInputFilePath);
				shouldUnlockStartButton();
			}
		}
		else if (event.getSource() == outputFilePathButton)
		{
			JFileChooser fc = new JFileChooser();
			fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
			int returnValue = fc.showOpenDialog(null);
			
			if (returnValue == JFileChooser.APPROVE_OPTION)
			{
				specifiedOutputFilePath = fc.getSelectedFile().getAbsolutePath();
				outputFolderLabel.setText("Output Folder: " + specifiedOutputFilePath);
				shouldUnlockStartButton();
			}
		}
		else if (event.getSource() == cancelButton)
		{
			cancelProcessing();
			interactableFlip(inputFileButton);
			interactableFlip(outputFilePathButton);
			interactableFlip(startButton);
			interactableFlip(cancelButton);
		}
		else if (event.getSource() == infoButton)
		{
			if (infoWindow == null || !infoWindow.isVisible()) showInfoWindow(frame);
		}
	}
	
	public void showInfoWindow(JFrame frame)
	{
		infoWindow = new JDialog(frame, "Info", false);
		infoWindow.setSize(530, 420);
		infoWindow.setResizable(false);
		infoWindow.setLocationRelativeTo(frame);

		infoWindow.getContentPane().setBackground(Color.decode("#2c251d"));

        JLabel infoLabel = new JLabel("<html><h1>Author: Lanox Kodo<br><br>A program for interpreting amino acids<br>from DNA & RNA sequences</h2></html>");
        infoLabel.setForeground(Color.WHITE);
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel imageLabel = new JLabel(new ImageIcon(GenomeOperator.class.getResource("LanoxKodoDevLogoSmall_NoSpace.png")));

        JEditorPane ep = new JEditorPane("text/html", "<html><body style=\"color: #FFFFFF; font-family: " + fontName + "\">Main site: <a href=\"https://lanoxkodo.github.io\">https://lanoxkodo.github.io</a><br>"
        	+ "Repository: <a href=\"https://github.com/LanoxKodo/GenomeOperator\">https://github.com/LanoxKodo/GenomeOperator</a></body></html>");
        ep.setBackground(Color.decode("#2c251d"));
        ep.addHyperlinkListener(new HyperlinkListener()
        {
            @Override
            public void hyperlinkUpdate(HyperlinkEvent e)
            {
                if (e.getEventType().equals(HyperlinkEvent.EventType.ACTIVATED))
				{
                	try
                	{
                		URI uri = e.getURL().toURI();
                		openInBrowser(uri);
                	}
    				catch (Exception e1)
    				{
    					e1.printStackTrace();
    				}
				}
            }
        });
        ep.setEditable(false);
        
        infoWindow.setLayout(new BorderLayout());
        infoWindow.add(ep, BorderLayout.NORTH);
        infoWindow.add(infoLabel, BorderLayout.CENTER);
        infoWindow.add(imageLabel, BorderLayout.SOUTH);

        infoWindow.setVisible(true);
	}
	
	private void openInBrowser(URI uri)
	{
		String os = System.getProperty("os.name").toLowerCase();
		
		try
		{
			if (os.contains("win") || os.contains("mac")) Desktop.getDesktop().browse(uri);
			else if (os.contains("nix") || os.contains("nux") || os.contains("mac"))
			{
				String[] cmd = {"xdg-open", uri.toString()};
				ProcessBuilder pb = new ProcessBuilder(cmd);
				pb.start();
			}
			else System.out.println("Unsupported OS?");
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}
	
	private void shouldUnlockStartButton()
	{
		if (!specifiedInputFilePath.isEmpty() && !specifiedOutputFilePath.isEmpty() && !startButton.isEnabled()) interactableFlip(startButton);
	}
	
	protected void interactableFlip(JComponent component)
	{
		enactStateChange(component);
		
		Color backgroundColor = null;
		Color borderColor = null;
		
		if (component.equals(startButton)) backgroundColor = Color.decode("#0c290d");
		else if (component.equals(cancelButton)) backgroundColor = Color.decode("#270808");
		else if (component.equals(inputFileButton) || component.equals(outputFilePathButton)) backgroundColor = Color.decode("#321d4f");
		else backgroundColor = Color.DARK_GRAY;
		
		if (component.isEnabled())
		{
			if (component.equals(startButton)) borderColor = Color.decode("#15d119");
			else if (component.equals(cancelButton)) borderColor = Color.decode("#ff0000");
			else if (component.equals(inputFileButton)) borderColor = Color.decode("#a600ff");
		}
		else borderColor = Color.BLACK;

		component.setBackground(backgroundColor);
		component.setBorder(BorderFactory.createLineBorder(borderColor, 2));
	}
	
	private void enactStateChange(JComponent component)
	{
		if (component.isEnabled()) component.setEnabled(false);
		else component.setEnabled(true);
	}
}