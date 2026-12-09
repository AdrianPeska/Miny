
/*
    @author Adrián Peška
*/
public class Game {
    public GameState gameState;
    public Tile[][] grid;
    public int time;

    public Game(int gridSize) {
        this.gameState = GameState.RUNNING;
        this.grid = new Tile[gridSize][gridSize];
        this.time = 0;
    }

    public void showTile(int column, int row) {
        this.grid[column][row].show();
    }

    public void setFlag(int column, int row) {
        this.grid[column][row].changeFlag();

    }

    public boolean isEnd() {
        if (this.gameState == GameState.RUNNING) {
            return false;
        }

        return true;
    }
}