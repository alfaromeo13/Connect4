import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.*;

public class Connect4JFrame extends JFrame implements ActionListener {

    private Button          btn1, btn2, btn3, btn4, btn5, btn6, btn7;
    private Label           lblSpacer, lblRedMoves, lblYellowMoves, lblTotalMoves;
    private JLabel          lblMoveTime;
    private TextField       depth;
    private MenuItem        newMI, exitMI, redMI, yellowMI, humanRed, humanYellow, randomRed, randomYellow;
    private MenuItem        minimaxRed, minimaxYellow, minimaxAlphaBetaRed, minimaxAlphaBetaYellow;
    private int[][]         theArray;
    private boolean         end = false, gameStart = false, redIsAI = false, yellowIsAI = false, redIsMinimax = false;
    private boolean         yellowIsMinimax = false, redIsAlphaBeta = false, yellowIsAlphaBeta = false;

    public static final int BLANK = 0;
    public static final int RED = 1;
    public static final int YELLOW = 2;
    public static final int MAXROW = 6;     // 6 rows
    public static final int MAXCOL = 7;     // 7 columns
    private int redMoves = 0, yellowMoves = 0, totalMoves = 0;
    public static final String SPACE = "               "; // 18 spaces
    private int activeColour = RED;

    private final Random random = new Random();

    public Connect4JFrame() {
        setTitle("Connect4 by Jovan Vukovic");
        MenuBar mbar = new MenuBar();
        Menu fileMenu = new Menu("File");
        newMI = new MenuItem("New");
        newMI.addActionListener(this);
        fileMenu.add(newMI);
        exitMI = new MenuItem("Exit");
        exitMI.addActionListener(this);
        fileMenu.add(exitMI);
        mbar.add(fileMenu);
        Menu optMenu = new Menu("Options");
        redMI = new MenuItem("Red starts");
        redMI.addActionListener(this);
        optMenu.add(redMI);
        yellowMI = new MenuItem("Yellow starts");
        yellowMI.addActionListener(this);
        optMenu.add(yellowMI);
        mbar.add(optMenu);
        Menu playersMenu = new Menu("Players");
        humanRed = new MenuItem("Red: Human");
        humanRed.addActionListener(this);
        playersMenu.add(humanRed);
        randomRed = new MenuItem("Red: Random");
        randomRed.addActionListener(this);
        playersMenu.add(randomRed);
        minimaxRed = new MenuItem("Red: Minimax");
        minimaxRed.addActionListener(this);
        playersMenu.add(minimaxRed);
        minimaxAlphaBetaRed = new MenuItem("Red: Minimax α-β pruning");
        minimaxAlphaBetaRed.addActionListener(this);
        playersMenu.add(minimaxAlphaBetaRed);
        humanYellow = new MenuItem("Yellow: Human");
        humanYellow.addActionListener(this);
        playersMenu.add(humanYellow);
        randomYellow = new MenuItem("Yellow: Random");
        randomYellow.addActionListener(this);
        playersMenu.add(randomYellow);
        minimaxYellow = new MenuItem("Yellow: Minimax");
        minimaxYellow.addActionListener(this);
        playersMenu.add(minimaxYellow);
        minimaxAlphaBetaYellow= new MenuItem("Yellow: Minimax α-β pruning");
        minimaxAlphaBetaYellow.addActionListener(this);
        playersMenu.add(minimaxAlphaBetaYellow);

        mbar.add(playersMenu);
        setMenuBar(mbar);

        // Build control panel.
        Panel panel = new Panel();

        btn1 = new Button("1");
        btn1.addActionListener(this);
        panel.add(btn1);
        lblSpacer = new Label(SPACE);
        panel.add(lblSpacer);

        btn2 = new Button("2");
        btn2.addActionListener(this);
        panel.add(btn2);
        lblSpacer = new Label(SPACE);
        panel.add(lblSpacer);

        btn3 = new Button("3");
        btn3.addActionListener(this);
        panel.add(btn3);
        lblSpacer = new Label(SPACE);
        panel.add(lblSpacer);

        btn4 = new Button("4");
        btn4.addActionListener(this);
        panel.add(btn4);
        lblSpacer = new Label(SPACE);
        panel.add(lblSpacer);

        btn5 = new Button("5");
        btn5.addActionListener(this);
        panel.add(btn5);
        lblSpacer = new Label(SPACE);
        panel.add(lblSpacer);

        btn6 = new Button("6");
        btn6.addActionListener(this);
        panel.add(btn6);
        lblSpacer = new Label(SPACE);
        panel.add(lblSpacer);

        btn7 = new Button("7");
        btn7.addActionListener(this);
        panel.add(btn7);

        add(panel, BorderLayout.NORTH);

        Panel deptPanel = new Panel();
        depth = new TextField(Integer.toString(4));
        deptPanel.add(new Label("Enter desired depth:"));
        deptPanel.add(depth);
        add(deptPanel, BorderLayout.WEST);

        Panel statsPanel = new Panel();
        lblRedMoves = new Label("Red Moves: 0");
        lblYellowMoves = new Label("Yellow Moves: 0");
        lblTotalMoves = new Label("Total Moves: 0");
        lblMoveTime = new JLabel("Last Move Time: 0ms");
        statsPanel.add(lblRedMoves);
        statsPanel.add(lblYellowMoves);
        statsPanel.add(lblTotalMoves);
        statsPanel.add(lblMoveTime);
        add(statsPanel, BorderLayout.SOUTH);
        initialize();

        setSize(1095, 740);
        setResizable(false);
    } // Connect4

    public void initialize() {
        setupTable();
        lblRedMoves.setText("Red Moves: 0");
        lblYellowMoves.setText("Yellow Moves: 0");
        lblTotalMoves.setText("Total Moves: 0");
        lblMoveTime.setText("Last Move Time: ");
        lblMoveTime.setVisible(false);
        repaint();
    }// initialize

    private void setupTable(){
        theArray = new int[MAXROW][MAXCOL];
        end = false;
        gameStart = false;
        redMoves = yellowMoves = totalMoves = 0;
    }

    public void paint(Graphics g) {
        g.setColor(Color.BLUE);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g.fillRect(145, 50, 100+100*MAXCOL, 100+100*MAXROW);
        for (int row=0; row<MAXROW; row++)
            for (int col=0; col<MAXCOL; col++) {
                if (theArray[row][col]==BLANK) g.setColor(Color.WHITE);
                if (theArray[row][col]==RED) g.setColor(Color.RED);
                if (theArray[row][col]==YELLOW) g.setColor(Color.YELLOW);
                g.fillOval(195+100*col, 100+100*row, 100, 100);
            }
        check4(g);
    } // paint

    public void putDisk(int n) {
        // put a disk on top of column n
        // if game is won, do nothing
        if (end) return;

        gameStart=true;
        long startTime = System.currentTimeMillis();
        int row;
        n--;
        for (row=0; row<MAXROW; row++)
            if (theArray[row][n]>0) break;

        if (row>0) {
            totalMoves++;
            theArray[--row][n]=activeColour;
            if (activeColour==RED) {
                redMoves++;
                activeColour = YELLOW;
            }else {
                yellowMoves++;
                activeColour = RED;
            }
            lblRedMoves.setText("Red Moves: " + redMoves);
            lblYellowMoves.setText("Yellow Moves: " + yellowMoves);
            lblTotalMoves.setText("Total Moves: " + totalMoves);
            long endTime = System.currentTimeMillis();
            lblMoveTime.setText("Last Move Time: " + (endTime - startTime) + "ms");

            // Check for a win immediately after placing the disk
            check4(getGraphics()); // Pass the graphics context to check4
            repaint(); // Redraw the board

            if (!end && isAI(activeColour)) makeMove();
        }
    }

    private boolean isAI(int player) {
        return (player == RED && redIsAI) || (player == YELLOW && yellowIsAI);
    }

    private boolean isValidMove(int col) {
        return theArray[0][col - 1] == BLANK;
    }


    /**
     *          MOVE OPTIONS :  MINIMAX
     *                          MINIMAX + ALPHA BETA PRUNING
     *                          RANDOM
     */

    public void makeMove() {
        int bestMove = -1;

        if ((redIsMinimax && activeColour == RED) || (yellowIsMinimax && activeColour == YELLOW))
            bestMove = minimaxMove();
        else if ((redIsAlphaBeta && activeColour == RED) || (yellowIsAlphaBeta && activeColour == YELLOW))
            bestMove = minimaxMoveAlphaBeta();
        else
            bestMove = makeRandomMove();

        if (bestMove != -1) putDisk(bestMove);
    }

    /**
     *          PART FOR MINIMAX
     */

    public int minimaxMove() {

        long startTime = System.currentTimeMillis(); // Start timing

        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;

        for (int col = 0; col < MAXCOL; col++) {
            if (isValidMove(col + 1)) {
                int row = getLowestEmptyRow(col);
                if (row == -1) continue; // Skip full columns

                theArray[row][col] = activeColour;  // Simulate move
                int score = minimax(Integer.parseInt(depth.getText())- 1, false, activeColour);
                theArray[row][col] = BLANK;  // Undo move

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = col + 1;
                }
            }
        }

        long endTime = System.currentTimeMillis(); // End timing
        // TODO System.out.println("Simple Minimax Execution Time: " + (endTime - startTime) + " ms");

        return bestMove != -1 ? bestMove : findFirstValidMove();
    }

    private int minimax(int depth, boolean maximizing, int player) {
        if (depth == 0 || end)
            return evaluateBoard(player);

        int bestScore = maximizing ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        for (int col = 0; col < MAXCOL; col++) {
            if (isValidMove(col + 1)) {
                int row = getLowestEmptyRow(col);
                theArray[row][col] = maximizing ? player : 3 - player;
                int score = minimax(depth - 1, !maximizing, player);
                theArray[row][col] = BLANK;
                bestScore = maximizing ? Math.max(bestScore, score) : Math.min(bestScore, score);
            }
        }

        return bestScore;
    }

    public int makeRandomMove() {
        if (end) return -1; // Prevent AI move after game is over

        // Create a list of available columns
        List<Integer> validColumns = new ArrayList<>();
        for (int col = 1; col <= MAXCOL; col++) {
            if (isValidMove(col)) {
                validColumns.add(col);
            }
        }

        // Pick a random column from the available ones
        return validColumns.isEmpty() ? -1 : validColumns.get(random.nextInt(validColumns.size()));

        /* explanation:
         *      int nxt = random.nextInt(10); Returns number between 0-9
         */
    }

    private int evaluateBoard(int player) {

        int score = 0;

        // Center control: Favor placing disks near the center column
        for (int row = 0; row < MAXROW; row++) {
            for (int col = 0; col < MAXCOL; col++) {
                if (theArray[row][col] == player) {
                    score += getCenterScore(col);
                }
            }
        }

        // Check horizontal sequences
        for (int row = 0; row < MAXROW; row++) {
            for (int col = 0; col < MAXCOL - 3; col++) {
                score += evaluateLine(player, row, col, 0, 1);
            }
        }

        // Check vertical sequences
        for (int col = 0; col < MAXCOL; col++) {
            for (int row = 0; row < MAXROW - 3; row++) {
                score += evaluateLine(player, row, col, 1, 0);
            }
        }

        // Check diagonal (bottom-left to top-right)
        for (int row = 0; row < MAXROW - 3; row++) {
            for (int col = 0; col < MAXCOL - 3; col++) {
                score += evaluateLine(player, row, col, 1, 1);
            }
        }

        // Check diagonal (top-left to bottom-right)
        for (int row = 3; row < MAXROW; row++) {
            for (int col = 0; col < MAXCOL - 3; col++) {
                score += evaluateLine(player, row, col, -1, 1);
            }
        }

        return score;
    }

    private int getCenterScore(int col) {
        // Assign weights for each column to favor center control
        int[] columnScores = {3, 4, 5, 7, 5, 4, 3};
        return columnScores[col];
    }

    private int evaluateLine(int player, int row, int col, int rowDelta, int colDelta) {
        int playerCount = 0, opponentCount = 0;
        int opponent = (player == RED) ? YELLOW : RED;

        for (int i = 0; i < 4; i++) {
            if (theArray[row + i * rowDelta][col + i * colDelta] == player) {
                playerCount++;
            } else if (theArray[row + i * rowDelta][col + i * colDelta] == opponent) {
                opponentCount++;
            }
        }

        // Winning move
        if (playerCount == 4) return 10000;

        // Losing move (opponent about to win)
        if (opponentCount == 4) return -10000;

        // Favorable positions
        if (playerCount == 3 && opponentCount == 0) return 100;  // Almost winning
        if (playerCount == 2 && opponentCount == 0) return 10;   // Good position

        // Dangerous positions
        if (opponentCount == 3 && playerCount == 0) return -500;  // Almost losing
        if (opponentCount == 2 && playerCount == 0) return -10;   // Risky position

        return playerCount - opponentCount; // Default scoring
    }

    /**
     *          PART FOR ALPHA BETA PRUNING
     */

    public int minimaxMoveAlphaBeta() {

        long startTime = System.currentTimeMillis(); // Start timing

        int bestScore = Integer.MIN_VALUE;
        int bestMove = -1;
        int alpha = Integer.MIN_VALUE;
        int beta = Integer.MAX_VALUE;

        for (int col = 0; col < MAXCOL; col++) {
            if (isValidMove(col + 1)) {
                int row = getLowestEmptyRow(col);
                if (row == -1) continue; // Skip full columns

                theArray[row][col] = activeColour;  // Simulate move
                int score = minimaxAlphaBeta(Integer.parseInt(depth.getText()) - 1, false, activeColour, alpha, beta);
                theArray[row][col] = BLANK;  // Undo move

                if (score > bestScore) {
                    bestScore = score;
                    bestMove = col + 1;
                }

                // Update alpha
                alpha = Math.max(alpha, bestScore);
            }
        }

        long endTime = System.currentTimeMillis(); // End timing
       // TODO: System.out.println("Alpha-Beta Minimax Execution Time: " + (endTime - startTime) + " ms");

        return bestMove != -1 ? bestMove : findFirstValidMove();
    }

    private int minimaxAlphaBeta(int depth, boolean maximizing, int player, int alpha, int beta) {
        if (depth == 0 || end) {
            return evaluateBoard(player);
        }

        if (maximizing) {
            int bestScore = Integer.MIN_VALUE;
            for (int col = 0; col < MAXCOL; col++) {
                if (isValidMove(col + 1)) {
                    int row = getLowestEmptyRow(col);
                    theArray[row][col] = player;
                    int score = minimaxAlphaBeta(depth - 1, false, player, alpha, beta);
                    theArray[row][col] = BLANK;
                    bestScore = Math.max(bestScore, score);
                    alpha = Math.max(alpha, bestScore);
                    if (beta <= alpha) break; // Alpha-beta pruning
                }
            }
            return bestScore;
        } else {
            int bestScore = Integer.MAX_VALUE;
            for (int col = 0; col < MAXCOL; col++) {
                if (isValidMove(col + 1)) {
                    int row = getLowestEmptyRow(col);
                    theArray[row][col] = 3 - player;
                    int score = minimaxAlphaBeta(depth - 1, true, player, alpha, beta);
                    theArray[row][col] = BLANK;
                    bestScore = Math.min(bestScore, score);
                    beta = Math.min(beta, bestScore);
                    if (beta <= alpha) break; // Alpha-beta pruning
                }
            }
            return bestScore;
        }
    }

    public void displayWinner(Graphics g, int n) {
        g.setColor(Color.BLACK);
        Graphics2D g2 = (Graphics2D)g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("Courier", Font.BOLD, 100));
        if (n==RED)
            g2.drawString("Red wins!", 290, 440);
        else
            g2.drawString("Yellow wins!", 200, 440);
        end=true;
    }

    private int getLowestEmptyRow(int col) {
        for (int row = MAXROW - 1; row >= 0; row--) {
            if (theArray[row][col] == BLANK) {
                return row;
            }
        }
        return -1; // Column is full
    }

    private int findFirstValidMove() {
        for (int col = 0; col < MAXCOL; col++) {
            if (isValidMove(col + 1)) return col + 1;
        }
        return 1;
    }

    public int check4(Graphics g) {
        // see if there are 4 disks in a row: horizontal, vertical or diagonal
        // horizontal rows
        for (int row=0; row<MAXROW; row++) {
            for (int col=0; col<MAXCOL-3; col++) {
                int curr = theArray[row][col];
                if (curr>0
                        && curr == theArray[row][col+1]
                        && curr == theArray[row][col+2]
                        && curr == theArray[row][col+3]) {
                    if(g != null) displayWinner(g, theArray[row][col]);
                    end = true;
                    return curr;
                }
            }
        }
        // vertical columns
        for (int col=0; col<MAXCOL; col++) {
            for (int row=0; row<MAXROW-3; row++) {
                int curr = theArray[row][col];
                if (curr>0
                        && curr == theArray[row+1][col]
                        && curr == theArray[row+2][col]
                        && curr == theArray[row+3][col]){
                    end = true;
                    if(g != null) displayWinner(g, theArray[row][col]);
                    return curr;
                }
            }
        }
        // diagonal lower left to upper right
        for (int row=0; row<MAXROW-3; row++) {
            for (int col=0; col<MAXCOL-3; col++) {
                int curr = theArray[row][col];
                if (curr>0
                        && curr == theArray[row+1][col+1]
                        && curr == theArray[row+2][col+2]
                        && curr == theArray[row+3][col+3]){
                    end = true;
                    if(g != null) displayWinner(g, theArray[row][col]);
                    return curr;
                }
            }
        }
        // diagonal upper left to lower right
        for (int row=MAXROW-1; row>=3; row--) {
            for (int col=0; col<MAXCOL-3; col++) {
                int curr = theArray[row][col];
                if (curr>0
                        && curr == theArray[row-1][col+1]
                        && curr == theArray[row-2][col+2]
                        && curr == theArray[row-3][col+3]) {
                    end = true;
                    if(g != null) displayWinner(g, theArray[row][col]);
                    return curr;
                }
            }
        }
        return BLANK;
    } // end check4

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btn1)
            putDisk(1);
        else if (e.getSource() == btn2)
            putDisk(2);
        else if (e.getSource() == btn3)
            putDisk(3);
        else if (e.getSource() == btn4)
            putDisk(4);
        else if (e.getSource() == btn5)
            putDisk(5);
        else if (e.getSource() == btn6)
            putDisk(6);
        else if (e.getSource() == btn7)
            putDisk(7);
        else if (e.getSource() == newMI) {
            end=false;
            initialize();
            repaint();
        } else if (e.getSource() == exitMI)
            System.exit(0);
        else if (e.getSource() == randomRed) {
            redIsAI = true;
            lblMoveTime.setVisible(false);
        }
        else if (e.getSource() == humanRed) {
            redIsAI = false;
            redIsMinimax = false;
            lblMoveTime.setVisible(false);
        }
        else if (e.getSource() == randomYellow) {
            yellowIsAI = true;
            yellowIsMinimax = false;
            lblMoveTime.setVisible(false);
        }
        else if (e.getSource() == humanYellow) {
            yellowIsAI = false;
            lblMoveTime.setVisible(false);
        }
        else if (e.getSource() == minimaxRed) {
            redIsAI = true; // isAI() detects Minimax players.
            redIsMinimax = true;
            lblMoveTime.setVisible(true);
        }
        else if (e.getSource() == minimaxYellow) {
            yellowIsAI = true; // isAI() detects Minimax players.
            yellowIsMinimax = true;
            lblMoveTime.setVisible(true);
        }
        else if (e.getSource() == minimaxAlphaBetaRed) {
            redIsAI = true;
            redIsMinimax = false;
            redIsAlphaBeta = true; // New variable to track α-β Minimax
            lblMoveTime.setVisible(true);
        }
        else if (e.getSource() == minimaxAlphaBetaYellow) {
            yellowIsAI = true;
            yellowIsMinimax = false;
            yellowIsAlphaBeta = true; // New variable to track α-β Minimax
            lblMoveTime.setVisible(true);
        }
        else if (isAI(activeColour)) makeMove();
        else if (e.getSource() == redMI) { // don't change colour to play in middle of game
            if (!gameStart) activeColour=RED;
        } else if (e.getSource() == yellowMI) {
            if (!gameStart) activeColour=YELLOW;
        }
    } // end ActionPerformed

    public void TEST_CASES() {

        long startTime = System.currentTimeMillis();
        ExecutorService executor = Executors.newFixedThreadPool(3);

        Future<int[]> randomVsMinimax = executor.submit(() -> new Connect4JFrame().playMatchup(false, true, false, false));
        Future<int[]> randomVsAlphaBeta = executor.submit(() -> new Connect4JFrame().playMatchup(false, false, false, true));
        Future<int[]> minimaxVsAlphaBeta = executor.submit(() -> new Connect4JFrame().playMatchup(true, false, false, true));

        try {

            int[] result1 = randomVsMinimax.get();
            int[] result2 = randomVsAlphaBeta.get();
            int[] result3 = minimaxVsAlphaBeta.get();

            System.out.println("Performance Comparison After 300 Games finished after: " + (System.currentTimeMillis() - startTime) + " ms");
            System.out.println("Random Wins: " + result1[0] + " vs Minimax Wins: " + (100 - result1[0] - result1[1]) + " / Draws: " + result1[1]);
            System.out.println("Random Wins: " + result2[0] + " vs Alpha-Beta Wins: " + (100 - result2[0] - result2[1]) + " / Draws: " + result2[1]);
            System.out.println("Minimax Wins: " + result3[0] + " vs Alpha-Beta Wins: " + (100 - result3[0] - result3[1]) + " / Draws: " + result3[1]);

        } catch (InterruptedException | ExecutionException e) {
            System.err.println(e.getMessage());
        } finally {
            executor.shutdown();
        }
    }

    private int[] playMatchup(boolean redMinimax, boolean yellowMinimax, boolean redAlphaBeta, boolean yellowAlphaBeta) {

        int wins = 0, draws = 0;

        redIsAI = true;
        yellowIsAI = true;
        redIsMinimax = redMinimax;
        redIsAlphaBeta = redAlphaBeta;
        yellowIsMinimax = yellowMinimax;
        yellowIsAlphaBeta = yellowAlphaBeta;

        for (int i = 0; i < 100; i++) {
            setupTable();

            // Alternate starting player for fairness
            boolean redFirst = (i % 2 == 0);

            while (!end) {
                int winner;

                // Red's turn
                if (redFirst) {
                    int redMove = getMove(redMinimax, redAlphaBeta);
                    if (redMove != -1) putDisk(redMove);

                    // Check if the game ended
                    winner = check4(null);
                    if (winner != BLANK || isBoardFull()) break;
                }

                // Yellow's turn
                int yellowMove = getMove(yellowMinimax, yellowAlphaBeta);
                if (yellowMove != -1) putDisk(yellowMove);

                // Check if the game ended
                winner = check4(null);
                if (winner != BLANK || isBoardFull()) break;

                // Red's turn (if Yellow played first)
                if (!redFirst) {
                    int redMove = getMove(redMinimax, redAlphaBeta);
                    if (redMove != -1) putDisk(redMove);

                    // Check if the game ended
                    winner = check4(null);
                    if (winner != BLANK || isBoardFull()) break;
                }
            }

            // Determine the winner or if it's a draw
            int finalWinner = check4(null);
            if (finalWinner == RED) wins++;
            else if (finalWinner == BLANK) draws++;
        }

        return new int[]{wins, draws};
    }

    private boolean isBoardFull() {
        for (int col = 0; col < MAXCOL; col++) {
            if (theArray[0][col] == BLANK) { // If the top row of any column is blank, board isn't full
                return false;
            }
        }
        return true;
    }

    private int getMove(boolean isMinimax, boolean isAlphaBeta) {
        if (isMinimax) return minimaxMove();
        else if (isAlphaBeta) return minimaxMoveAlphaBeta();
        else return makeRandomMove();
    }
}