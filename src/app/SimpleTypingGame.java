package app;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.Random;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class SimpleTypingGame extends JFrame {
    // Game components
    private ArrayList<Word> words;
    private JTextField inputField;
    private int score;
    private boolean gameRunning;
    private Timer gameTimer;
    private Timer wordTimer;
    
    // List of words that will fall
    private String[] wordList = {
        "hello", "world", "java", "code", "game",
        "fun", "type", "fast", "score", "win"
    };

    // Constructor
    public SimpleTypingGame() {
        // Initialize game
        words = new ArrayList<>();
        score = 0;
        gameRunning = true;
        
        // Setup the game window
        setupWindow();
        
        // Create input field for typing
        createInputField();
        
        // Make the window visible - THIS IS IMPORTANT!
        setVisible(true);
        
        // Start the game after window is visible
        startGame();
        
        // Request focus on input field
        inputField.requestFocus();
    }
    
    // Setup the game window
    private void setupWindow() {
        setTitle("Typing Game");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);  // Prevent window resizing
        
        // Add a game panel where words will be drawn
        add(new GamePanel(), BorderLayout.CENTER);
    }
    
    // Create the text field where player types
    private void createInputField() {
        inputField = new JTextField();
        // Make input field larger and more visible
        inputField.setFont(new Font("Arial", Font.PLAIN, 16));
        inputField.setPreferredSize(new Dimension(600, 30));
        
        // Add action listener for Enter key
        inputField.addActionListener(e -> {
            checkWord();
            inputField.requestFocus(); // Keep focus on input field
        });
        
        // Add the input field at the bottom
        add(inputField, BorderLayout.SOUTH);
    }
    
    // Start the game timers
    private void startGame() {
        // Timer for updating game (moving words down)
        gameTimer = new Timer(50, e -> {
            updateGame();
            repaint();  // Request repaint after each update
        });
        
        // Timer for adding new words
        wordTimer = new Timer(2000, e -> addNewWord());
        
        gameTimer.start();
        wordTimer.start();
    }
    
    // Add a new word at the top of the screen
    private void addNewWord() {
        if (!gameRunning) return;
        
        Random rand = new Random();
        String text = wordList[rand.nextInt(wordList.length)];
        // Make sure word appears within visible area
        int x = rand.nextInt(getWidth() - 100); // Leave margin for word width
        
        words.add(new Word(text, x, 20)); // Start a bit below top edge
    }
    
    // Check if typed word matches any falling word
    private void checkWord() {
        String typed = inputField.getText().trim().toLowerCase();
        inputField.setText("");
        
        if (typed.isEmpty()) return;  // Skip empty input
        
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).text.equals(typed)) {
                words.remove(i);
                score += 10;
                break;
            }
        }
    }
    
    // Update game state
    private void updateGame() {
        if (!gameRunning) return;
        
        // Move words down and check if they hit bottom
        for (int i = words.size() - 1; i >= 0; i--) {
            Word word = words.get(i);
            word.y += 1; // Reduced speed to make game easier
            
            // If word hits bottom, game over
            if (word.y > getHeight() - 70) { // Adjusted for input field height
                gameOver();
                return;
            }
        }
    }
    
    // Game over
    private void gameOver() {
        gameRunning = false;
        gameTimer.stop();
        wordTimer.stop();
        
        JOptionPane.showMessageDialog(this, "Game Over! Score: " + score);
        
        // Ask to play again
        int choice = JOptionPane.showConfirmDialog(this, 
            "Play again?", "Game Over", JOptionPane.YES_NO_OPTION);
            
        if (choice == JOptionPane.YES_OPTION) {
            resetGame();
        } else {
            System.exit(0);
        }
    }
    
    // Reset game to play again
    private void resetGame() {
        words.clear();
        score = 0;
        gameRunning = true;
        gameTimer.start();
        wordTimer.start();
        inputField.setText("");
        inputField.requestFocus();
    }
    
    // Class to represent a word
    private class Word {
        String text;
        int x;
        int y;
        
        Word(String text, int x, int y) {
            this.text = text;
            this.x = x;
            this.y = y;
        }
    }
    
    // Panel where the game is drawn
    private class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            // Draw black background
            g.setColor(Color.BLACK);
            g.fillRect(0, 0, getWidth(), getHeight());
            
            // Draw score
            g.setColor(Color.GREEN);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("Score: " + score, 10, 30);
            
            // Draw words
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 16));
            for (Word word : words) {
                g.drawString(word.text, word.x, word.y);
            }
            
            // Draw instructions if game is starting
            if (score == 0 && words.isEmpty()) {
                g.setColor(Color.YELLOW);
                g.setFont(new Font("Arial", Font.PLAIN, 16));
                g.drawString("Type the falling words and press Enter!", 
                    getWidth()/2 - 150, getHeight()/2);
            }
        }
    }
    
    // Main method to start the game
    public static void main(String[] args) {
        // Run the game in the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new SimpleTypingGame());
    }
}