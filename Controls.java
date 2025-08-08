import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

// class for the second window
class Controls extends JFrame {
    private ConwaysLife game;

    public Controls(ConwaysLife mainGame) {
        this.game = mainGame;
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(50, 100, 150, 250);

        // create the start button
        JButton startButton = new JButton("Start");
        startButton.setBounds(25, 10, 100, 40);
        startButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                game.startGame();  // start the game if it gets clicked
            }
        });
        add(startButton);

        // create the randomize button
        JButton randomizeButton = new JButton("Randomize");
        randomizeButton.setBounds(25, 60, 100, 40);
        randomizeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                game.randomTiles();  // randomize the grid if it gets pressed
            }
        });
        add(randomizeButton);

        // create the load button
        JButton loadButton = new JButton("Load");
        loadButton.setBounds(25, 110, 100, 40);
        loadButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                game.loadGame();
                System.out.println("Game loaded");
            }
        });
        add(loadButton);


        // create the save button
        JButton saveButton = new JButton("Save");
        saveButton.setBounds(25, 160, 100, 40);
        saveButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                game.saveGame();
                System.out.println("Game saved");
            }
        });
        add(saveButton);


        setVisible(true);
    }
}
