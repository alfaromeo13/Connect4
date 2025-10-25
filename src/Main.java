import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        Connect4JFrame frame = new Connect4JFrame();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        //For testing my algorithms as asked.
        frame.TEST_CASES();
    }
}