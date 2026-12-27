import fri.shapesge.Manager;

public class Controls {
    private static final Manager manager = new Manager();
    private Game game;

    public Controls(Game game) {
        manager.manageObject(this);
        this.game = game;
    }

    public void revealTile(int x, int y) {
        int[] tilePos = this.getTilePos(x, y);
        if (tilePos != null) {
            this.game.reveal(tilePos[0], tilePos[1]);
        }
    }

    public void flagTile(int x, int y) {
        int[] tilePos = this.getTilePos(x, y);
        if (tilePos != null) {
            this.game.updateFlag(tilePos[0], tilePos[1]);
        }
    }

    private int[] getTilePos(int x, int y) {
        int xZone = Game.TILE_OFFSET[0];
        int yZone = Game.TILE_OFFSET[1];

        if (x >= xZone && y >= yZone) {
            int column = (x - xZone) / 33;
            int row = (y - yZone) / 33;

            int gridSize = this.game.getGridSize();
            if (column < gridSize && row < gridSize) {
                return new int[]{column, row};
            }
        }

        return null;
    }

    public void tick() {
        this.game.tickTimer();
    }

    public void activate() {
        this.game.startGame();
    }
}
