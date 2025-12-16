import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public class swings {
	private JFrame frame;
	private File currentFile;
	private String fileContent;
	private JTextPane resultPane;
    
	private JLabel fileLabel;
	private JLabel occLabel;

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new swings().createAndShowGUI());
	}

	private void createAndShowGUI() {
		frame = new JFrame("Simple Text Searcher");
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.setSize(500, 400);
		((JComponent) frame.getContentPane()).setBorder(new EmptyBorder(8, 8, 8, 8));

		JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton openBtn = new JButton("Open .txt");
		fileLabel = new JLabel("No file");
		JTextField searchField = new JTextField(24);
		JButton searchBtn = new JButton("Search");
		occLabel = new JLabel("Occurrences: 0");
		top.add(openBtn);
		top.add(fileLabel);
		top.add(Box.createHorizontalStrut(12));
		top.add(occLabel);

		resultPane = new JTextPane();
		resultPane.setEditable(false);
		Font labelFont = new Font("SansSerif", Font.PLAIN, 14);
		Font mono = new Font("Monospaced", Font.PLAIN, 13);
		JScrollPane resultScroll = new JScrollPane(resultPane);
		resultScroll.setPreferredSize(new Dimension(780, 480));

		frame.getContentPane().add(top, BorderLayout.NORTH);
		frame.getContentPane().add(resultScroll, BorderLayout.CENTER);

		// bottom panel centered with search field and button
		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
		bottom.setBackground(new Color(248, 248, 248));
		JLabel kwLabel = new JLabel("Keyword:");
		kwLabel.setFont(labelFont);
		searchField.setFont(labelFont);
		searchField.setToolTipText("Type keyword and press Enter or click Search");
		searchBtn.setFont(labelFont);
		bottom.add(kwLabel);
		bottom.add(searchField);
		bottom.add(searchBtn);
		frame.getContentPane().add(bottom, BorderLayout.SOUTH);

		openBtn.addActionListener(this::openFileAction);
		searchBtn.addActionListener(e -> searchAction(searchField.getText()));
		// allow Enter in search field to trigger search
		searchField.addActionListener(e -> searchAction(searchField.getText()));

		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
	}

	private void openFileAction(ActionEvent e) {
		JFileChooser chooser = new JFileChooser();
		chooser.setFileFilter(new FileNameExtensionFilter("Text Files", "txt"));
		int res = chooser.showOpenDialog(frame);
		if (res == JFileChooser.APPROVE_OPTION) {
			File f = chooser.getSelectedFile();
			if (!f.getName().toLowerCase().endsWith(".txt")) {
				JOptionPane.showMessageDialog(frame, "Please select a .txt file only.", "Invalid File", JOptionPane.ERROR_MESSAGE);
				return;
			}
			currentFile = f;
			fileLabel.setText(f.getName());
			try {
				fileContent = new String(Files.readAllBytes(Paths.get(f.getAbsolutePath())));
				resultPane.setText("");
				occLabel.setText("Occurrences: 0");
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(frame, "Error reading file: " + ex.getMessage(), "I/O Error", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void searchAction(String keyword) {
		if (currentFile == null) {
			JOptionPane.showMessageDialog(frame, "Please open a .txt file first.", "No File", JOptionPane.WARNING_MESSAGE);
			return;
		}
		if (keyword == null || keyword.trim().isEmpty()) {
			JOptionPane.showMessageDialog(frame, "Enter a keyword to search.", "Empty Keyword", JOptionPane.WARNING_MESSAGE);
			return;
		}
		String content = fileContent;
		if (content == null) content = "";
		Pattern p = Pattern.compile("\\b\\w+\\b");
		Matcher m = p.matcher(content);
		List<String> words = new ArrayList<>();
		while (m.find()) {
			words.add(m.group());
		}

		StyledDocument doc = resultPane.getStyledDocument();
		resultPane.setText("");
		Style defaultStyle = resultPane.addStyle("default", null);
		Style redStyle = resultPane.addStyle("red", null);
		StyleConstants.setForeground(redStyle, Color.RED);

		int occ = 0;
		for (int i = 0; i < words.size(); i++) {
			if (words.get(i).equalsIgnoreCase(keyword)) {
				occ++;
				String b2 = (i - 2 >= 0) ? words.get(i - 2) : "";
				String b1 = (i - 1 >= 0) ? words.get(i - 1) : "";
				String a1 = (i + 1 < words.size()) ? words.get(i + 1) : "";
				String a2 = (i + 2 < words.size()) ? words.get(i + 2) : "";
				try {
						doc.insertString(doc.getLength(), String.format("Line %d ... ", occ), defaultStyle);
					if (!b2.isEmpty()) doc.insertString(doc.getLength(), b2 + " ", defaultStyle);
					if (!b1.isEmpty()) doc.insertString(doc.getLength(), b1 + " ", defaultStyle);
					doc.insertString(doc.getLength(), words.get(i), redStyle);
					if (!a1.isEmpty()) doc.insertString(doc.getLength(), " " + a1, defaultStyle);
					if (!a2.isEmpty()) doc.insertString(doc.getLength(), " " + a2, defaultStyle);
					doc.insertString(doc.getLength(), " ...\n", defaultStyle);
				} catch (Exception ex) {
					// ignore
				}
			}
		}
		occLabel.setText("Occurrences: " + occ);
		if (occ == 0) JOptionPane.showMessageDialog(frame, "No occurrences found.", "No Matches", JOptionPane.INFORMATION_MESSAGE);
	}

	
}
