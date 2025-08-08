import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferStrategy;
import java.io.*;

public class ConwaysLife extends JFrame implements Runnable, MouseListener, MouseMotionListener {
    private BufferStrategy strategy;
    private Graphics offscreenBuffer;
    private boolean[][][] tiles = new boolean[40][40][2];
    public int x, y;
    public int aliveNeighbours;
    private GameState gameState;
    private Controls controls;
    public int[][] fileGrid = new int[40][40];

    public ConwaysLife() {
        controls = new Controls(this);
        controls.setVisible(true);

        this.setGameState(GameState.NOT_PLAYING);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        Dimension ss = java.awt.Toolkit.getDefaultToolkit().getScreenSize();
        x = ss.width/2 - 400;
        y = ss.height/2 - 400;
        setBounds(x, y, 800, 800);
        setVisible(true);
        this.setTitle("Conway's Game of Life");

        createBufferStrategy(2);
        strategy = getBufferStrategy();
        offscreenBuffer = strategy.getDrawGraphics();
        addMouseListener(this);
        addMouseMotionListener(this);

        // set all the tiles to dead
        for (x = 0; x < 40; x++) {
            for (y = 0; y < 40; y++) {
                tiles[x][y][0] = false;
            }
        }

        Thread t = new Thread(this);
        t.start();
    }

    // method to randomise 100 tiles to make alive
    public void randomTiles() {
        // clear the window first
        for (int x = 0; x < 40; x++) {
            for (int y = 0; y < 40; y++) {
                tiles[x][y][0] = false;
                tiles[x][y][1] = false;
            }
        }

        for (int i = 0; i <= 100; i++) {
            int xPaint = (int) (Math.random() * 40);
            int yPaint = (int) (Math.random() * 40);
            tiles[xPaint][yPaint][1] = true;
        }
    }

    // Thread's entry point
    public void run() {
        while (true) {
            try {
                if(gameState == GameState.PLAYING) {
                    checkNeighbours();
                }
                repaint();
                Thread.sleep(150);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void saveGame(){
        // set the fileGrid array to the next state for saving
        for (int y = 0; y < 40; y++) {
            for (int x = 0; x < 40; x++) {
                if (tiles[x][y][1]) {
                    fileGrid[x][y] = 1;
                }else{
                    fileGrid[x][y] = 0;
                }
            }
        }
        writeToFile(fileGrid);
    }


    public void writeToFile(int[][] grid) {
        String filename = "gameOfLife.txt";
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
            for (int y = 0; y < 40; y++) {
                for (int x = 0; x < 40; x++) {
                    writer.write(grid[x][y] + "");
                }
                writer.write("\n");
            }
            writer.close();
        }
        catch (IOException e) {}
    }


    public void readFromFile() {
        String filename = "gameOfLife.txt";
        String line;

        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));

            for (int y = 0; y < 40; y++) {
                line = reader.readLine();

                for (int x = 0; x < 40; x++) {
                    if(line.charAt(x) == '1'){
                        fileGrid[x][y] = 1;
                    }else if(line.charAt(x) == '0'){
                        fileGrid[x][y] = 0;}
                }
            }

            reader.close();
        } catch (IOException e) {}
    }



    public void loadGame() {
        readFromFile();

        // clear the grid first
        for (int x = 0; x < 40; x++) {
            for (int y = 0; y < 40; y++) {
                tiles[x][y][0] = false;
                tiles[x][y][1] = false;
            }
        }

        // get the array from the file and set the next state to this
        for (int y = 0; y < 40; y++) {
            for (int x = 0; x < 40; x++) {
                tiles[x][y][1] = (fileGrid[x][y] == 1);

            }
        }
    }

    // method to check the neighbours of every tile
    public void checkNeighbours() {
        if(gameState == GameState.PLAYING) {
            for (int x = 0; x < 40; x++) {
                for (int y = 0; y < 40; y++) {
                    aliveNeighbours = 0;

                    // count the live neighbors of cell [x][y][0]
                    for (int xx = -1; xx <= 1; xx++) {
                        for (int yy = -1; yy <= 1; yy++) {
                            if (xx != 0 || yy != 0) {
                                int nx = x + xx;
                                int ny = y + yy;

                                // wrap around if it goes off the window
                                if (nx == 40) nx = 0;
                                if (nx == -1) nx = 39;
                                if (ny == 40) ny = 0;
                                if (ny == -1) ny = 39;

                                // count the amount of neighbours that are alive
                                if (tiles[nx][ny][0]) {
                                    aliveNeighbours++;
                                }
                            }
                        }
                    }

                    // changes the tiles state depending on the amount of live neighbours
                    if (tiles[x][y][0] && aliveNeighbours < 2) {
                        tiles[x][y][1] = false;
                    } else if (tiles[x][y][0] && (aliveNeighbours == 2 || aliveNeighbours == 3)) {
                        tiles[x][y][1] = true;
                    } else if (tiles[x][y][0] && aliveNeighbours > 3) {
                        tiles[x][y][1] = false;
                    } else if (!tiles[x][y][0] && aliveNeighbours == 3) {
                        tiles[x][y][1] = true;
                    }
                }
            }
            for (int x = 0; x < 40; x++) {
                for (int y = 0; y < 40; y++) {
                    tiles[x][y][0] = tiles[x][y][1]; // change to the next state
                }
            }
        }
    }


    public void paint(Graphics g) {
        super.paint(g);
        if (strategy == null) {
            return;
        }
        g = offscreenBuffer;

        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 800, 800);

        // draw the alive tiles white
        g.setColor(Color.WHITE);
        for (int x = 0; x < 40; x++) {
            for (int y = 0; y < 40; y++) {
                if (tiles[x][y][1]) {
                    g.fillRect(x * 20, y * 20, 20, 20);
                }
            }
        }
        strategy.show();
    }

    // start the game
    public void startGame() {
        this.setGameState(GameState.PLAYING);
        for (int x = 0; x < 40; x++) {
            for (int y = 0; y < 40; y++) {
                tiles[x][y][0] = false; // clear the grid to start
            }
        }
        repaint();
    }

    private void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        int x = e.getX() / 20;
        int y = e.getY() / 20;

        // change the state of the tile if it gets clicked on
        tiles[x][y][1] = !tiles[x][y][0];
        tiles[x][y][0] = !tiles[x][y][0];
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        int x = e.getX() / 20;
        int y = e.getY() / 20;

        // change the state of the tile if it gets clicked on
        tiles[x][y][1] = !tiles[x][y][0];
        tiles[x][y][0] = !tiles[x][y][0];
    }

    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}
    public void mouseClicked(MouseEvent e) {}
    public void mouseMoved(MouseEvent e) {}

    // enum for different game states
    public enum GameState {
        PLAYING,
        NOT_PLAYING
    }

    public static void main(String[] args) {
        new ConwaysLife();
    }
}