import javax.imageio.ImageIO;
import java.awt.*;
import java.io.File;
import java.io.IOException;

public class LetterOnDisplay {
    Image Letter;
    int X;
    int Y;
    public LetterOnDisplay(String c, int x, int y) {
        X = x;
        Y = y;
        try {
            if (c.equals(".")) {
                Letter = ImageIO.read(new File("src/assets/font/dot.png"));
            } else if (c.equals("?")) {
                Letter = ImageIO.read(new File("src/assets/font/question.png"));
            } else {
                Letter = ImageIO.read(new File("src/assets/font/"+c+".png"));
            }

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
