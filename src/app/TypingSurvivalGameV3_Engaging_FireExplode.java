package app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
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

public class TypingSurvivalGameV3_Engaging_FireExplode extends JFrame {
    /**
	 * 
	 */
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
    private static List<String> WORD_LIST = new ArrayList<>(Arrays.asList(
        "survive", "fight", "defend", "attack", "dodge",
        "jump", "run", "shield", "power", "health",
        "energy", "boost", "quick", "speed", "move"
    ));
    private JMenuBar menuBar;
    private JMenuItem pauseMenuItem;
    
    public TypingSurvivalGameV3_Engaging_FireExplode() {
        initializeGameComponents();
        setupFrame();
        startGame();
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

        inputField = new JTextField();
        inputField.addActionListener(e -> checkWord());
        
        InputMap inputMap = inputField.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actionMap = inputField.getActionMap();
        
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "pause");
        actionMap.put("pause", new AbstractAction() {
            /**
			 * 
			 */
			private static final long serialVersionUID = 2430902364771308272L;

			@Override
            public void actionPerformed(ActionEvent e) {
                togglePause();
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
            pauseMenuItem.setText("Resume");
        } else {
            gameTimer.start();
            spawnTimer.start();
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
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);

        setJMenuBar(menuBar);
        add(inputField, BorderLayout.SOUTH);
        add(new GamePanel(), BorderLayout.CENTER);
    }

    private void startGame() {
        gameTimer = new Timer(16, e -> {
            updateGame();
            repaint();
        });
        
        spawnTimer = new Timer(2000, e -> spawnWord());
        
        gameTimer.start();
        spawnTimer.start();
        inputField.requestFocus();
        
        setVisible(true);
    }
    
    private void spawnWord() {
        if (!isGameRunning || isPaused) return;
        
        Random rand = new Random();
        String word = WORD_LIST.get(rand.nextInt(WORD_LIST.size()));
        int x = getWidth() - 100;
        int y = rand.nextInt(getHeight() - 100) + 50;
        words.add(new Word(word, x, y));
    }
    
    private void checkWord() {
        if (isPaused) return;
        
        String typed = inputField.getText().trim().toLowerCase();
        inputField.setText("");
        
        Word targetWord = null;
        for (Word word : words) {
            if (word.getText().equals(typed)) {
                targetWord = word;
                fireProjectile(targetWord);
                break;
            }
        }
    }
    
    private void fireProjectile(Word targetWord) {
        int startX = player.getX() + 20; // Start from right edge of player
        int startY = player.getY() + 10; // Start from middle of player
        
        // Calculate direction vector
        double dx = targetWord.getX() - startX;
        double dy = targetWord.getY() - startY;
        
        // Normalize direction
        double length = Math.sqrt(dx * dx + dy * dy);
        dx = dx / length;
        dy = dy / length;
        
        projectiles.add(new Projectile(startX, startY, dx, dy, targetWord));
    }
    
    private void updateGame() {
        if (!isGameRunning || isPaused) return;
        
        // Update words
        for (int i = words.size() - 1; i >= 0; i--) {
            Word word = words.get(i);
            word.move();
            
            if (word.getX() <= player.getX()) {
                gameOver();
                return;
            }
        }
        
        // Update projectiles
        for (int i = projectiles.size() - 1; i >= 0; i--) {
            Projectile projectile = projectiles.get(i);
            projectile.move();
            
            // Check if projectile hit its target
            if (projectile.hasHitTarget()) {
                Word target = projectile.getTargetWord();
                words.remove(target);
                projectiles.remove(i);
                explosions.add(new Explosion(target.getX(), target.getY()));
                score += 10;
            }
            
            // Remove projectiles that went off screen
            if (projectile.isOffScreen(getWidth(), getHeight())) {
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
        private static final double SPEED = 15.0;
        private Word targetWord;
        private static final int SIZE = 5;
        
        public Projectile(double x, double y, double dx, double dy, Word target) {
            this.x = x;
            this.y = y;
            this.dx = dx;
            this.dy = dy;
            this.targetWord = target;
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
        
        public Word getTargetWord() {
            return targetWord;
        }
        
        public void draw(Graphics2D g2d) {
            g2d.setColor(Color.YELLOW);
            g2d.fillOval((int)x - SIZE/2, (int)y - SIZE/2, SIZE, SIZE);
        }
    }
    
    private class Explosion {
        private int x, y;
        private int frame;
        private static final int TOTAL_FRAMES = 10;
        private static final int SIZE = 30;
        
        public Explosion(int x, int y) {
            this.x = x;
            this.y = y;
            this.frame = 0;
        }
        
        public void update() {
            frame++;
        }
        
        public boolean isFinished() {
            return frame >= TOTAL_FRAMES;
        }
        
        public void draw(Graphics2D g2d) {
            float alpha = 1.0f - (float)frame / TOTAL_FRAMES;
            Color color = new Color(1.0f, 0.8f, 0.0f, alpha);
            g2d.setColor(color);
            
            int currentSize = SIZE * (TOTAL_FRAMES - frame) / TOTAL_FRAMES;
            g2d.fillOval(
                x - currentSize/2,
                y - currentSize/2,
                currentSize,
                currentSize
            );
        }
    }
    
    private void gameOver() {
        isGameRunning = false;
        gameTimer.stop();
        spawnTimer.stop();
        JOptionPane.showMessageDialog(this, "Game Over! Score: " + score);
        
        int choice = JOptionPane.showConfirmDialog(this, 
            "Would you like to play again?", 
            "Game Over", 
            JOptionPane.YES_NO_OPTION);
            
        if (choice == JOptionPane.YES_OPTION) {
            resetGame();
        } else {
            dispose();
        }
    }
    
    private void resetGame() {
        words.clear();
        score = 0;
        isGameRunning = true;
        isPaused = false;
        pauseMenuItem.setText("Pause");
        gameTimer.start();
        spawnTimer.start();
        inputField.requestFocus();
    }
    
    private class Player {
        private int x = 50;
        private int y = 300;
        
        public int getX() { return x; }
        public int getY() { return y; }
    }
    
    private class Word {
        private String text;
        private int x;
        private int y;
        private static final int SPEED = 2;
        
        public Word(String text, int x, int y) {
            this.text = text;
            this.x = x;
            this.y = y;
        }
        
        public void move() {
            x -= SPEED;
        }
        
        public String getText() { return text; }
        public int getX() { return x; }
        public int getY() { return y; }
    }
    
    private class GamePanel extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = -1716412813808402595L;

		public GamePanel() {
            setBackground(Color.BLACK);
            setFocusable(false);
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // Draw player
            g2d.setColor(Color.GREEN);
            g2d.fillRect(player.getX(), player.getY(), 20, 20);
            
            // Draw projectiles
            for (Projectile projectile : projectiles) {
                projectile.draw(g2d);
            }
            
            // Draw explosions
            for (Explosion explosion : explosions) {
                explosion.draw(g2d);
            }
            
            // Draw words
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            for (Word word : words) {
                g2d.drawString(word.getText(), word.getX(), word.getY());
            }
            
            // Draw score and word count
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            g2d.drawString("Score: " + score, 10, 30);
            g2d.drawString("Words Available: " + WORD_LIST.size(), 10, 60);
            
            // Draw pause overlay if paused
            if (isPaused) {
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
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new TypingSurvivalGameV3_Engaging_FireExplode());
    }
}