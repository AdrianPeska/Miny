import fri.shapesge.Square;
import fri.shapesge.TextBlock;
import fri.shapesge.FontStyle;

public class Tile {
    public static final int TILE_SIZE = 32;

    private Square tile;
    private TextBlock tileText;
    private String text;

    private boolean isMine;
    private TileState state;
    private int surroundingMines;

    public Tile(int[] offset) {
        this.tile = new Square(offset[0], offset[1]);
        this.tile.changeSize(TILE_SIZE);
        this.tile.changeColor("blue");
        this.tile.makeVisible();

        this.tileText = new TextBlock("*", offset[0] + 10, offset[1] + 24);
        this.tileText.changeFont("Monospaced", FontStyle.BOLD, 20);
        this.state = TileState.HIDDEN;
    }

    public void resetTile() {
        this.state = TileState.HIDDEN;
        this.isMine = false;
        this.tileText.makeInvisible();
        this.tile.changeColor("blue");
    }

    public void setMine() {
        this.isMine = true;
        this.text = "*";
        this.tileText.changeText(this.text);
    }

    public boolean isTileMine() {
        return this.isMine;
    }

    public TileState getState() {
        return this.state;
    }

    public int getSurroundingMines() {
        return this.surroundingMines;
    }

    public void setSurroundingMines(int count) {
        this.surroundingMines = count;
        this.text = Integer.toString(count);
        this.tileText.changeText(this.text);
    }

    public void show() {
        this.state = TileState.SHOWN;

        this.tile.changeColor(this.isMine ? "red" : "yellow");
        this.tileText.changeColor("black");
        this.tileText.makeVisible();
    }

    public void setFlag() {
        this.state = TileState.FLAGGED;
        this.tile.changeColor("green");

        this.tileText.changeText("⛳");
        this.tileText.changeColor("red");
        this.tileText.makeVisible();
    }

    public void removeFlag() {
        this.state = TileState.HIDDEN;
        this.tile.changeColor("blue");

        this.tileText.changeText(this.text);
        this.tileText.changeColor("black");
        this.tileText.makeInvisible();
    }
}
