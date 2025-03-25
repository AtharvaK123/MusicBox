import java.awt.event.*;
import java.awt.*;
import javax.swing.*;
import java.util.*;
import javax.sound.sampled.*;
import java.io.*;
import javax.swing.filechooser.*;


public class MusicBox extends JFrame implements MouseListener,
										ActionListener,AdjustmentListener,Runnable
{
	JToggleButton[][] grid;
	JPanel gridPanel;
	String[] noteNames={"C4","B3","A#3","A3","G#3","G3","F#3","F3","E3","D#3","D3","C#3",
						"C3","B2","A#2","A2","G#2","G2","F#2","F2","E2","D#2","D2","C#2",
						"C2","B1","A#1","A1","G#1","G1","F#1","F1","E1","D#1","D1","C#1",
						"C1"};
	JScrollPane scrollPane;

	Clip[] soundClip=new Clip[37];
	Thread time;
	int col=0;

	JMenuBar menuBar;
	JMenu file;
	JMenuItem save, load;
	JMenu instrumentMenu;
	JMenuItem[] instrumentItems;
	String[] instrumentNames = {"Bell", "Oboe", "Marimba", "Glockenspiel", "Piano"};

	JFileChooser fileChooser;
	String currDir;
	int tempo = 150;
	boolean isPlaying = false;

	JButton playStop, clear, restart;
	JPanel buttonPanel;

	JMenu addRemoveMenu;
	JMenuItem[] instrument;
	JMenuItem addColItem, removeColItem;
	JScrollBar tempoBar;
	JLabel tempoLabel;
	JPanel tempoPanel;

	public MusicBox()
	{
		this.setSize(1200,700);
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		setup();
		loadTones("Bell");

		menuBar = new JMenuBar();

		file = new JMenu("File");
		save = new JMenuItem("Save");
		save.addActionListener(this);
		load = new JMenuItem("Load");
		load.addActionListener(this);
		file.add(save);
		file.add(load);
		menuBar.add(file);
		instrumentMenu = new JMenu("Instrument");
		instrumentItems = new JMenuItem[instrumentNames.length];
		currDir = System.getProperty("user.dir");
		fileChooser =new JFileChooser(currDir);

		buttonPanel = new JPanel();
		playStop = new JButton("Play");
		clear = new JButton("Clear");
		restart = new JButton("Restart");
		playStop.addActionListener(this);
		clear.addActionListener(this);
		restart.addActionListener(this);

		buttonPanel.add(playStop);
		buttonPanel.add(clear);
		buttonPanel.add(restart);
		menuBar.add(buttonPanel);

		tempoBar = new JScrollBar(JScrollBar.HORIZONTAL, 150, 0, 50, 500);
		tempoBar.addAdjustmentListener(this);
		tempo = tempoBar.getValue();
		tempoLabel = new JLabel("Tempo: " + tempo);
		tempoLabel.setPreferredSize(new Dimension(80, 20));
		tempoPanel = new JPanel();
		tempoPanel.setLayout(new BorderLayout());
		tempoPanel.add(tempoLabel, BorderLayout.WEST);
		tempoPanel.add(tempoBar, BorderLayout.CENTER);
		this.add(tempoPanel, BorderLayout.SOUTH);

		for(int x = 0;  x < instrumentNames.length; x ++)
		{
			instrumentItems[x] = new JMenuItem(instrumentNames[x]);
			instrumentItems[x].addActionListener(this);
			instrumentItems[x].putClientProperty("instrument", instrumentNames[x]);
			instrumentMenu.add(instrumentItems[x]);
		}


		menuBar.add(instrumentMenu);

		addRemoveMenu = new JMenu("Add/Remove Column");
		addColItem = new JMenuItem("Add Columns");
		removeColItem = new JMenuItem("Remove Columns");

		addColItem.addActionListener(this);
		removeColItem.addActionListener(this);

		addRemoveMenu.add(addColItem);
		addRemoveMenu.add(removeColItem);

		menuBar.add(addRemoveMenu);

		this.add(menuBar, BorderLayout.NORTH);

		this.setVisible(true);
		time=new Thread(this);
		time.start();
	}
	public void run()
	{
		while(true)
		{
			try
			{
				if(isPlaying){
					for(int r=0;r<grid.length;r++)
					{
						if(col >= 0 && grid[r][col].isSelected())
							soundClip[r].start();
					}
					time.sleep(tempo);
					for(int r=0;r<grid.length;r++)
					{
						soundClip[r].setFramePosition(0);
					}
					col++;
					if(col==grid[0].length)
						col=0;
				}
				else
				{
					time.sleep(0);
				}
			}
			catch(InterruptedException e)
			{
			}

		}
	}
	public void loadTones(String inst)
	{
		try
		{
			for(int x=0;x<soundClip.length;x++)
			{
				String temp=noteNames[x].replaceAll("#","Sharp");
				File file=new File("Music Box Tones/"+inst+"/"+inst+" - "+temp+".wav");
				AudioInputStream audioIn=AudioSystem.getAudioInputStream(file);
				soundClip[x]=AudioSystem.getClip();
				soundClip[x].open(audioIn);
			}
		}
		catch(LineUnavailableException | UnsupportedAudioFileException | IOException e)
		{
		}
	}


	public void setup()
	{
		grid=new JToggleButton[37][50];
		gridPanel=new JPanel();
		gridPanel.setLayout(new GridLayout(grid.length,grid[0].length));

		for(int r=0;r<grid.length;r++)
		{
			for(int c=0;c<grid[0].length;c++)
			{
				grid[r][c]=new JToggleButton(noteNames[r]);
				grid[r][c].setPreferredSize(new Dimension(30,30));
				grid[r][c].setMargin(new Insets(0,0,0,0));

				gridPanel.add(grid[r][c]);
			}
		}
		scrollPane=new JScrollPane(gridPanel,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
										JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		scrollPane.getVerticalScrollBar().setUnitIncrement(30);

		this.add(scrollPane);
	}
	public void actionPerformed(ActionEvent e)
	{
		if(e.getSource() == save)
		{
			saveSong();
		}
		else if(e.getSource() == load)
		{
			loadSong();
		}
		else if(e.getSource() == playStop)
		{
			isPlaying =! isPlaying;
			if(isPlaying)
			{
				playStop.setText("Stop");
			}
			else
				playStop.setText("Play");
		}
		else if(e.getSource() == clear)
		{
			isPlaying = false;
			for(int r = 0; r < grid.length; r++)
			{
				for(int c = 0; c < grid[0].length; c++)
				{
					grid[r][c].setSelected(false);
				}
			}
		}
		else if(e.getSource() == restart)
		{
			col = -1;
		}
		else if(e.getSource() == addColItem)
		{
			col = -1;
			isPlaying = false;
			playStop.setText("Play");

			String numSt = JOptionPane.showInputDialog("Enter number of columns to add: ");
			int num = Integer.parseInt(numSt);
			addColumns(num);
		}
		else if(e.getSource() == removeColItem)
		{
			col = -1;
			isPlaying = false;
			playStop.setText("Play");

			String numSt = JOptionPane.showInputDialog("Enter number of columns to remove: ");
			int num = Integer.parseInt(numSt);
			removeColumns(num);
		}
		else
		{
			String inst = "" + ((JMenuItem) e.getSource()).getClientProperty("instrument");
			loadTones(inst);
		}

	}

	public void addColumns(int num)
	{
		this.remove(scrollPane);
		JToggleButton[][] tempGrid=new JToggleButton[37][grid[0].length+num];
		gridPanel=new JPanel();
		gridPanel.setLayout(new GridLayout(tempGrid.length,tempGrid[0].length));

		for(int r=0;r<tempGrid.length;r++)
		{
			for(int c=0;c<tempGrid[0].length;c++)
			{
				tempGrid[r][c]=new JToggleButton(noteNames[r]);

				if(c < grid[0].length && grid[r][c].isSelected())
					tempGrid[r][c].setSelected(true);

				tempGrid[r][c].setPreferredSize(new Dimension(30,30));
				tempGrid[r][c].setMargin(new Insets(0,0,0,0));

				gridPanel.add(tempGrid[r][c]);
			}
		}
		grid = tempGrid;
		scrollPane=new JScrollPane(gridPanel,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
										JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		scrollPane.getVerticalScrollBar().setUnitIncrement(30);

		this.add(scrollPane);
		this.revalidate();
	}

	public void removeColumns(int num)
	{
		this.remove(scrollPane);
		JToggleButton[][] tempGrid=new JToggleButton[37][grid[0].length-num];
		gridPanel=new JPanel();
		gridPanel.setLayout(new GridLayout(tempGrid.length,tempGrid[0].length));

		for(int r=0;r<tempGrid.length;r++)
		{
			for(int c=0;c<tempGrid[0].length;c++)
			{
				tempGrid[r][c]=new JToggleButton(noteNames[r]);

				if(c < grid[0].length && grid[r][c].isSelected())
					tempGrid[r][c].setSelected(true);

				tempGrid[r][c].setPreferredSize(new Dimension(30,30));
				tempGrid[r][c].setMargin(new Insets(0,0,0,0));

				gridPanel.add(tempGrid[r][c]);
			}
		}
		grid = tempGrid;
		scrollPane=new JScrollPane(gridPanel,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
										JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		scrollPane.getVerticalScrollBar().setUnitIncrement(30);

		this.add(scrollPane);
		this.revalidate();
	}

	public void saveSong()
	{
		FileNameExtensionFilter filter = new FileNameExtensionFilter("*.txt", ".txt");
		fileChooser.setFileFilter(filter);
		if(fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION)
		{
			File file = fileChooser.getSelectedFile();
			try
			{
				String st = file.getAbsolutePath();
				if(st.indexOf(".txt") >= 0)
				{
					st = st.substring(0, st.length()-4);
				}
				String output = "";
				output += tempo;

				for(int r = 0; r < grid.length; r++)
				{
					output += "\n" + noteNames[r].substring(0, 2);
					for(int c = 0; c < grid[0].length; c++)
					{
						if(grid[r][c].isSelected())
							output+="X";
						else
							output+=".";
					}
				}

				BufferedWriter writer = new BufferedWriter(new FileWriter(st + ".txt"));
				writer.write(output.substring(0, output.length()-1));
				writer.close();
			}
			catch(IOException e)
			{

			}
		}
	}

	public void loadSong()
	{
		if(fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
		{
			try
			{
				File loadFile = fileChooser.getSelectedFile();
				BufferedReader input  = new BufferedReader(new FileReader(loadFile));
				String temp = input.readLine();
				tempo = Integer.parseInt(temp);
				int r = 0;
				char[][] song = null;

				while((temp =input.readLine()) != null)
				{
					if(r == 0)
					{
						song = new char[37][temp.length()-2];
					}
					for(int c = 2; c < song[0].length; c++)
					{
						song[r][c-2] = temp.charAt(c);
					}
					r++;
				}
				rebuildGrid(song);
			}
			catch(IOException e)
			{

			}
		}
	}

	public void rebuildGrid(char[][] song)
	{
		grid=new JToggleButton[37][song[0].length];
		gridPanel=new JPanel();
		gridPanel.setLayout(new GridLayout(grid.length,grid[0].length));

		for(int r=0;r<grid.length;r++)
		{
			for(int c=0;c<grid[0].length;c++)
			{
				grid[r][c]=new JToggleButton(noteNames[r]);
				if(song[r][c] == 'X')
					grid[r][c].setSelected(true);
				grid[r][c].setPreferredSize(new Dimension(30,30));
				grid[r][c].setMargin(new Insets(0,0,0,0));

				gridPanel.add(grid[r][c]);
			}
		}
		this.remove(scrollPane);

		scrollPane=new JScrollPane(gridPanel,JScrollPane.VERTICAL_SCROLLBAR_ALWAYS,
										JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
		scrollPane.getVerticalScrollBar().setUnitIncrement(30);

		this.add(scrollPane);
		this.revalidate();
	}

	public void adjustmentValueChanged(AdjustmentEvent e)
	{
		tempo = tempoBar.getValue();
		tempoLabel.setText("Tempo: " + tempo);
	}
	public void mouseEntered(MouseEvent e){}
	public void mouseExited(MouseEvent e){}
	public void mousePressed(MouseEvent e){}
	public void mouseReleased(MouseEvent e){}
	public void mouseClicked(MouseEvent e){}


	public static void main(String[] args)
	{
		MusicBox app=new MusicBox();
	}
}