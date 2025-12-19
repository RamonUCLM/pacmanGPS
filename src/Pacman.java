import java.awt.*;
import java.awt.event.*;

public class Pacman {
    private int x, y;
    private Direction direction = Direction.LEFT;
    private int score = 0;

    public Pacman(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void draw(Graphics g) {
        g.setColor(Color.YELLOW);
        g.fillArc(x, y, 20, 20, direction.getAngle(), 300);
    }

    // Ahora move recibe el mapa para detectar muros y comer puntos
    public void move(int[][] map, int tileSize) {
        int step = 4;
        int dx = 0, dy = 0;
        switch (direction) {
            case LEFT: dx = -step; break;
            case RIGHT: dx = step; break;
            case UP: dy = -step; break;
            case DOWN: dy = step; break;
        }

        int nextX = x + dx;
        int nextY = y + dy;

        int cols = map[0].length;
        int rows = map.length;

        // calcular la celda a la que se movería la esquina superior izquierda
        int col = nextX / tileSize;
        int row = nextY / tileSize;

        // asegurar índices válidos
        if (col < 0) col = 0;
        if (col >= cols) col = cols - 1;
        if (row < 0) row = 0;
        if (row >= rows) row = rows - 1;

        // comprobar bloqueo por muro: si la celda destino es muro (1) no avanzamos
        if (map[row][col] != 1) {
            x = nextX;
            y = nextY;
        }

        // después de mover, comprobar si la celda actual tiene punto (2)
        int curCol = x / tileSize;
        int curRow = y / tileSize;
        if (curRow >= 0 && curRow < rows && curCol >= 0 && curCol < cols) {
            if (map[curRow][curCol] == 2) {
                map[curRow][curCol] = 0; // comer el punto
                score += 10; // sumar puntos (ajustable)
            }
        }
    }

    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT: direction = Direction.LEFT; break;
            case KeyEvent.VK_RIGHT: direction = Direction.RIGHT; break;
            case KeyEvent.VK_UP: direction = Direction.UP; break;
            case KeyEvent.VK_DOWN: direction = Direction.DOWN; break;
        }
    }

    public int getScore() {
        return score;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
