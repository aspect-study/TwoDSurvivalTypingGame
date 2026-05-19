package app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;

public class TypingSurvivalGameBasic extends JFrame {
    /**
	 * 
	 */
	private static final long serialVersionUID = -5978582966040664658L;
	private ArrayList<Word> words;
    private Player player;
    private JTextField inputField;
    private int score;
    private boolean isGameRunning;
    private Timer gameTimer;
    private Timer spawnTimer;
    private static final String[] WORD_LIST = {
        "survive", "fight", "defend", "attack", "dodge",
        "jump", "run", "shield", "power", "health",
        "energy", "boost", "quick", "speed", "move"
    };
    
    public TypingSurvivalGameBasic() {
        // Initialize game components first
        initializeGameComponents();
        
        // Set up the frame
        setupFrame();
        
        // Start the game
        startGame();
    }

    private void initializeGameComponents() {
        // Initialize collections and objects
        words = new ArrayList<>();
        player = new Player(); // Fix: Initialize player here
        score = 0;
        isGameRunning = true;

        // Create input field
        inputField = new JTextField();
        inputField.addActionListener(e -> checkWord());
    }

    private void setupFrame() {
        setTitle("Typing Survival");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null); // Center the window

        // Add components to frame
        add(inputField, BorderLayout.SOUTH);
        add(new GamePanel(), BorderLayout.CENTER);
    }

    private void startGame() {
        // Initialize timers
        gameTimer = new Timer(16, e -> {
            updateGame();
            repaint();
        });
        
        spawnTimer = new Timer(2000, e -> spawnWord());
        
        // Start timers
        gameTimer.start();
        spawnTimer.start();
        
        // Set focus to input field
        inputField.requestFocus();
        
        setVisible(true);
    }
    
    private void spawnWord() {
        if (!isGameRunning) return;
        
        Random rand = new Random();
        String word = WORD_LIST[rand.nextInt(WORD_LIST.length)];
        int x = getWidth() - 100; // Use actual frame width
        int y = rand.nextInt(getHeight() - 100) + 50; // Adjust spawn area
        words.add(new Word(word, x, y));
    }
    
    private void checkWord() {
        String typed = inputField.getText().trim().toLowerCase();
        inputField.setText("");
        
        for (int i = 0; i < words.size(); i++) {
            Word word = words.get(i);
            if (word.getText().equals(typed)) {
                words.remove(i);
                score += 10;
                break;
            }
        }
    }
    
    private void updateGame() {
        if (!isGameRunning) return;
        
        // Update words position
        for (int i = words.size() - 1; i >= 0; i--) {
            Word word = words.get(i);
            word.move();
            
            // Check collision with player
            if (word.getX() <= player.getX()) {
                gameOver();
                return;
            }
        }
    }
    
    private void gameOver() {
        isGameRunning = false;
        gameTimer.stop();
        spawnTimer.stop();
        JOptionPane.showMessageDialog(this, "Game Over! Score: " + score);
        
        // Option to restart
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
        gameTimer.start();
        spawnTimer.start();
        inputField.requestFocus();
    }
    
    // Player class
    private class Player {
        private int x = 50;
        private int y = 300;
        
        public int getX() { return x; }
        public int getY() { return y; }
    }
    
    // Word class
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
    
    // Game Panel class
    private class GamePanel extends JPanel {
        /**
		 * 
		 */
		private static final long serialVersionUID = -1131656859761700137L;

		public GamePanel() {
            setBackground(Color.BLACK);
            setFocusable(false); // Keep focus on input field
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            // Use Graphics2D for better rendering
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // Draw player
            g2d.setColor(Color.GREEN);
            g2d.fillRect(player.getX(), player.getY(), 20, 20);
            
            // Draw words
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            for (Word word : words) {
                g2d.drawString(word.getText(), word.getX(), word.getY());
            }
            
            // Draw score
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            g2d.drawString("Score: " + score, 10, 30);
        }
    }
    
    public static void main(String[] args) {
        try {
            // Set system look and feel
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> new TypingSurvivalGameBasic());
    }
}