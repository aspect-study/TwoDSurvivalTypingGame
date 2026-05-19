package app;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class TypingSurvivalGameV3_Engaging_FireExplode_RapidFiring extends JFrame {

	private static final long serialVersionUID = 2112782442199738951L;
	private ArrayList<Word> words;
	private ArrayList<Projectile> projectiles;
	private ArrayList<Explosion> explosions;
	private Player player;
	private JTextField inputField;
	private int score;
	private boolean isGameRunning;
	private boolean isPaused;
	private Timer gameTimer;
	private Timer spawnTimer;
	private String currentTyping = "";
	private Word currentTarget = null;
	private static final int WORD_VERTICAL_MARGIN = 80; // Increased from 50 to 80

	private JPanel startPanel;
	private JPanel gamePanel;
	private CardLayout cardLayout;
	private static final String START_PANEL = "START";
	private static final String GAME_PANEL = "GAME";

	private int currentLevel = 1;
	private static final int MAX_LEVEL = 5;
	private Timer levelTimer;
	private static final int LEVEL_DURATION = 30000; // 30 seconds per level

	// Add these constants for level-specific settings
	private static final int[] SPAWN_DELAYS = {5000, 4800, 3500, 2200, 1800}; // Spawn delay for each level in milliseconds
	private static final int[] WORD_SPEEDS = {1, 2, 2, 3, 3}; // Word movement speed for each level

	private static List<String> WORD_LIST = new ArrayList<>(Arrays.asList(
			"survive", "fight", "defend", "attack", "dodge",
			"jump", "run", "shield", "power", "health",
			"energy", "boost", "quick", "speed", "move"
			));
	private JMenuBar menuBar;
	private JMenuItem pauseMenuItem;

	public TypingSurvivalGameV3_Engaging_FireExplode_RapidFiring() {
		setupFrame();
		createStartPage();
		initializeGameComponents();
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				cleanup();
			}
		});
	}

	// Add cleanup method to properly handle resources
	private void cleanup() {
		if (gameTimer != null) {
			gameTimer.stop();
			gameTimer = null;
		}
		if (spawnTimer != null) {
			spawnTimer.stop();
			spawnTimer = null;
		}
		words.clear();
		projectiles.clear();
		explosions.clear();
		dispose();
	}

	private void initializeLevelSystem() {
		levelTimer = new Timer(LEVEL_DURATION, e -> {
			if (currentLevel < MAX_LEVEL) {
				currentLevel++;
				updateDifficulty();
				// Show level up message
				showLevelUpMessage();
			}
		});
		levelTimer.setRepeats(true);
	}

	private void showLevelUpMessage() {
		SwingUtilities.invokeLater(() -> {
			String message = String.format("Level %d!\nSpeed: %dx\nSpawn Rate: Faster", 
					currentLevel, 
					WORD_SPEEDS[currentLevel - 1]);
			JOptionPane.showMessageDialog(this,
					message,
					"Level Up!",
					JOptionPane.INFORMATION_MESSAGE);
			inputField.requestFocus();
		});
	}

	private void updateDifficulty() {
		// Update spawn timer delay based on current level
		if (spawnTimer != null) {
			spawnTimer.setDelay(SPAWN_DELAYS[currentLevel - 1]);
		}
	}

	private void initializeGameComponents() {
		words = new ArrayList<>();
		projectiles = new ArrayList<>();
		explosions = new ArrayList<>();
		player = new Player();
		score = 0;
		isGameRunning = true;
		isPaused = false;

		createMenuBar();

		// Create input field with document listener instead of key listener
		inputField = new JTextField();
		inputField.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				if (!isPaused && isGameRunning) {
					handleTyping(inputField.getText());
				}
			}
			public void removeUpdate(DocumentEvent e) {
				if (!isPaused && isGameRunning) {
					handleTyping(inputField.getText());
				}
			}
			public void changedUpdate(DocumentEvent e) {} // Not used for plain text
		});

		// Add action for space key separately
		inputField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_SPACE) {
					e.consume();
					togglePause();
				}
			}
		});
	}

	private void handleTyping(String typed) {
		SwingUtilities.invokeLater(() -> {
			try {
				processTyping(typed);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	private void processTyping(String typed) {
		if (!isGameRunning || isPaused) return;

		if (typed.isEmpty()) {
			currentTarget = null;
			currentTyping = "";
			return;
		}

		typed = typed.toLowerCase().trim();

		// If we don't have a current target, look for a matching word
		if (currentTarget == null) {
			for (Word word : new ArrayList<>(words)) { // Create copy to avoid concurrent modification
				if (word.getText().startsWith(typed)) {
					currentTarget = word;
					currentTyping = typed;
					fireProjectile(currentTarget);
					return;
				}
			}
			// No matching word found
			clearInput();
		} else {
			// Check if the typing still matches the current target
			if (currentTarget.getText().startsWith(typed)) {
				currentTyping = typed;
				fireProjectile(currentTarget);

				// Check if word is completed
				if (currentTarget.getText().equals(typed)) {
					score += 10;
					words.remove(currentTarget);
					currentTarget = null;
					clearInput();
				}
			} else {
				// Typed text no longer matches target
				clearInput();
			}
		}
	}

	private void clearInput() {
		currentTyping = "";
		currentTarget = null;
		SwingUtilities.invokeLater(() -> {
			try {
				if (inputField != null && inputField.getDocument() != null) {
					inputField.getDocument().remove(0, inputField.getDocument().getLength());
				}
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	private void createMenuBar() {
		menuBar = new JMenuBar();

		// File Menu
		JMenu fileMenu = new JMenu("File");
		JMenuItem loadWords = new JMenuItem("Load Custom Words");
		loadWords.addActionListener(e -> loadCustomWords());
		fileMenu.add(loadWords);
		menuBar.add(fileMenu);

		// Game Menu
		JMenu gameMenu = new JMenu("Game");
		pauseMenuItem = new JMenuItem("Pause");
		pauseMenuItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0));
		pauseMenuItem.addActionListener(e -> togglePause());
		gameMenu.add(pauseMenuItem);
		menuBar.add(gameMenu);
	}

	private void togglePause() {
		if (!isGameRunning) return;

		isPaused = !isPaused;
		if (isPaused) {
			gameTimer.stop();
			spawnTimer.stop();
			levelTimer.stop(); // Stop level timer
			pauseMenuItem.setText("Resume");
		} else {
			gameTimer.start();
			spawnTimer.start();
			levelTimer.start(); // Resume level timer
			pauseMenuItem.setText("Pause");
			inputField.requestFocus();
		}
		repaint(); // Refresh to show/hide pause message
	}

	private void loadCustomWords() {
		JFileChooser fileChooser = new JFileChooser();
		fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
			public boolean accept(File f) {
				return f.isDirectory() || f.getName().toLowerCase().endsWith(".txt");
			}
			public String getDescription() {
				return "Text Files (*.txt)";
			}
		});

		int result = fileChooser.showOpenDialog(this);
		if (result == JFileChooser.APPROVE_OPTION) {
			File selectedFile = fileChooser.getSelectedFile();
			try {
				loadWordsFromFile(selectedFile);
				JOptionPane.showMessageDialog(this, 
						"Words loaded successfully!\nTotal words: " + WORD_LIST.size(), 
						"Success", 
						JOptionPane.INFORMATION_MESSAGE);
			} catch (IOException ex) {
				JOptionPane.showMessageDialog(this,
						"Error loading file: " + ex.getMessage(),
						"Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void loadWordsFromFile(File file) throws IOException {
		try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
			String line;
			while ((line = reader.readLine()) != null) {
				String[] newWords = line.split(",");
				for (String word : newWords) {
					String trimmedWord = word.trim().toLowerCase();
					if (!trimmedWord.isEmpty() && !WORD_LIST.contains(trimmedWord)) {
						WORD_LIST.add(trimmedWord);
					}
				}
			}
		}
	}

	private void setupFrame() {
		setTitle("Typing Survival");
		setSize(900, 700);
		setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		setResizable(false);
		setLocationRelativeTo(null);

		// Create main panel with card layout
		JPanel mainPanel = new JPanel();
		cardLayout = new CardLayout();
		mainPanel.setLayout(cardLayout);
		setContentPane(mainPanel);
	}

	private void createStartPage() {
		startPanel = new JPanel() {
			/**
			 * 
			 */
			private static final long serialVersionUID = -5459182680086281995L;

			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);
				Graphics2D g2d = (Graphics2D) g;

				// Create gradient background
				GradientPaint gradient = new GradientPaint(
						0, 0, new Color(0, 0, 50),
						0, getHeight(), new Color(0, 0, 20)
						);
				g2d.setPaint(gradient);
				g2d.fillRect(0, 0, getWidth(), getHeight());

				// Draw game title
				g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
						RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
				g2d.setFont(new Font("Arial", Font.BOLD, 48));
				g2d.setColor(Color.WHITE);
				String title = "Typing Survival";
				FontMetrics fm = g2d.getFontMetrics();
				int titleWidth = fm.stringWidth(title);
				g2d.drawString(title, (getWidth() - titleWidth) / 2, getHeight() / 3);
			}
		};
		startPanel.setLayout(new GridBagLayout());

		// Create button panel
		JPanel buttonPanel = new JPanel(new GridBagLayout());
		buttonPanel.setOpaque(false);
		GridBagConstraints gbc = new GridBagConstraints();
		gbc.gridx = 0;
		gbc.gridy = 0;
		gbc.insets = new Insets(10, 0, 10, 0);

		// Create Start button
		JButton startButton = createStyledButton("Start Game");
		startButton.addActionListener(e -> startGame());
		buttonPanel.add(startButton, gbc);

		// Create Exit button
		gbc.gridy = 1;
		JButton exitButton = createStyledButton("Exit");
		exitButton.addActionListener(e -> System.exit(0));
		buttonPanel.add(exitButton, gbc);

		startPanel.add(buttonPanel);
		getContentPane().add(startPanel, START_PANEL);
	}

	private JButton createStyledButton(String text) {
		JButton button = new JButton(text) {
			/**
			 * 
			 */
			private static final long serialVersionUID = -1175123382436397519L;

			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2d = (Graphics2D) g;
				g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
						RenderingHints.VALUE_ANTIALIAS_ON);

				if (getModel().isPressed()) {
					g2d.setColor(new Color(0, 100, 0));
				} else if (getModel().isRollover()) {
					g2d.setColor(new Color(0, 150, 0));
				} else {
					g2d.setColor(new Color(0, 120, 0));
				}

				g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

				// Draw border
				g2d.setColor(new Color(0, 255, 0));
				g2d.setStroke(new BasicStroke(2));
				g2d.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 10, 10);

				// Draw text
				FontMetrics fm = g2d.getFontMetrics();
				Rectangle textRect = fm.getStringBounds(text, g2d).getBounds();
				int x = (getWidth() - textRect.width) / 2;
				int y = (getHeight() - textRect.height) / 2 + fm.getAscent();

				g2d.setColor(Color.WHITE);
				g2d.drawString(text, x, y);
			}
		};

		button.setPreferredSize(new Dimension(200, 50));
		button.setFont(new Font("Arial", Font.BOLD, 20));
		button.setFocusPainted(false);
		button.setBorderPainted(false);
		button.setContentAreaFilled(false);

		return button;
	}

	private void startGame() {
		// Create game panel if it doesn't exist
		if (gamePanel == null) {
			gamePanel = new GamePanel();
		}

		// Create a wrapper panel with BorderLayout
		JPanel wrapperPanel = new JPanel(new BorderLayout());
		wrapperPanel.add(gamePanel, BorderLayout.CENTER);
		wrapperPanel.add(inputField, BorderLayout.SOUTH);

		// Add wrapper panel to the card layout
		getContentPane().add(wrapperPanel, GAME_PANEL);

		// Reset game state
		resetGameState();

		// Setup UI components
		setupUIComponents();

		// Switch to game panel
		cardLayout.show(getContentPane(), GAME_PANEL);
		validate();
		repaint();

		// Force spawn initial words
		for (int i = 0; i < 3; i++) {
			spawnWord();
		}

		// Start timers
		startTimers();

		// Reset level
		currentLevel = 1;

		// Initialize and start level timer
		initializeLevelSystem();
		levelTimer.start();

		// Request focus
		inputField.requestFocus();
	}

	private void setupUIComponents() {
		// Setup input field if needed
		if (inputField == null) {
			setupInputField();
		}

		// Create menu bar if needed
		if (menuBar == null) {
			createMenuBar();
		}
		setJMenuBar(menuBar);
	}

	private void startTimers() {
		// Stop existing timers
		if (gameTimer != null) {
			gameTimer.stop();
			gameTimer = null;
		}
		if (spawnTimer != null) {
			spawnTimer.stop();
			spawnTimer = null;
		}

		// Create new timers
		gameTimer = new Timer(16, e -> {
			updateGame();
			repaint();
		});

		spawnTimer = new Timer(2000, e -> {
			if (words.size() < 5) { // Limit maximum words on screen
				spawnWord();
			}
		});
		spawnTimer.setInitialDelay(500);

		// Start timers
		gameTimer.start();
		spawnTimer.start();
	}

	private void resetGameState() {
		words = new ArrayList<>();
		projectiles = new ArrayList<>();
		explosions = new ArrayList<>();
		player = new Player();
		score = 0;
		currentLevel = 1; // Reset level
		isGameRunning = true;
		isPaused = false;
		currentTyping = "";
		currentTarget = null;
	}

	private void setupInputField() {
		inputField = new JTextField();
		inputField.getDocument().addDocumentListener(new DocumentListener() {
			public void insertUpdate(DocumentEvent e) {
				if (!isPaused && isGameRunning) {
					handleTyping(inputField.getText());
				}
			}
			public void removeUpdate(DocumentEvent e) {
				if (!isPaused && isGameRunning) {
					handleTyping(inputField.getText());
				}
			}
			public void changedUpdate(DocumentEvent e) {}
		});

		inputField.addKeyListener(new KeyAdapter() {
			@Override
			public void keyPressed(KeyEvent e) {
				if (e.getKeyCode() == KeyEvent.VK_SPACE) {
					e.consume();
					togglePause();
				}
			}
		});
	}

	private void spawnWord() {
		if (!isGameRunning || isPaused || WORD_LIST.isEmpty()) {
			return;
		}

		try {
			Random rand = new Random();
			String word = WORD_LIST.get(rand.nextInt(WORD_LIST.size()));

			// Calculate safe spawn area with more strict boundaries
			int menuBarHeight = getJMenuBar() != null ? getJMenuBar().getHeight() : 25;
			int inputFieldHeight = inputField != null ? inputField.getHeight() : 25;

			// Increase padding for better visibility
			int topBoundary = menuBarHeight + WORD_VERTICAL_MARGIN + 30;
			int bottomBoundary = getHeight() - inputFieldHeight - WORD_VERTICAL_MARGIN - 50; // Increased bottom margin

			// Ensure minimum space and validate boundaries
			if (bottomBoundary <= topBoundary || bottomBoundary - topBoundary < 100) {
				return; // Don't spawn if there isn't enough space
			}

			// Calculate spawn position with safe margins
			int x = getWidth() - 200;
			int availableHeight = bottomBoundary - topBoundary;
			int y = topBoundary + rand.nextInt(availableHeight);

			// Create and add word
			Word newWord = new Word(word, x, y, topBoundary, bottomBoundary); // Pass boundaries to constructor
			words.add(newWord);

		} catch (Exception e) {
			System.out.println("Error spawning word: " + e.getMessage());
		}
	}

	private void fireProjectile(Word targetWord) {
		// Remove the time check since we want immediate firing
		int startX = player.getX() + 20;
		int startY = player.getY() + 10;

		// Calculate direction with reduced spread for better accuracy
		double dx = targetWord.getX() - startX;
		double dy = targetWord.getY() - startY;

		// Reduce spread for more accurate shots
		double spread = 0.1; // Reduced from 0.2
		dy += (Math.random() - 0.5) * spread * dx;

		// Normalize direction
		double length = Math.sqrt(dx * dx + dy * dy);
		dx = dx / length;
		dy = dy / length;

		// Create projectile with random color
		float hue = (float)Math.random();
		Color projectileColor = Color.getHSBColor(hue, 0.8f, 1.0f);
		Projectile projectile = new Projectile(startX, startY, dx, dy, targetWord);
		projectile.setColor(projectileColor);
		projectiles.add(projectile);
	}

	private boolean isInSafeArea(int y) {
		int menuHeight = getJMenuBar().getHeight();
		int inputHeight = inputField.getHeight();
		int safeAreaTop = menuHeight + 30;
		int safeAreaBottom = getHeight() - inputHeight - 30;

		return y >= safeAreaTop && y <= safeAreaBottom;
	}

	private void updateGame() {
		if (!isGameRunning || isPaused) return;

		// Debug output
		//System.out.println("Updating game state. Words count: " + words.size());


		// Update words
		for (int i = words.size() - 1; i >= 0; i--) {
			Word word = words.get(i);
			word.move();

			// Debug output for word positions
			//System.out.println("Word position - " + word.getText() + ": " + word.getX() + "," + word.getY());

			if (word.getX() <= player.getX()) {
				gameOver();
				return;
			}

			// Check if word is out of bounds
			if (!isInSafeArea(word.getY())) {
				// Option 1: Remove the word
				words.remove(i);
				// Option 2: Adjust position to safe area
				/*
	            int newY = Math.min(Math.max(word.getY(), 
	                               menuHeight + 30),
	                               getHeight() - inputHeight - 30);
	            word.setY(newY);
				 */
			}

			// Highlight current target word
			if (word == currentTarget) {
				word.setHighlighted(true);
				word.setProgress((float)currentTyping.length() / word.getText().length());
			} else {
				word.setHighlighted(false);
				word.setProgress(0);
			}

			if (word.getX() <= player.getX()) {
				gameOver();
				return;
			}
		}

		// Update projectiles with improved collision
		for (int i = projectiles.size() - 1; i >= 0; i--) {
			Projectile projectile = projectiles.get(i);
			projectile.move();

			if (projectile.hasHitTarget()) {
				projectiles.remove(i);
				explosions.add(new Explosion(
						(int)projectile.x, 
						(int)projectile.y,
						new Color(
								(float)Math.random(), 
								(float)Math.random(), 
								(float)Math.random()
								)
						));
			} else if (projectile.isOffScreen(getWidth(), getHeight())) {
				projectiles.remove(i);
			}
		}

		// Update explosions
		for (int i = explosions.size() - 1; i >= 0; i--) {
			Explosion explosion = explosions.get(i);
			explosion.update();
			if (explosion.isFinished()) {
				explosions.remove(i);
			}
		}
	}

	private class Projectile {
		private double x, y;
		private double dx, dy;
		private static final double SPEED = 50.0;
		private Word targetWord;
		private static final int SIZE = 5;
		private Color color = Color.YELLOW; // Default color

		public Projectile(double x, double y, double dx, double dy, Word target) {
			this.x = x;
			this.y = y;
			this.dx = dx;
			this.dy = dy;
			this.targetWord = target;
		}

		public void setColor(Color color) {
			this.color = color;
		}

		public void move() {
			x += dx * SPEED;
			y += dy * SPEED;
		}

		public boolean hasHitTarget() {
			Rectangle projectileBounds = new Rectangle(
					(int)x - SIZE/2, 
					(int)y - SIZE/2, 
					SIZE, 
					SIZE
					);
			Rectangle wordBounds = new Rectangle(
					targetWord.getX(), 
					targetWord.getY() - 15, 
					100, 
					20
					);
			return projectileBounds.intersects(wordBounds);
		}

		public boolean isOffScreen(int width, int height) {
			return x < 0 || x > width || y < 0 || y > height;
		}

		public void draw(Graphics2D g2d) {
			// Draw trail
			Composite originalComposite = g2d.getComposite();
			g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));

			int trailLength = 20;
			g2d.setColor(color);
			g2d.setStroke(new BasicStroke(2));
			g2d.drawLine(
					(int)(x - dx * trailLength), 
					(int)(y - dy * trailLength),
					(int)x,
					(int)y
					);

			// Reset composite for projectile
			g2d.setComposite(originalComposite);

			// Draw projectile
			g2d.setColor(color);
			g2d.fillOval((int)x - SIZE/2, (int)y - SIZE/2, SIZE, SIZE);

			// Add glow effect
			Color glowColor = new Color(
					color.getRed(),
					color.getGreen(),
					color.getBlue(),
					50
					);
			g2d.setColor(glowColor);
			int glowSize = SIZE * 2;
			g2d.fillOval(
					(int)x - glowSize/2,
					(int)y - glowSize/2,
					glowSize,
					glowSize
					);
		}
	}

	private class Explosion {
		private int x, y;
		private int frame;
		private static final int TOTAL_FRAMES = 12; // Increased frames for smoother animation
		private static final int SIZE = 25; // Increased size
		private Color color;
		private List<Particle> particles;

		public Explosion(int x, int y, Color color) {
			this.x = x;
			this.y = y;
			this.frame = 0;
			this.color = color;
			this.particles = new ArrayList<>();

			// Create explosion particles
			int numParticles = 8;
			for (int i = 0; i < numParticles; i++) {
				double angle = (Math.PI * 2 * i) / numParticles;
				particles.add(new Particle(x, y, Math.cos(angle), Math.sin(angle)));
			}
		}

		private class Particle {
			double x, y, dx, dy;
			static final double SPEED = 3.0;

			public Particle(double x, double y, double dirX, double dirY) {
				this.x = x;
				this.y = y;
				this.dx = dirX * SPEED;
				this.dy = dirY * SPEED;
			}

			public void update() {
				x += dx;
				y += dy;
				dx *= 0.9; // Slow down over time
				dy *= 0.9;
			}
		}

		public void update() {
			frame++;
			for (Particle particle : particles) {
				particle.update();
			}
		}

		public void draw(Graphics2D g2d) {
			float alpha = 1.0f - (float)frame / TOTAL_FRAMES;
			Color fadeColor = new Color(
					color.getRed() / 255f,
					color.getGreen() / 255f,
					color.getBlue() / 255f,
					alpha
					);
			g2d.setColor(fadeColor);

			// Draw particles
			int particleSize = SIZE / 3;
			for (Particle particle : particles) {
				g2d.fillOval(
						(int)particle.x - particleSize/2,
						(int)particle.y - particleSize/2,
						particleSize,
						particleSize
						);
			}

			// Draw main explosion
			int currentSize = (int)(SIZE * (1.5 - (float)frame / TOTAL_FRAMES));
			g2d.fillOval(x - currentSize/2, y - currentSize/2, currentSize, currentSize);
		}

		public boolean isFinished() {
			return frame >= TOTAL_FRAMES;
		}
	}

	public void gameOver() {
		isGameRunning = false;

		// Stop timers
		if (gameTimer != null) {
			gameTimer.stop();
		}
		if (spawnTimer != null) {
			spawnTimer.stop();
		}
		if (levelTimer != null) {
			levelTimer.stop();
		}

		// Show game over dialog
		JOptionPane.showMessageDialog(this, "Game Over! Score: " + score);

		int choice = JOptionPane.showConfirmDialog(this, 
				"Would you like to play again?", 
				"Game Over", 
				JOptionPane.YES_NO_OPTION);

		if (choice == JOptionPane.YES_OPTION) {
			// Clean up existing game components
			resetGameComponents();
			// Show start panel
			cardLayout.show(getContentPane(), START_PANEL);
			validate();
			repaint();
		} else {
			cleanup();
		}
	}

	private void resetGameComponents() {
		if (gamePanel != null) {
			remove(gamePanel);
			gamePanel = null;
		}
		if (inputField != null) {
			remove(inputField);
		}
		setJMenuBar(null);
	}

	private class Player {
		private int x = 10;
		private int y = 300;

		public int getX() { return x; }
		public int getY() { return y; }
	}

	private class Word {
		private String text;
		private int x, y;
		private boolean highlighted;
		private float progress;
		private final int topBoundary;
		private final int bottomBoundary;
		private static final Font WORD_FONT = new Font("Arial", Font.BOLD, 20);
		private static int BASE_SPEED = 1;

		public Word(String text, int x, int y, int topBound, int bottomBound) {
			this.text = text;
			this.x = x;
			this.topBoundary = topBound;
			this.bottomBoundary = bottomBound;

			// Constrain initial y position
			this.y = Math.min(Math.max(y, topBoundary), bottomBoundary);
			this.highlighted = false;
			this.progress = 0;
		}

		public void move() {
			// Move word left with speed based on current level
			x -= WORD_SPEEDS[currentLevel - 1] * BASE_SPEED;

			// Ensure word stays within vertical bounds
			if (y < topBoundary) {
				y = topBoundary;
			} else if (y > bottomBoundary) {
				y = bottomBoundary;
			}
		}

		public void setHighlighted(boolean highlighted) {
			this.highlighted = highlighted;
		}

		public void setProgress(float progress) {
			this.progress = Math.max(0, Math.min(1, progress)); // Clamp between 0 and 1
		}

		public String getText() { 
			return text; 
		}

		public int getX() { 
			return x; 
		}

		public int getY() { 
			return y; 
		}

		public void draw(Graphics2D g2d) {
			// Only draw if within safe area
			if (y >= topBoundary && y <= bottomBoundary) {
				// Save original font and color
				Font originalFont = g2d.getFont();
				Color originalColor = g2d.getColor();

				try {
					// Set word font
					g2d.setFont(WORD_FONT);
					FontMetrics fm = g2d.getFontMetrics();
					int wordWidth = fm.stringWidth(text);

					if (highlighted) {
						// Draw progress bar background
						g2d.setColor(new Color(0, 50, 0, 100));
						g2d.fillRect(x, y - 15, wordWidth, 20);

						// Draw progress bar
						g2d.setColor(new Color(0, 255, 0, 100));
						int progressWidth = (int)(wordWidth * progress);
						if (progressWidth > 0) {
							g2d.fillRect(x, y - 15, progressWidth, 20);
						}

						// Draw glow effect
						Composite originalComposite = g2d.getComposite();
						g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));

						Color glowColor = new Color(0, 255, 0, 50);
						g2d.setColor(glowColor);
						for (int i = 1; i <= 3; i++) {
							g2d.drawString(text, x - i, y - i);
							g2d.drawString(text, x + i, y + i);
						}

						g2d.setComposite(originalComposite);

						// Draw main word
						g2d.setColor(Color.GREEN);
						g2d.drawString(text, x, y);

						// Draw typed portion
						if (currentTyping != null && !currentTyping.isEmpty()) {
							g2d.setColor(Color.YELLOW);
							String typedPortion = text.substring(0, 
									Math.min(currentTyping.length(), text.length()));
							g2d.drawString(typedPortion, x, y);
						}
					} else {
						// Draw normal word
						g2d.setColor(Color.WHITE);
						g2d.drawString(text, x, y);
					}
				} finally {
					// Restore original graphics settings
					g2d.setFont(originalFont);
					g2d.setColor(originalColor);
				}
			}
		}
	}

	private class GamePanel extends JPanel {
		/**
		 * 
		 */
		private static final long serialVersionUID = -8991166509066335312L;

		public GamePanel() {
			setLayout(null); // Allow absolute positioning
			setPreferredSize(new Dimension(900, 700));
			setBackground(Color.BLACK);
		}

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);

			Graphics2D g2d = (Graphics2D) g;
			g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
					RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

			// Draw background
			g2d.setColor(Color.BLACK);
			g2d.fillRect(0, 0, getWidth(), getHeight());

			// Draw player with gun effect
			g2d.setColor(Color.GREEN);
			g2d.fillRect(player.getX(), player.getY(), 20, 20);
			// Draw gun barrel
			g2d.setColor(Color.LIGHT_GRAY);
			g2d.fillRect(player.getX() + 20, player.getY() + 8, 20, 4);

			// Debug output
			//System.out.println("Number of words to draw: " + words.size());

			// Draw words first
			g2d.setFont(new Font("Arial", Font.BOLD, 20));
			for (Word word : words) {
				word.draw(g2d);
			}

			// Draw projectiles
			for (Projectile projectile : projectiles) {
				projectile.draw(g2d);
			}

			// Draw explosions
			for (Explosion explosion : explosions) {
				explosion.draw(g2d);
			}

			// Draw UI
			g2d.setColor(Color.GREEN);
			g2d.setFont(new Font("Arial", Font.BOLD, 20));
			g2d.drawString("Score: " + score, 10, 30);
			g2d.drawString("Words: " + WORD_LIST.size(), 10, 60);

			// Draw game boundaries for debugging
			/* 
		    g2d.setColor(Color.YELLOW);
		    int menuBarHeight = getJMenuBar() != null ? getJMenuBar().getHeight() : 25;
		    int inputFieldHeight = inputField != null ? inputField.getHeight() : 25;
		    g2d.drawLine(0, menuBarHeight + WORD_VERTICAL_MARGIN, 
		            getWidth(), menuBarHeight + WORD_VERTICAL_MARGIN);
		    g2d.drawLine(0, getHeight() - inputFieldHeight - WORD_VERTICAL_MARGIN,
		            getWidth(), getHeight() - inputFieldHeight - WORD_VERTICAL_MARGIN);
			 */

			// Draw UI with level information
			g2d.setColor(Color.GREEN);
			g2d.setFont(new Font("Arial", Font.BOLD, 20));
			g2d.drawString("Score: " + score, 10, 30);
			g2d.drawString("Words: " + WORD_LIST.size(), 10, 60);
			g2d.drawString("Level: " + currentLevel, 10, 90); // Add level display

			// Draw pause overlay
			if (isPaused) {
				drawPauseOverlay(g2d);
			}
		}

		private void drawPauseOverlay(Graphics2D g2d) {
			g2d.setColor(new Color(0, 0, 0, 180));
			g2d.fillRect(0, 0, getWidth(), getHeight());

			g2d.setColor(Color.WHITE);
			g2d.setFont(new Font("Arial", Font.BOLD, 36));
			String pauseText = "GAME PAUSED";
			FontMetrics fm = g2d.getFontMetrics();
			int textWidth = fm.stringWidth(pauseText);
			g2d.drawString(pauseText, 
					(getWidth() - textWidth) / 2,
					getHeight() / 2);

			g2d.setFont(new Font("Arial", Font.PLAIN, 18));
			String resumeText = "Press SPACE to resume";
			textWidth = fm.stringWidth(resumeText);
			g2d.drawString(resumeText,
					(getWidth() - textWidth) / 2,
					getHeight() / 2 + 40);
		}
	}

	public static void main(String[] args) {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			e.printStackTrace();
		}

		SwingUtilities.invokeLater(() -> {
			try {
				new TypingSurvivalGameV3_Engaging_FireExplode_RapidFiring().setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
				System.exit(1);
			}
		});
	}
}