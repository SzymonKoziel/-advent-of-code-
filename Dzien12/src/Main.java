import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Main {
    public static void main(String[] args) throws Exception {
        int expansions = args.length > 0 ? Integer.parseInt(args[0]) : 8;
        Room[] rooms = Room.parse(Path.of("input.txt"));
        System.out.println(new Solver(rooms).solve(expansions));
    }
}

class Room {
    static final int[] DR = {-1, 0, 1, 0};
    static final int[] DC = {0, 1, 0, -1};

    final int n;
    final char[][] template;
    final char[][] shape;
    final int[] doorR = new int[4];
    final int[] doorC = new int[4];
    final int[][] dist = new int[4][4];

    Room(int n, char[][] template, char[][] shape) {
        this.n = n;
        this.template = template;
        this.shape = shape;
        Arrays.fill(doorR, -1);
        Arrays.fill(doorC, -1);
        for (int j = 0; j < n; j++) {
            if (shape[0][j] == '.') { doorR[0] = 0; doorC[0] = j; }
            if (shape[n - 1][j] == '.') { doorR[2] = n - 1; doorC[2] = j; }
        }
        for (int i = 0; i < n; i++) {
            if (shape[i][n - 1] == '.') { doorR[1] = i; doorC[1] = n - 1; }
            if (shape[i][0] == '.') { doorR[3] = i; doorC[3] = 0; }
        }
        for (int a = 0; a < 4; a++) {
            Arrays.fill(dist[a], -1);
            if (doorR[a] < 0) continue;
            int[][] d = new int[n][n];
            for (int[] row : d) Arrays.fill(row, -1);
            ArrayDeque<int[]> queue = new ArrayDeque<>();
            d[doorR[a]][doorC[a]] = 0;
            queue.add(new int[]{doorR[a], doorC[a]});
            while (!queue.isEmpty()) {
                int[] cur = queue.poll();
                for (int k = 0; k < 4; k++) {
                    int nr = cur[0] + DR[k];
                    int nc = cur[1] + DC[k];
                    if (nr < 0 || nc < 0 || nr >= n || nc >= n) continue;
                    if (shape[nr][nc] != '.' || d[nr][nc] >= 0) continue;
                    d[nr][nc] = d[cur[0]][cur[1]] + 1;
                    queue.add(new int[]{nr, nc});
                }
            }
            for (int b = 0; b < 4; b++) {
                if (doorR[b] >= 0) dist[a][b] = d[doorR[b]][doorC[b]];
            }
        }
    }

    static Room[] parse(Path path) throws Exception {
        List<String> lines = Files.readAllLines(path);
        Pattern header = Pattern.compile("Room \"(.)\":");
        Room[] result = new Room[128];
        int i = 0;
        while (i < lines.size()) {
            Matcher m = header.matcher(lines.get(i).trim());
            i++;
            if (!m.matches()) continue;
            List<String> body = new ArrayList<>();
            while (i < lines.size() && !header.matcher(lines.get(i).trim()).matches()) {
                String s = lines.get(i).trim();
                if (!s.isEmpty()) body.add(s);
                i++;
            }
            int n = body.size() / 2;
            char[][] template = new char[n][];
            char[][] shape = new char[n][];
            for (int k = 0; k < n; k++) {
                template[k] = body.get(k).toCharArray();
                shape[k] = body.get(n + k).toCharArray();
            }
            result[m.group(1).charAt(0)] = new Room(n, template, shape);
        }
        return result;
    }
}

class Block {
    int[] ports;
    int[] pos;
    int[][] d;
}

class LongHeap {
    long[] a = new long[1 << 16];
    int size;

    void push(long v) {
        if (size == a.length) a = Arrays.copyOf(a, size * 2);
        int i = size++;
        while (i > 0) {
            int p = (i - 1) >> 1;
            if (a[p] <= v) break;
            a[i] = a[p];
            i = p;
        }
        a[i] = v;
    }

    long pop() {
        long res = a[0];
        size--;
        if (size > 0) {
            long v = a[size];
            int i = 0;
            while (true) {
                int l = 2 * i + 1;
                if (l >= size) break;
                int r = l + 1;
                int m = (r < size && a[r] < a[l]) ? r : l;
                if (a[m] >= v) break;
                a[i] = a[m];
                i = m;
            }
            a[i] = v;
        }
        return res;
    }
}

class Composer {
    static final int INF = Integer.MAX_VALUE / 2;
    static final int SHIFT = 27;
    static final long MASK = (1L << SHIFT) - 1;

    final int n, m;
    final char[][] tpl;
    final Block[] child;
    final int[] dist;
    final LongHeap heap = new LongHeap();

    Composer(int n, int m, char[][] tpl, Block[] child) {
        this.n = n;
        this.m = m;
        this.tpl = tpl;
        this.child = child;
        this.dist = new int[n * n * 4 * m];
    }

    int node(int r, int c, int s, int i) {
        return (((r * n + c) * 4) + s) * m + i;
    }

    boolean alive(int r, int c, int s, int i) {
        return child[tpl[r][c]].pos[s * m + i] >= 0;
    }

    int boundaryNode(int s, int j) {
        int idx = j / m;
        int i = j % m;
        int r, c;
        if (s == 0) { r = 0; c = idx; }
        else if (s == 2) { r = n - 1; c = idx; }
        else if (s == 3) { r = idx; c = 0; }
        else { r = idx; c = n - 1; }
        return alive(r, c, s, i) ? node(r, c, s, i) : -1;
    }

    void relax(int v, int d) {
        if (d < dist[v]) {
            dist[v] = d;
            heap.push(((long) d << SHIFT) | v);
        }
    }

    int run(int[] sources, boolean stopAtEast) {
        Arrays.fill(dist, INF);
        heap.size = 0;
        for (int s : sources) relax(s, 0);
        while (heap.size > 0) {
            long top = heap.pop();
            int u = (int) (top & MASK);
            int du = (int) (top >>> SHIFT);
            if (du > dist[u]) continue;
            int i = u % m;
            int t1 = u / m;
            int s = t1 & 3;
            int cell = t1 >> 2;
            int r = cell / n;
            int c = cell % n;
            if (stopAtEast && s == 1 && c == n - 1) return du;
            Block cb = child[tpl[r][c]];
            int a = cb.pos[s * m + i];
            if (a >= 0) {
                int[] row = cb.d[a];
                for (int b = 0; b < row.length; b++) {
                    if (row[b] >= INF) continue;
                    int pid = cb.ports[b];
                    relax(node(r, c, pid / m, pid % m), du + row[b]);
                }
            }
            if (s == 1 && c < n - 1 && alive(r, c + 1, 3, i)) relax(node(r, c + 1, 3, i), du + 1);
            else if (s == 3 && c > 0 && alive(r, c - 1, 1, i)) relax(node(r, c - 1, 1, i), du + 1);
            else if (s == 0 && r > 0 && alive(r - 1, c, 2, i)) relax(node(r - 1, c, 2, i), du + 1);
            else if (s == 2 && r < n - 1 && alive(r + 1, c, 0, i)) relax(node(r + 1, c, 0, i), du + 1);
        }
        return INF;
    }

    Block build(int limit) {
        int side = n * m;
        List<Integer> ids = new ArrayList<>();
        List<Integer> nodes = new ArrayList<>();
        for (int p = 0; p < 4 * side; p++) {
            int v = boundaryNode(p / side, p % side);
            if (v >= 0) {
                ids.add(p);
                nodes.add(v);
            }
        }
        int cnt = ids.size();
        if (cnt > limit) {
            throw new IllegalStateException("Za duzo zywych portow: " + cnt + " (limit " + limit + ")");
        }
        int[][] full = new int[cnt][cnt];
        for (int a = 0; a < cnt; a++) {
            run(new int[]{nodes.get(a)}, false);
            for (int b = 0; b < cnt; b++) full[a][b] = dist[nodes.get(b)];
        }
        boolean[] keep = new boolean[cnt];
        int kept = 0;
        for (int a = 0; a < cnt; a++) {
            for (int b = 0; b < cnt; b++) {
                if (a != b && full[a][b] < INF) {
                    keep[a] = true;
                    break;
                }
            }
            if (keep[a]) kept++;
        }
        Block blk = new Block();
        blk.ports = new int[kept];
        blk.pos = new int[4 * side];
        Arrays.fill(blk.pos, -1);
        int[] map = new int[kept];
        int q = 0;
        for (int a = 0; a < cnt; a++) {
            if (!keep[a]) continue;
            blk.ports[q] = ids.get(a);
            blk.pos[ids.get(a)] = q;
            map[q] = a;
            q++;
        }
        blk.d = new int[kept][kept];
        for (int x = 0; x < kept; x++) {
            for (int y = 0; y < kept; y++) blk.d[x][y] = full[map[x]][map[y]];
        }
        return blk;
    }
}

class Solver {
    static final int LIMIT = 12000;
    final Room[] rooms;
    final List<Character> types = new ArrayList<>();
    final int n;

    Solver(Room[] rooms) {
        this.rooms = rooms;
        for (int c = 0; c < 128; c++) if (rooms[c] != null) types.add((char) c);
        this.n = rooms['T'].n;
        checkAlignment();
    }

    void checkAlignment() {
        Set<Integer> rows = new HashSet<>();
        Set<Integer> cols = new HashSet<>();
        for (char t : types) {
            Room r = rooms[t];
            rows.add(r.doorR[1]);
            rows.add(r.doorR[3]);
            cols.add(r.doorC[0]);
            cols.add(r.doorC[2]);
        }
        rows.remove(-1);
        cols.remove(-1);
        if (rows.size() > 1 || cols.size() > 1) {
            throw new IllegalStateException("Drzwi pokoi nie sa wspolliniowe - ten kod tego nie obsluguje");
        }
    }

    Block leaf(char t) {
        Room r = rooms[t];
        boolean[] keep = new boolean[4];
        int kept = 0;
        for (int a = 0; a < 4; a++) {
            for (int b = 0; b < 4; b++) {
                if (a != b && r.dist[a][b] >= 0) keep[a] = true;
            }
            if (keep[a]) kept++;
        }
        Block blk = new Block();
        blk.ports = new int[kept];
        blk.pos = new int[4];
        Arrays.fill(blk.pos, -1);
        int q = 0;
        for (int a = 0; a < 4; a++) {
            if (!keep[a]) continue;
            blk.ports[q] = a;
            blk.pos[a] = q;
            q++;
        }
        blk.d = new int[kept][kept];
        for (int x = 0; x < kept; x++) {
            for (int y = 0; y < kept; y++) {
                int v = r.dist[blk.ports[x]][blk.ports[y]];
                blk.d[x][y] = v < 0 ? Composer.INF : v;
            }
        }
        return blk;
    }

    long solve(int expansions) {
        int top = expansions + 1;
        Block[][] levels = new Block[top][128];
        for (char t : types) levels[0][t] = leaf(t);
        int m = 1;
        for (int k = 1; k < top; k++) {
            for (char t : types) {
                Composer comp = new Composer(n, m, rooms[t].template, levels[k - 1]);
                levels[k][t] = comp.build(LIMIT);
            }
            System.err.println("poziom " + k + " gotowy");
            m *= n;
        }
        Composer comp = new Composer(n, m, rooms['T'].template, levels[top - 1]);
        List<Integer> src = new ArrayList<>();
        for (int j = 0; j < n * m; j++) {
            int v = comp.boundaryNode(3, j);
            if (v >= 0) src.add(v);
        }
        int[] arr = new int[src.size()];
        for (int i = 0; i < arr.length; i++) arr[i] = src.get(i);
        int res = comp.run(arr, true);
        return res >= Composer.INF ? -1 : res;
    }
}
