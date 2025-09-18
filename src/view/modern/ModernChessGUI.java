package view.modern;

import controller.Game;
import controller.ai.*;
import view.ImageUtil;
import view.modern.ModernUIComponents.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import model.board.Position;
import model.pieces.Pawn;
import model.pieces.Piece;

/**
 * Modern futuristic chess GUI with neon styling and advanced AI.
 * Features a dark theme with glowing elements and smooth animations.
 */
public class ModernChessGUI extends JFrame {
    private static final long serialVersionUID = 1L;

    private final Game game;
    private ChessAI currentAI;

    // UI Components
    private NeonPanel boardPanel;
    private final NeonSquareButton[][] squares = new NeonSquareButton[8][8];
    private NeonLabel statusLabel;
    private JTextArea historyArea;
    private JScrollPane historyScroll;

    // Game controls
    private JComboBox<String> difficultyCombo;
    private JCheckBox aiEnabledCheck;
    private JCheckBox aiPlaysWhiteCheck;
    private NeonButton newGameButton;
    private NeonButton undoButton;

    // Game state
    private Position selectedSquare = null;
    private List<Position> legalMoves = new ArrayList<>();
    private Position lastMoveFrom = null;
    private Position lastMoveTo = null;
    private boolean aiThinking = false;

    public ModernChessGUI() {
        super("Xadrez");

        // Initialize game and AI
        this.game = new Game();
        this.currentAI = AIFactory.createAI(AIFactory.DifficultyLevel.EASY);

        // Setup UI
        setupLookAndFeel();
        initializeComponents();
        initializeControls();
        layoutComponents();
        setupEventHandlers();
        setupKeyBindings();

        // Final setup
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 800));
        setLocationRelativeTo(null);

        // Initial UI update
        refreshBoard();
        updateStatus();

        setVisible(true);

        // Start futuristic animations
        SwingUtilities.invokeLater(() -> {
            animateStartup();
        });
    }

    private void setupLookAndFeel() {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");

            // Dark theme customizations
            UIManager.put("Panel.background", ModernUIComponents.DARK_BACKGROUND);
            UIManager.put("TextArea.background", ModernUIComponents.DARK_PANEL);
            UIManager.put("TextArea.foreground", Color.WHITE);
            UIManager.put("ScrollPane.background", ModernUIComponents.DARK_PANEL);
            UIManager.put("ComboBox.background", ModernUIComponents.DARK_PANEL);
            UIManager.put("ComboBox.foreground", Color.WHITE);

        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
    }

    private void initializeComponents() {
        // Board setup with enhanced neon styling
        boardPanel = new NeonPanel(ModernUIComponents.DARK_BACKGROUND, true);
        boardPanel.setLayout(new GridLayout(8, 8, 2, 2)); // Increased spacing for glow effect
        boardPanel.setBorderColor(ModernUIComponents.NEON_CYAN);
        boardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUIComponents.NEON_CYAN, 3),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // Create chess squares with enhanced futuristic design
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                NeonSquareButton square = new NeonSquareButton();

                // Set base color with enhanced contrast
                boolean isLight = (row + col) % 2 == 0;
                Color baseColor = isLight ? new Color(60, 60, 80) : // Lighter dark blue
                        new Color(25, 25, 45); // Darker blue
                square.setBaseColor(baseColor);

                // Add futuristic border effect
                square.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(ModernUIComponents.DARK_BORDER, 1),
                        BorderFactory.createEmptyBorder(2, 2, 2, 2)));

                // Add hover effect
                square.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseEntered(java.awt.event.MouseEvent evt) {
                        if (!game.isGameOver() && !aiThinking) {
                            square.setBorder(BorderFactory.createLineBorder(ModernUIComponents.NEON_CYAN, 2));
                        }
                    }

                    @Override
                    public void mouseExited(java.awt.event.MouseEvent evt) {
                        square.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(ModernUIComponents.DARK_BORDER, 1),
                                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
                    }
                });

                // Add click handler
                final int finalRow = row;
                final int finalCol = col;
                square.addActionListener(e -> handleSquareClick(new Position(finalRow, finalCol)));

                squares[row][col] = square;
                boardPanel.add(square);
            }
        }

        // Enhanced status label with pulsing effect
        statusLabel = new NeonLabel("Vez: Brancas", ModernUIComponents.NEON_CYAN);
        statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 20f));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Enhanced history area with futuristic styling
        historyArea = new JTextArea(20, 25);
        historyArea.setEditable(false);
        historyArea.setBackground(ModernUIComponents.DARK_PANEL);
        historyArea.setForeground(ModernUIComponents.NEON_GREEN);
        historyArea.setFont(new Font("Courier New", Font.BOLD, 11));
        historyArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ModernUIComponents.NEON_GREEN, 2),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        historyScroll = new JScrollPane(historyArea);
        historyScroll.setBackground(ModernUIComponents.DARK_PANEL);
        historyScroll.getViewport().setBackground(ModernUIComponents.DARK_PANEL);
        historyScroll.setBorder(BorderFactory.createLineBorder(ModernUIComponents.NEON_GREEN, 1));

        // Customize scrollbar for futuristic look
        historyScroll.getVerticalScrollBar().setBackground(ModernUIComponents.DARK_SECONDARY);
        historyScroll.getVerticalScrollBar().setForeground(ModernUIComponents.NEON_GREEN);
    }

    private void initializeControls() {
        // New game button
        newGameButton = new NeonButton("Novo Jogo", ModernUIComponents.NEON_GREEN);

        // Undo button
        undoButton = new NeonButton("Desfazer", ModernUIComponents.NEON_ORANGE);
        undoButton.setEnabled(false); // Not implemented yet

        // Enhanced AI difficulty combo with futuristic styling
        String[] difficulties = { "Fácil", "Difícil" };
        difficultyCombo = new JComboBox<>(difficulties);
        difficultyCombo.setBackground(ModernUIComponents.DARK_SECONDARY);
        difficultyCombo.setForeground(ModernUIComponents.NEON_PURPLE);
        difficultyCombo.setBorder(BorderFactory.createLineBorder(ModernUIComponents.NEON_PURPLE, 2));
        difficultyCombo.setFont(difficultyCombo.getFont().deriveFont(Font.BOLD, 12f));

        // Custom renderer for futuristic dropdown look
        difficultyCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);

                if (isSelected) {
                    setBackground(ModernUIComponents.NEON_PURPLE);
                    setForeground(Color.BLACK);
                    setBorder(BorderFactory.createLineBorder(ModernUIComponents.NEON_CYAN, 1));
                } else {
                    setBackground(ModernUIComponents.DARK_SECONDARY);
                    setForeground(ModernUIComponents.NEON_PURPLE);
                    setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                }
                setFont(getFont().deriveFont(Font.BOLD, 11f));
                return this;
            }
        });

        // AI enabled checkbox
        aiEnabledCheck = new JCheckBox("IA Ativada");
        aiEnabledCheck.setBackground(ModernUIComponents.DARK_PANEL);
        aiEnabledCheck.setForeground(Color.WHITE);
        aiEnabledCheck.setSelected(true);

        // AI plays white checkbox
        aiPlaysWhiteCheck = new JCheckBox("IA joga com Brancas");
        aiPlaysWhiteCheck.setBackground(ModernUIComponents.DARK_PANEL);
        aiPlaysWhiteCheck.setForeground(Color.WHITE);
        aiPlaysWhiteCheck.setSelected(false);
    }

    private void layoutComponents() {
        setLayout(new BorderLayout(15, 15));

        // Main content area
        add(boardPanel, BorderLayout.CENTER);

        // Status at bottom
        NeonPanel statusPanel = new NeonPanel(ModernUIComponents.DARK_PANEL);
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        statusPanel.add(statusLabel);
        add(statusPanel, BorderLayout.SOUTH);

        // Right panel with controls and history
        JPanel rightPanel = createRightPanel();
        add(rightPanel, BorderLayout.EAST);

        // Add padding around everything
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JPanel createRightPanel() {
        NeonPanel rightPanel = new NeonPanel(ModernUIComponents.DARK_BACKGROUND);
        rightPanel.setLayout(new BorderLayout(10, 10));
        rightPanel.setPreferredSize(new Dimension(300, 0));

        // Controls panel
        NeonPanel controlsPanel = new NeonPanel(ModernUIComponents.DARK_PANEL, true);
        controlsPanel.setLayout(new GridBagLayout());
        controlsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        controlsPanel.setBorderColor(ModernUIComponents.NEON_PURPLE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;

        // Game controls
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        NeonLabel controlsTitle = new NeonLabel("Controles do Jogo", ModernUIComponents.NEON_PURPLE);
        controlsTitle.setFont(controlsTitle.getFont().deriveFont(Font.BOLD, 16f));
        controlsPanel.add(controlsTitle, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        controlsPanel.add(newGameButton, gbc);
        gbc.gridx = 1;
        controlsPanel.add(undoButton, gbc);

        // AI settings
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        NeonLabel aiTitle = new NeonLabel("Configurações da IA", ModernUIComponents.NEON_CYAN);
        aiTitle.setFont(aiTitle.getFont().deriveFont(Font.BOLD, 14f));
        controlsPanel.add(aiTitle, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        controlsPanel.add(aiEnabledCheck, gbc);
        gbc.gridx = 1;
        controlsPanel.add(aiPlaysWhiteCheck, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        NeonLabel diffLabel = new NeonLabel("Dificuldade:", ModernUIComponents.NEON_CYAN);
        controlsPanel.add(diffLabel, gbc);

        gbc.gridy++;
        controlsPanel.add(difficultyCombo, gbc);

        rightPanel.add(controlsPanel, BorderLayout.NORTH);

        // History panel
        NeonPanel historyPanel = new NeonPanel(ModernUIComponents.DARK_PANEL, true);
        historyPanel.setLayout(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        historyPanel.setBorderColor(ModernUIComponents.NEON_GREEN);

        NeonLabel historyTitle = new NeonLabel("Histórico de Jogadas", ModernUIComponents.NEON_GREEN);
        historyTitle.setFont(historyTitle.getFont().deriveFont(Font.BOLD, 16f));
        historyPanel.add(historyTitle, BorderLayout.NORTH);
        historyPanel.add(historyScroll, BorderLayout.CENTER);

        rightPanel.add(historyPanel, BorderLayout.CENTER);

        return rightPanel;
    }

    private void setupEventHandlers() {
        // New game button
        newGameButton.addActionListener(e -> startNewGame());

        // Difficulty change
        difficultyCombo.addActionListener(e -> {
            String selected = (String) difficultyCombo.getSelectedItem();
            if ("Fácil".equals(selected)) {
                currentAI = AIFactory.createAI(AIFactory.DifficultyLevel.EASY);
            } else {
                currentAI = AIFactory.createAI(AIFactory.DifficultyLevel.HARD);
            }
        });

        // AI enabled change
        aiEnabledCheck.addActionListener(e -> {
            if (aiEnabledCheck.isSelected() && !game.isGameOver()) {
                SwingUtilities.invokeLater(this::maybePerformAIMove);
            }
        });

        // AI color change
        aiPlaysWhiteCheck.addActionListener(e -> {
            if (aiEnabledCheck.isSelected() && !game.isGameOver()) {
                SwingUtilities.invokeLater(this::maybePerformAIMove);
            }
        });
    }

    private void setupKeyBindings() {
        // Escape to clear selection
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearSelection");
        getRootPane().getActionMap().put("clearSelection", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearSelection();
            }
        });

        // Ctrl+N for new game
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "newGame");
        getRootPane().getActionMap().put("newGame", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startNewGame();
            }
        });
    }

    private void handleSquareClick(Position clickedPos) {
        if (game.isGameOver() || aiThinking) {
            return;
        }

        // Check if it's AI's turn
        boolean isAITurn = aiEnabledCheck.isSelected() &&
                (game.whiteToMove() == aiPlaysWhiteCheck.isSelected());
        if (isAITurn) {
            return;
        }

        Piece clickedPiece = game.board().get(clickedPos);

        if (selectedSquare == null) {
            // No square selected - select if it's player's piece
            if (clickedPiece != null && clickedPiece.isWhite() == game.whiteToMove()) {
                selectSquare(clickedPos);
            }
        } else {
            // Square already selected
            if (clickedPos.equals(selectedSquare)) {
                // Clicking same square - deselect
                clearSelection();
            } else if (legalMoves.contains(clickedPos)) {
                // Valid move - execute it
                executeMove(selectedSquare, clickedPos);
            } else if (clickedPiece != null && clickedPiece.isWhite() == game.whiteToMove()) {
                // Clicking another piece of same color - change selection
                selectSquare(clickedPos);
            } else {
                // Invalid move - clear selection
                clearSelection();
            }
        }
    }

    private void selectSquare(Position pos) {
        selectedSquare = pos;
        legalMoves = game.legalMovesFrom(pos);
        refreshBoard();
    }

    private void clearSelection() {
        selectedSquare = null;
        legalMoves.clear();
        refreshBoard();
    }

    private void executeMove(Position from, Position to) {
        Piece movingPiece = game.board().get(from);
        Character promotion = null;

        // Check for pawn promotion
        if (movingPiece instanceof Pawn && game.isPromotion(from, to)) {
            promotion = askForPromotion();
        }

        // Store move for highlighting
        lastMoveFrom = from;
        lastMoveTo = to;

        // Add move animation
        animatePieceMove(from, to);

        // Execute the move
        game.move(from, to, promotion);

        // Clear selection
        clearSelection();

        // Update UI
        refreshBoard();
        updateStatus();
        updateHistory();

        // Check for game end
        if (game.isGameOver()) {
            showGameEndDialog();
        } else {
            // Try AI move
            SwingUtilities.invokeLater(this::maybePerformAIMove);
        }
    }

    private Character askForPromotion() {
        String[] options = { "Rainha", "Torre", "Bispo", "Cavalo" };

        int choice = JOptionPane.showOptionDialog(
                this,
                "Escolha a peça para promoção:",
                "Promoção de Peão",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]);

        return switch (choice) {
            case 1 -> 'R';
            case 2 -> 'B';
            case 3 -> 'N';
            default -> 'Q';
        };
    }

    private void maybePerformAIMove() {
        if (!aiEnabledCheck.isSelected() || game.isGameOver() || aiThinking) {
            return;
        }

        boolean shouldAIMove = game.whiteToMove() == aiPlaysWhiteCheck.isSelected();
        if (!shouldAIMove) {
            return;
        }

        performAIMove();
    }

    private void performAIMove() {
        aiThinking = true;
        statusLabel.setText("IA pensando...");
        statusLabel.setGlowColor(ModernUIComponents.NEON_ORANGE);

        // Start thinking animation
        startAIThinkingAnimation();

        SwingWorker<AIMove, Void> worker = new SwingWorker<AIMove, Void>() {
            @Override
            protected AIMove doInBackground() throws Exception {
                return currentAI.calculateBestMove(game, game.whiteToMove());
            }

            @Override
            protected void done() {
                try {
                    AIMove bestMove = get();

                    if (bestMove != null && !game.isGameOver()) {
                        // Store move for highlighting
                        lastMoveFrom = bestMove.getFrom();
                        lastMoveTo = bestMove.getTo();

                        // Execute AI move
                        game.move(bestMove.getFrom(), bestMove.getTo(), bestMove.getPromotion());

                        // Update UI
                        refreshBoard();
                        updateStatus();
                        updateHistory();

                        // Check for game end
                        if (game.isGameOver()) {
                            showGameEndDialog();
                        }
                    }
                } catch (Exception e) {
                    System.err.println("AI move calculation failed: " + e.getMessage());
                } finally {
                    aiThinking = false;
                    updateStatus();
                }
            }
        };

        worker.execute();
    }

    private void startNewGame() {
        clearSelection();
        lastMoveFrom = null;
        lastMoveTo = null;
        aiThinking = false;

        game.newGame();
        refreshBoard();
        updateStatus();
        updateHistory();

        // Perform AI move if AI plays white
        SwingUtilities.invokeLater(this::maybePerformAIMove);
    }

    private void refreshBoard() {
        // Clear all highlights with smooth animation
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                squares[row][col].clearHighlights();
            }
        }

        // Apply enhanced highlights
        if (selectedSquare != null) {
            squares[selectedSquare.getRow()][selectedSquare.getColumn()].setSquareSelected(true);
        }

        // Enhanced legal move indicators with better visual feedback
        for (Position legalMove : legalMoves) {
            NeonSquareButton square = squares[legalMove.getRow()][legalMove.getColumn()];
            square.setLegalMove(true);
        }

        // Last move highlighting with enhanced glow
        if (lastMoveFrom != null) {
            squares[lastMoveFrom.getRow()][lastMoveFrom.getColumn()].setLastMove(true);
        }

        if (lastMoveTo != null) {
            squares[lastMoveTo.getRow()][lastMoveTo.getColumn()].setLastMove(true);
        }

        // Update piece icons with enhanced styling
        int iconSize = computeIconSize();
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Position pos = new Position(row, col);
                Piece piece = game.board().get(pos);
                NeonSquareButton square = squares[row][col];

                if (piece != null) {
                    // Try to get piece image first
                    ImageIcon icon = ImageUtil.getPieceIcon(piece.isWhite(), piece.getSymbol().charAt(0), iconSize);
                    if (icon != null) {
                        square.setIcon(icon);
                        square.setText("");
                        square.setForeground(Color.WHITE);
                    } else {
                        // Enhanced Unicode symbols with neon colors
                        square.setIcon(null);
                        square.setText(getUnicodeSymbol(piece));
                        Color pieceColor = piece.isWhite() ? ModernUIComponents.NEON_CYAN
                                : ModernUIComponents.NEON_ORANGE;
                        square.setForeground(pieceColor);
                        square.setFont(square.getFont().deriveFont(Font.BOLD, Math.max(iconSize * 0.7f, 16f)));
                    }
                } else {
                    square.setIcon(null);
                    square.setText("");
                }
            }
        }

        // Add subtle board animation for dramatic effect
        if (lastMoveFrom != null || lastMoveTo != null) {
            addBoardGlowEffect();
        }
    }

    /**
     * Adds a futuristic glow effect to the board after moves
     */
    private void addBoardGlowEffect() {
        Timer glowTimer = new Timer(80, new ActionListener() {
            private int glowStrength = 0;
            private boolean increasing = true;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (increasing) {
                    glowStrength += 8;
                    if (glowStrength >= 40)
                        increasing = false;
                } else {
                    glowStrength -= 8;
                    if (glowStrength <= 0) {
                        ((Timer) e.getSource()).stop();
                        boardPanel.setBorderColor(ModernUIComponents.NEON_CYAN);
                        return;
                    }
                }

                Color glowColor = new Color(
                        Math.min(255, ModernUIComponents.NEON_CYAN.getRed() + glowStrength),
                        Math.min(255, ModernUIComponents.NEON_CYAN.getGreen() + glowStrength),
                        Math.min(255, ModernUIComponents.NEON_CYAN.getBlue() + glowStrength));
                boardPanel.setBorderColor(glowColor);
            }
        });
        glowTimer.start();
    }

    /**
     * Adds a futuristic startup animation to the board
     */
    private void animateStartup() {
        // Sequentially light up squares in a wave pattern
        Timer startupTimer = new Timer(50, new ActionListener() {
            private int wave = 0;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (wave >= 15) {
                    ((Timer) e.getSource()).stop();
                    return;
                }

                // Light up squares in diagonal waves
                for (int row = 0; row < 8; row++) {
                    for (int col = 0; col < 8; col++) {
                        if (row + col == wave) {
                            NeonSquareButton square = squares[row][col];

                            // Brief neon flash
                            Timer flashTimer = new Timer(200, evt -> {
                                square.setBorder(BorderFactory.createLineBorder(ModernUIComponents.NEON_CYAN, 3));
                                Timer restoreTimer = new Timer(300, restoreEvt -> {
                                    square.setBorder(BorderFactory.createCompoundBorder(
                                            BorderFactory.createLineBorder(ModernUIComponents.DARK_BORDER, 1),
                                            BorderFactory.createEmptyBorder(2, 2, 2, 2)));
                                });
                                restoreTimer.setRepeats(false);
                                restoreTimer.start();
                            });
                            flashTimer.setRepeats(false);
                            flashTimer.start();
                        }
                    }
                }
                wave++;
            }
        });
        startupTimer.start();
    }

    /**
     * Creates a pulsing status indicator for AI thinking
     */
    private void startAIThinkingAnimation() {
        Timer pulseTimer = new Timer(800, new ActionListener() {
            private boolean bright = true;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (!aiThinking) {
                    ((Timer) e.getSource()).stop();
                    return;
                }

                Color pulseColor = bright ? ModernUIComponents.NEON_ORANGE
                        : new Color(ModernUIComponents.NEON_ORANGE.getRed(),
                                ModernUIComponents.NEON_ORANGE.getGreen(),
                                ModernUIComponents.NEON_ORANGE.getBlue(), 100);

                statusLabel.setGlowColor(pulseColor);
                bright = !bright;
            }
        });
        pulseTimer.start();
    }

    /**
     * Animates piece movement with a trail effect
     */
    private void animatePieceMove(Position from, Position to) {
        NeonSquareButton fromSquare = squares[from.getRow()][from.getColumn()];
        NeonSquareButton toSquare = squares[to.getRow()][to.getColumn()];

        // Create a brief trail effect
        Timer trailTimer = new Timer(100, new ActionListener() {
            private int step = 0;
            private final int maxSteps = 5;

            @Override
            public void actionPerformed(ActionEvent e) {
                if (step >= maxSteps) {
                    ((Timer) e.getSource()).stop();
                    return;
                }

                // Calculate intermediate positions for trail effect
                int rowDiff = to.getRow() - from.getRow();
                int colDiff = to.getColumn() - from.getColumn();

                double progress = (double) step / maxSteps;
                int currentRow = from.getRow() + (int) (rowDiff * progress);
                int currentCol = from.getColumn() + (int) (colDiff * progress);

                if (currentRow >= 0 && currentRow < 8 && currentCol >= 0 && currentCol < 8) {
                    NeonSquareButton currentSquare = squares[currentRow][currentCol];
                    currentSquare.setBorder(BorderFactory.createLineBorder(ModernUIComponents.NEON_ORANGE, 2));

                    // Fade out after short delay
                    Timer fadeTimer = new Timer(200, fadeEvt -> {
                        currentSquare.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(ModernUIComponents.DARK_BORDER, 1),
                                BorderFactory.createEmptyBorder(2, 2, 2, 2)));
                    });
                    fadeTimer.setRepeats(false);
                    fadeTimer.start();
                }

                step++;
            }
        });
        trailTimer.start();
    }

    private int computeIconSize() {
        if (squares[0][0].getWidth() <= 1) {
            return 48; // Default size
        }
        int size = Math.min(squares[0][0].getWidth(), squares[0][0].getHeight());
        return Math.max(32, size - 10);
    }

    private String getUnicodeSymbol(Piece piece) {
        String symbol = piece.getSymbol();
        boolean isWhite = piece.isWhite();

        return switch (symbol) {
            case "K" -> isWhite ? "♔" : "♚";
            case "Q" -> isWhite ? "♕" : "♛";
            case "R" -> isWhite ? "♖" : "♜";
            case "B" -> isWhite ? "♗" : "♝";
            case "N" -> isWhite ? "♘" : "♞";
            case "P" -> isWhite ? "♙" : "♟";
            default -> "";
        };
    }

    private void updateStatus() {
        if (aiThinking) {
            statusLabel.setText("IA pensando...");
            statusLabel.setGlowColor(ModernUIComponents.NEON_ORANGE);
            return;
        }

        String currentPlayer = game.whiteToMove() ? "Brancas" : "Pretas";
        String status = "Vez: " + currentPlayer;

        if (game.isGameOver()) {
            if (game.inCheck(game.whiteToMove())) {
                status = "Xeque-mate! " + (game.whiteToMove() ? "Pretas" : "Brancas") + " vencem!";
                statusLabel.setGlowColor(ModernUIComponents.NEON_PINK);
            } else {
                status = "Empate por afogamento!";
                statusLabel.setGlowColor(ModernUIComponents.NEON_PURPLE);
            }
        } else if (game.inCheck(game.whiteToMove())) {
            status += " - XEQUE!";
            statusLabel.setGlowColor(ModernUIComponents.NEON_PINK);
        } else {
            statusLabel.setGlowColor(ModernUIComponents.NEON_CYAN);
        }

        statusLabel.setText(status);
    }

    private void updateHistory() {
        StringBuilder sb = new StringBuilder();
        List<String> history = game.history();

        for (int i = 0; i < history.size(); i++) {
            if (i % 2 == 0) {
                sb.append(String.format("%d. ", (i / 2) + 1));
            }

            sb.append(history.get(i));

            if (i % 2 == 0) {
                sb.append(" ");
            } else {
                sb.append("\n");
            }
        }

        historyArea.setText(sb.toString());
        historyArea.setCaretPosition(historyArea.getDocument().getLength());
    }

    private void showGameEndDialog() {
        String message;
        String title;

        if (game.inCheck(game.whiteToMove())) {
            String winner = game.whiteToMove() ? "Pretas" : "Brancas";
            message = "Xeque-mate!\n" + winner + " vencem!";
            title = "Vitória!";
        } else {
            message = "Empate por afogamento!\nNenhum dos jogadores pode se mover.";
            title = "Empate!";
        }

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                new ModernChessGUI();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(
                        null,
                        "Erro ao inicializar o jogo: " + e.getMessage(),
                        "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
