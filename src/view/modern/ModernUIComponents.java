package view.modern;

import java.awt.*;
import javax.swing.*;

/**
 * Modern UI components with futuristic neon styling.
 * Provides custom-styled buttons and panels with glowing effects.
 */
public class ModernUIComponents {

    // Neon color palette
    public static final Color NEON_CYAN = new Color(0, 255, 255);
    public static final Color NEON_PURPLE = new Color(147, 0, 211);
    public static final Color NEON_GREEN = new Color(50, 205, 50);
    public static final Color NEON_PINK = new Color(255, 20, 147);
    public static final Color NEON_ORANGE = new Color(255, 165, 0);

    // Dark theme colors
    public static final Color DARK_BACKGROUND = new Color(15, 15, 23);
    public static final Color DARK_PANEL = new Color(25, 25, 35);
    public static final Color DARK_SECONDARY = new Color(35, 35, 45);
    public static final Color DARK_BORDER = new Color(45, 45, 55);

    // Board colors with neon glow
    public static final Color LIGHT_SQUARE = new Color(45, 45, 60);
    public static final Color DARK_SQUARE = new Color(25, 25, 35);
    public static final Color SELECTED_GLOW = new Color(0, 255, 255, 150);
    public static final Color LEGAL_MOVE_GLOW = new Color(50, 205, 50, 120);
    public static final Color LAST_MOVE_GLOW = new Color(255, 165, 0, 140);

    public static class NeonButton extends JButton {
        private Color glowColor;
        private boolean glowing = false;

        public NeonButton(String text) {
            super(text);
            this.glowColor = NEON_CYAN;
            setupNeonStyle();
        }

        public NeonButton(String text, Color glowColor) {
            super(text);
            this.glowColor = glowColor;
            setupNeonStyle();
        }

        private void setupNeonStyle() {
            setForeground(Color.WHITE);
            setBackground(DARK_PANEL);
            setBorder(BorderFactory.createLineBorder(glowColor, 1));
            setFocusPainted(false);
            setFont(getFont().deriveFont(Font.BOLD, 12f));

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    glowing = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    glowing = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Background
            g2d.setColor(getBackground());
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);

            // Glow effect when hovering
            if (glowing) {
                g2d.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 30));
                g2d.fillRoundRect(-2, -2, getWidth() + 4, getHeight() + 4, 12, 12);
            }

            // Border
            g2d.setColor(glowColor);
            g2d.setStroke(new BasicStroke(glowing ? 2f : 1f));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);

            g2d.dispose();

            super.paintComponent(g);
        }

        public void setGlowColor(Color glowColor) {
            this.glowColor = glowColor;
            setBorder(BorderFactory.createLineBorder(glowColor, 1));
            repaint();
        }
    }

    public static class NeonPanel extends JPanel {
        private Color borderColor;
        private boolean hasBorder;

        public NeonPanel() {
            this(DARK_PANEL, false);
        }

        public NeonPanel(Color backgroundColor) {
            this(backgroundColor, false);
        }

        public NeonPanel(Color backgroundColor, boolean hasBorder) {
            this.hasBorder = hasBorder;
            this.borderColor = NEON_CYAN;
            setBackground(backgroundColor);
            setOpaque(true);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            if (hasBorder) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(borderColor);
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 10, 10);
                g2d.dispose();
            }
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        public void setHasBorder(boolean hasBorder) {
            this.hasBorder = hasBorder;
            repaint();
        }
    }

    public static class NeonSquareButton extends JButton {
        private Color baseColor;
        private boolean isSelected = false;
        private boolean isLegalMove = false;
        private boolean isLastMove = false;

        public NeonSquareButton() {
            setupSquareStyle();
        }

        private void setupSquareStyle() {
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setMargin(new Insets(0, 0, 0, 0));
            setFont(getFont().deriveFont(Font.BOLD, 20f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Base square color
            g2d.setColor(baseColor);
            g2d.fillRect(0, 0, getWidth(), getHeight());

            // Glow effects
            if (isSelected) {
                drawGlow(g2d, SELECTED_GLOW, 8);
            } else if (isLastMove) {
                drawGlow(g2d, LAST_MOVE_GLOW, 6);
            } else if (isLegalMove) {
                drawGlow(g2d, LEGAL_MOVE_GLOW, 4);
            }

            g2d.dispose();
            super.paintComponent(g);
        }

        private void drawGlow(Graphics2D g2d, Color glowColor, int intensity) {
            int steps = intensity;
            for (int i = 0; i < steps; i++) {
                float alpha = (float) (glowColor.getAlpha() * (steps - i)) / (steps * 255f);
                Color currentGlow = new Color(
                        glowColor.getRed() / 255f,
                        glowColor.getGreen() / 255f,
                        glowColor.getBlue() / 255f,
                        alpha);
                g2d.setColor(currentGlow);
                g2d.setStroke(new BasicStroke(i + 1));
                g2d.drawRect(-i, -i, getWidth() + 2 * i, getHeight() + 2 * i);
            }
        }

        public void setBaseColor(Color baseColor) {
            this.baseColor = baseColor;
            repaint();
        }

        public void setSquareSelected(boolean selected) {
            this.isSelected = selected;
            repaint();
        }

        public void setLegalMove(boolean legalMove) {
            this.isLegalMove = legalMove;
            repaint();
        }

        public void setLastMove(boolean lastMove) {
            this.isLastMove = lastMove;
            repaint();
        }

        public void clearHighlights() {
            isSelected = false;
            isLegalMove = false;
            isLastMove = false;
            repaint();
        }
    }

    public static class NeonLabel extends JLabel {
        private Color glowColor;

        public NeonLabel(String text) {
            this(text, NEON_CYAN);
        }

        public NeonLabel(String text, Color glowColor) {
            super(text);
            this.glowColor = glowColor;
            setupNeonStyle();
        }

        private void setupNeonStyle() {
            setForeground(Color.WHITE);
            setFont(getFont().deriveFont(Font.BOLD, 14f));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            // Draw text with slight glow effect
            g2d.setColor(new Color(glowColor.getRed(), glowColor.getGreen(), glowColor.getBlue(), 100));
            g2d.drawString(getText(), 1, getBaseline(getWidth(), getHeight()) + 1);
            g2d.drawString(getText(), -1, getBaseline(getWidth(), getHeight()) - 1);

            g2d.setColor(getForeground());
            g2d.drawString(getText(), 0, getBaseline(getWidth(), getHeight()));

            g2d.dispose();
        }

        public void setGlowColor(Color glowColor) {
            this.glowColor = glowColor;
            repaint();
        }
    }
}
