package main.model;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.text.DefaultCaret;

import server.service.Server;

public abstract class BaseConsoleUI extends JFrame {
	private static final long serialVersionUID = 1L;
	private static String windowTitle = "Base console";
	private static String iconPath = "src/main/resources/icon.ico";
	
	protected static final int WIDTH_OFFSET = 5;
	protected static final int TEXTFIELD_OFFSET = 40;
	protected static final int CONSOLE_MAX_LINES = 512;
	
	protected static Dimension screenSize;
	protected static Point initialClick;

	protected static JPanel panel;
	protected static JPanel northPanel;
	protected static JPanel centerPanel;
	protected static JPanel southPanel;
	
	protected static JButton closeButton;
	protected static JTextArea consoleField;
	protected static JTextField textField;
	protected static JScrollPane scrollPane;
	protected static JLabel titleLabel;
	
	public BaseConsoleUI() {
		screenSize = Toolkit.getDefaultToolkit().getScreenSize();

		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			e.printStackTrace();
		}

		panel = new JPanel();
		panel.setLayout(new BorderLayout());
		panel.setBackground(Color.darkGray.brighter());

		consoleField = new JTextArea();
		consoleField.setEditable(false);
		consoleField.setBackground(Color.darkGray.darker());
		consoleField.setForeground(new Color(230, 230, 150));
		consoleField.setFont(new Font("Monospaced", Font.PLAIN, 18));
		consoleField.setLineWrap(true);
		consoleField.setWrapStyleWord(true);
		scrollPane = new JScrollPane(consoleField);
		scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		DefaultCaret caret = (DefaultCaret) consoleField.getCaret();
		caret.setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);
		
		textField = new JTextField();
		textField.setPreferredSize(new Dimension(screenSize.width - WIDTH_OFFSET, TEXTFIELD_OFFSET));
		textField.setBackground(Color.darkGray.darker());
		textField.setForeground(new Color(230, 230, 150));
		textField.setFont(new Font("Monospaced", Font.BOLD, 20));
		textField.setCaretColor(new Color(230, 230, 150));
		textField.setAlignmentY(0.5f);

		titleLabel = new JLabel(windowTitle);
		titleLabel.setFont(new Font("Monospaced", Font.BOLD, 24));
		titleLabel.setForeground(Color.gray.brighter());
		titleLabel.setVerticalAlignment(0);
		titleLabel.setHorizontalAlignment(0);

		closeButton = new JButton("X");
		closeButton.setBackground(Color.darkGray.brighter());
		closeButton.setForeground(new Color(230, 230, 150));
		closeButton.setFont(new Font("Ariel", Font.BOLD, 24));
		closeButton.setFocusPainted(false);
		closeButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
		closeButton.setPreferredSize(new Dimension(40, 30));
		closeButton.setContentAreaFilled(false);
		closeButton.setOpaque(true);
		closeButton.setBorderPainted(false);

		northPanel = new JPanel(new BorderLayout());
		northPanel.setBackground(Color.darkGray.darker());

		JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
		centerWrapper.setOpaque(false);
		centerWrapper.add(titleLabel);

		JPanel rightWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		rightWrapper.setOpaque(false);
		rightWrapper.add(closeButton);
		
		northPanel.add(centerWrapper, BorderLayout.CENTER);
		northPanel.add(rightWrapper, BorderLayout.EAST);

		centerPanel = new JPanel(new BorderLayout());
		centerPanel.setBackground(Color.darkGray.darker());
		centerPanel.add(scrollPane, BorderLayout.CENTER);

		southPanel = new JPanel(new BorderLayout());
		southPanel.setBackground(Color.darkGray.darker());
		southPanel.add(textField, BorderLayout.CENTER);

		panel.add(northPanel, BorderLayout.NORTH);
		panel.add(centerPanel, BorderLayout.CENTER);
		panel.add(southPanel, BorderLayout.SOUTH);

		textField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_ENTER) {
					String textFieldInput = textField.getText();
					
					if (!textFieldInput.trim().isEmpty()) {
						if (textFieldInput.startsWith("/")) {
							processCommands(textFieldInput);
						} else {
							textField.setText("");
						}
					}
				}
			}
		});

		this.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
		closeButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				Server.stop();
				System.exit(0);
			}
		});

		closeButton.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) {
				closeButton.setBackground(Color.gray);
				closeButton.setForeground(new Color(240, 240, 240));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				closeButton.setBackground(Color.darkGray.brighter());
				closeButton.setForeground(new Color(230, 230, 150));
			}
		});

		northPanel.addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e) {
				initialClick = e.getPoint();
			}
		});

		northPanel.addMouseMotionListener(new MouseMotionAdapter() {
			@Override
			public void mouseDragged(MouseEvent e) {
				int x = e.getXOnScreen() - initialClick.x;
				int y = e.getYOnScreen() - initialClick.y;
				setLocation(x, y);
			}
		});

		this.setTitle(windowTitle);
		ImageIcon icon = new ImageIcon(iconPath);
		this.setIconImage(icon.getImage());
		this.setUndecorated(true);
		this.setSize(screenSize.getSize().width - 800, screenSize.getSize().height - 300);
		this.setResizable(true);
		this.setLocationRelativeTo(null);
		this.setLayout(new BorderLayout());
		this.add(panel, BorderLayout.CENTER);
		this.setVisible(true);
		
		this.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				onUpdate();
			}
		});

		printAvailableCommands();
		textField.requestFocusInWindow();
	}
	
	public void onUpdate() {
		updateSize();
	}
	
	public static void printText(String text) {
		SwingUtilities.invokeLater(() -> {
			removeOldLines();
			consoleField.append("{" + consoleField.getLineCount() + "} " + text + "\n");
			consoleField.setCaretPosition(consoleField.getDocument().getLength());
		});
	}
	
	protected static void removeOldLines() {
		if (consoleField.getLineCount() > CONSOLE_MAX_LINES) {
			consoleField.setText("");
		}
	}

	protected void updateSize() {
		int consoleWidth = this.getContentPane().getWidth() - (WIDTH_OFFSET * 2);
		int consoleHeight = this.getContentPane().getHeight() - (WIDTH_OFFSET * 2) - TEXTFIELD_OFFSET;

		consoleWidth = Math.max(consoleWidth, 200);
		consoleHeight = Math.max(consoleHeight, 100);

		centerPanel.setPreferredSize(new Dimension(consoleWidth, consoleHeight));
		panel.setPreferredSize(new Dimension(this.getContentPane().getWidth(), this.getContentPane().getHeight()));
		panel.revalidate();
		panel.repaint();

		this.revalidate();
	}
	
	protected abstract void processCommands(String input);
	protected abstract void printAvailableCommands();
}