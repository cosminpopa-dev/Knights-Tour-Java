import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Solver {

    public static final int MAX = 3;

    public static final int[] DR = {-2, -2, -1, -1,  1,  1,  2,  2};
    public static final int[] DC = {-1,  1, -2,  2, -2,  2, -1,  1};

    private int size;
    private List<List<int[]>> solutions = new ArrayList<>();
    private volatile boolean stopped = false;

    /**
     * Constructor.
     * @param size dimensiunea tablei
     */
    public Solver(int size) {
        this.size = size;
    }

    public void stop() { stopped = true; }

    /**
     * Gaseste pana la MAX solutii de la pozitia data.
     * @param sr linia de start
     * @param sc coloana de start
     */
    public void solve(int sr, int sc) {
        solutions.clear();
        stopped = false;
        Random rand = new Random();

        for (int attempt = 0; attempt < 100 && solutions.size() < MAX; attempt++) {
            if (stopped) break;

            int[][] board = new int[size][size];
            List<int[]> path = new ArrayList<>();

            board[sr][sc] = 1;
            path.add(new int[]{sr, sc});
            int r = sr, c = sc;
            boolean ok = true;

            for (int step = 2; step <= size * size; step++) {
                if (stopped) { ok = false; break; }

                // Gaseste toate mutarile valide si gradul lor
                int bestDeg = Integer.MAX_VALUE;
                List<int[]> best = new ArrayList<>();

                for (int i = 0; i < 8; i++) {
                    int nr = r + DR[i], nc = c + DC[i];
                    if (nr >= 0 && nr < size && nc >= 0 && nc < size && board[nr][nc] == 0) {
                        int deg = degree(board, nr, nc);
                        if (deg < bestDeg) {
                            bestDeg = deg;
                            best.clear();
                            best.add(new int[]{nr, nc});
                        } else if (deg == bestDeg) {
                            best.add(new int[]{nr, nc});
                        }
                    }
                }

                if (best.isEmpty()) { ok = false; break; }

                int[] next = best.get(rand.nextInt(best.size()));
                r = next[0]; c = next[1];
                board[r][c] = step;
                path.add(new int[]{r, c});
            }

            if (ok && path.size() == size * size) {
                boolean dup = false;
                for (List<int[]> s : solutions) {
                    if (samePath(s, path)) { dup = true; break; }
                }
                if (!dup) solutions.add(path);
            }
        }
    }

    private int degree(int[][] board, int r, int c) {
        int count = 0;
        for (int i = 0; i < 8; i++) {
            int nr = r + DR[i], nc = c + DC[i];
            if (nr >= 0 && nr < size && nc >= 0 && nc < size && board[nr][nc] == 0)
                count++;
        }
        return count;
    }

    private boolean samePath(List<int[]> a, List<int[]> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++)
            if (a.get(i)[0] != b.get(i)[0] || a.get(i)[1] != b.get(i)[1])
                return false;
        return true;
    }

    public List<List<int[]>> getSolutions() { return solutions; }
}
