import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Board extends JPanel implements ActionListener {
    private Timer timer;
    private Pacman pacman;
    private Ghost[] ghosts;

    private final int tileSize = 20;
    private final int cols = 20;
    private final int rows = 21;

    private int[][] map;             // mapa actual (0 = vacío, 1 = muro, 2 = punto)
    private int[][][] levels;        // varios niveles
    private int currentLevel = 0;

    public Board() {
        setFocusable(true);
        setBackground(Color.BLACK);

        initLevels();
        loadLevel(0);

        pacman = new Pacman(9 * tileSize, 15 * tileSize); // posición inicial en tile (9,15)
        ghosts = new Ghost[] {
            new Ghost(9 * tileSize, 9 * tileSize, Color.RED),
            new Ghost(3 * tileSize, 3 * tileSize, Color.PINK),
            new Ghost(15 * tileSize, 3 * tileSize, Color.CYAN)
        };

        timer = new Timer(40, this);
        timer.start();
        addKeyListener(new PacmanKeyAdapter());
    }

    private void initLevels() {
        levels = new int[3][rows][cols];

        // Nivel base: borde con muros y puntos en el resto
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) {
                    levels[0][r][c] = 1; // muro frontera
                } else {
                    levels[0][r][c] = 2; // punto
                }
            }
        }
        // Añadir algunos muros internos simples (nivel 1)
        for (int c = 3; c <= 16; c++) {
            levels[0][5][c] = 1;
            levels[0][15][c] = 1;
        }
        for (int r = 7; r <= 13; r++) {
            levels[0][r][6] = 1;
            levels[0][r][13] = 1;
        }

        // Nivel 2: más laberinto
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) {
                    levels[1][r][c] = 1;
                } else {
                    levels[1][r][c] = 2;
                }
            }
        }
        // Muros en patrón de cruz
        for (int c = 2; c <= 17; c++) {
            levels[1][10][c] = 1;
        }
        for (int r = 2; r <= 18; r++) {
            levels[1][r][10] = 1;
        }
        // huecos en la cruz para paso
        levels[1][10][5] = 2;
        levels[1][10][14] = 2;
        levels[1][6][10] = 2;
        levels[1][14][10] = 2;

        // Nivel 3: corredores y habitaciones
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) {
                    levels[2][r][c] = 1;
                } else {
                    levels[2][r][c] = 2;
                }
            }
        }
        // Habitaciones
        for (int r = 2; r <= 6; r++) {
            for (int c = 2; c <= 8; c++) {
                levels[2][r][c] = 1;
            }
        }
        for (int r = 2; r <= 6; r++) {
            for (int c = 11; c <= 17; c++) {
                levels[2][r][c] = 1;
            }
        }
        for (int r = 13; r <= 17; r++) {
            for (int c = 2; c <= 8; c++) {
                levels[2][r][c] = 1;
            }
        }
        for (int r = 13; r <= 17; r++) {
            for (int c = 11; c <= 17; c++) {
                levels[2][r][c] = 1;
            }
        }
        // Abrir pasillos entre habitaciones
        levels[2][4][9] = 2;
        levels[2][4][10] = 2;
        levels[2][16][9] = 2;
        levels[2][16][10] = 2;
    }

    private void loadLevel(int idx) {
        currentLevel = idx % levels.length;
        // clonar el nivel a map para poder modificar (comer puntos)
        map = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            System.arraycopy(levels[currentLevel][r], 0, map[r], 0, cols);
        }
        // posición inicial de Pacman (no reinicia la puntuación)
        if (pacman != null) {
            pacman.setPosition(9 * tileSize, 15 * tileSize);
        }
        // reposicionar fantasmas si lo deseas
        if (ghosts != null && ghosts.length >= 3) {
            ghosts[0].setPosition(9 * tileSize, 9 * tileSize);
            ghosts[1].setPosition(3 * tileSize, 3 * tileSize);
            ghosts[2].setPosition(15 * tileSize, 3 * tileSize);
        }
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        drawBoard(g);
        pacman.draw(g);
        for (Ghost ghost : ghosts) {
            ghost.draw(g);
        }
    }

    private void drawBoard(Graphics g) {
        // dibujar muros y puntos
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int val = map[r][c];
                int px = c * tileSize;
                int py = r * tileSize;
                if (val == 1) { // muro
                    g.setColor(Color.BLUE);
                    g.fillRect(px, py, tileSize, tileSize);
                } else if (val == 2) { // punto
                    g.setColor(Color.YELLOW);
                    int d = 6;
                    g.fillOval(px + (tileSize - d) / 2, py + (tileSize - d) / 2, d, d);
                } else {
                    // vacío: opcional dibujar fondo de pasillo
                    g.setColor(Color.BLACK);
                    g.fillRect(px, py, tileSize, tileSize);
                }
            }
        }

        g.setColor(Color.WHITE);
        g.drawString("Score: " + pacman.getScore(), 10, rows * tileSize + 15);
        g.drawString("Level: " + (currentLevel + 1), 100, rows * tileSize + 15);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // mover con comprobación de muros y comer puntos
        pacman.move(map, tileSize);

        // Los fantasmas en este repositorio tenían move() sin mapa; los dejamos igual
        for (Ghost ghost : ghosts) {
            ghost.move();
        }

        // comprobar colisión Pacman-fantasma (simple)
        for (Ghost ghost : ghosts) {
            if (Math.abs(pacman.getX() - ghost.getX()) < tileSize && Math.abs(pacman.getY() - ghost.getY()) < tileSize) {
                // reiniciar nivel actual en colisión simple
                pacman.setPosition(9 * tileSize, 15 * tileSize);
            }
        }

        // si no quedan puntos, pasar al siguiente nivel
        if (countDots() == 0) {
            loadLevel((currentLevel + 1) % levels.length);
        }

        repaint();
    }

    private int countDots() {
        int count = 0;
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (map[r][c] == 2) count++;
            }
        }
        return count;
    }

    private class PacmanKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            pacman.keyPressed(e);
        }
    }
}
