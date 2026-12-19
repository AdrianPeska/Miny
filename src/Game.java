import fri.shapesge.TextBlock;
import fri.shapesge.FontStyle;
import fri.shapesge.Rectangle;

/*
    @author Adrián Peška
*/
public class Game {
    public static final int[] TILE_OFFSET = new int[]{125, 65};
    private Tile[][] tiles;
    private GameState state;

    private TextBlock[] message;
    private Rectangle messageBackground;

    private TextBlock mineCounter;
    private TextBlock gameTimer;

    private int mineCount;
    private int realMineCount;
    private int tick;

    public Game(int gridSize) {
        this.tiles = new Tile[gridSize][gridSize];

        int[] offset = new int[2];
        for (int i = 0; i < gridSize; i++) {
            offset[0] = i * (Tile.TILE_SIZE + 1) + TILE_OFFSET[0];
            for (int j = 0; j < gridSize; j++) {
                offset[1] = j * (Tile.TILE_SIZE + 1) + TILE_OFFSET[1];
                this.tiles[i][j] = new Tile(offset);
            }
        }

        this.messageBackground = new Rectangle(TILE_OFFSET[0] + 10, TILE_OFFSET[1] + 210);
        this.messageBackground.changeSize(500, 100);
        this.messageBackground.changeColor("black");

        this.message = new TextBlock[]{
            new TextBlock("", TILE_OFFSET[0] + 130, TILE_OFFSET[1] + 250),
            new TextBlock("press Space/Enter to start again", TILE_OFFSET[0] + 20, TILE_OFFSET[1] + 300)
        };

        this.message[0].changeColor("white");
        this.message[0].changeFont("Monospaced", FontStyle.BOLD, 50);
        this.message[1].changeColor("white");
        this.message[1].changeFont("Monospaced", FontStyle.BOLD, 25);

        this.mineCounter = new TextBlock("Mines: 0", TILE_OFFSET[0], 50);
        this.mineCounter.changeFont("Monospaced", FontStyle.BOLD, 30);
        this.mineCounter.changeColor("white");
        this.mineCounter.makeVisible();

        this.gameTimer = new TextBlock("Timer: 0", TILE_OFFSET[0] + 350, 50);
        this.gameTimer.changeFont("Monospaced", FontStyle.BOLD, 30);
        this.gameTimer.changeColor("white");
        this.gameTimer.makeVisible();

        this.startGame();
        new Controls(this);
    }

    public void startGame() {
        this.state = GameState.START;
        this.tick = 0;
        this.updateText("timer");

        this.mineCount = 0;
        this.realMineCount = 0;
        this.updateText("counter");

        int gridSize = this.getGridSize();
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                this.tiles[i][j].resetTile();
            }
        }

        this.messageBackground.makeInvisible();
        for (int i = 0; i < this.message.length; i++) {
            this.message[i].makeInvisible();
        }
    }

    public void tickTimer() {
        if (this.state == GameState.RUNNING) {
            this.tick++;
            this.updateText("timer");
        }
    }

    private void updateText(String text) {
        switch (text) {
            case "timer" -> {
                this.gameTimer.changeText(String.format("Timer: %s", this.tick));
            }
            case "counter" -> {
                this.mineCounter.changeText(String.format("Mines: %s", this.mineCount));
            }
            default -> {
                return;
            }
        }
    }

    public int getGridSize() {
        return this.tiles.length;
    }

    public void reveal(int column, int row) {
        switch (this.state) {
            case GameState.RUNNING -> {
                this.revealNearby(column, row);
            }

            case GameState.START -> {
                int gridSize = this.getGridSize();

                for (int i = 0; i < gridSize; i++) {
                    for (int j = 0; j < gridSize; j++) {
                        if (i == column && j == row) {
                            continue;
                        }

                        if (Math.random() <= 0.25) {
                            this.tiles[i][j].setMine();
                            this.mineCount++;
                            this.realMineCount++;
                        }
                    }
                }

                this.updateText("counter");

                for (int i = 0; i < gridSize; i++) {
                    for (int j = 0; j < gridSize; j++) {
                        if (this.tiles[i][j].isTileMine()) {
                            continue;
                        }

                        int surroundingMines = 0;
                        for (int x = -1; x <= 1; x++) {
                            for (int y = -1; y <= 1; y++) {
                                int nearbyColumn = i + x;
                                int nearbyRow = j + y;

                                if (nearbyColumn >= 0 && nearbyColumn < gridSize) {
                                    if (nearbyRow >= 0 && nearbyRow < gridSize) {
                                        if (this.tiles[nearbyColumn][nearbyRow].isTileMine()) {
                                            surroundingMines++;
                                        }
                                    }
                                }
                            }
                        }

                        this.tiles[i][j].setSurroundingMines(surroundingMines);
                    }
                }

                this.state = GameState.RUNNING;
                this.revealNearby(column, row);
            }

            default -> {
                return;
            }
        }
    }

    private void revealNearby(int column, int row) {
        Tile tile = this.tiles[column][row];
        if (tile.getState() != TileState.HIDDEN) {
            return;
        }

        tile.show();
        if (tile.isTileMine()) {
            this.revealMines();
            return;
        }

        int gridSize = this.getGridSize();
        boolean isZero = tile.getSurroundingMines() == 0;
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                int nearbyColumn = column + x;
                int nearbyRow = row + y;

                if (nearbyColumn >= 0 && nearbyColumn < gridSize
                        && nearbyRow >= 0 && nearbyRow < gridSize) {
                    Tile nearbyTile = this.tiles[nearbyColumn][nearbyRow];
                    if (nearbyTile.getState() != TileState.HIDDEN || nearbyTile.isTileMine()) {
                        continue;
                    }

                    if (isZero && nearbyTile.getSurroundingMines() != 0) {
                        nearbyTile.show();
                    } else if (isZero || nearbyTile.getSurroundingMines() == 0) {
                        this.revealNearby(nearbyColumn, nearbyRow);
                    }
                }
            }
        }
    }

    private void revealMines() {
        int gridSize = this.getGridSize();
        for (int i = 0; i < gridSize; i++) {
            for (int j = 0; j < gridSize; j++) {
                Tile tile = this.tiles[i][j];
                if (tile.isTileMine()) {
                    tile.show();
                }
            }
        }

        this.state = GameState.LOST;
        this.displayMessage();
    }

    public void updateFlag(int column, int row) {
        if (this.state != GameState.RUNNING) {
            return;
        }

        Tile tile = this.tiles[column][row];
        switch (tile.getState()) {
            case TileState.HIDDEN -> {
                tile.setFlag();

                this.mineCount--;
                this.updateText("counter");

                if (tile.isTileMine()) {
                    this.realMineCount--;
                }
            }
            case TileState.FLAGGED -> {
                tile.removeFlag();

                this.mineCount++;
                this.updateText("counter");

                if (tile.isTileMine()) {
                    this.realMineCount++;
                }
            }
            default -> {
                return;
            }
        }

        if (this.realMineCount == 0) {
            this.state = GameState.WON;
            this.displayMessage();
        }
    }

    private void displayMessage() {
        this.messageBackground.makeVisible();
        this.message[0].changeText(String.format("GAME %s", this.state));

        for (int i = 0; i < this.message.length; i++) {
            this.message[i].makeVisible();
        }
    }
}