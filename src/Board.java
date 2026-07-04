
public class Board {

    private int size;
    private int[][] cells;

    /**
     * Constructor.
     * @param size dimensiunea tablei (4-20)
     */
    public Board(int size) {
        this.size = size;
        this.cells = new int[size][size];
    }

    public void reset() {
        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                cells[i][j] = 0;
    }

    public void set(int r, int c, int val) { cells[r][c] = val; }

    public int get(int r, int c) { return cells[r][c]; }

    public boolean isValid(int r, int c) {
        return r >= 0 && r < size && c >= 0 && c < size;
    }

    public boolean isFree(int r, int c) { return cells[r][c] == 0; }

    public int getSize() { return size; }
}
