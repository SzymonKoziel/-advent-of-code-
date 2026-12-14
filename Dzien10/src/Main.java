
import java.io.File;
import java.util.*;

public class Main {

    static class Node {
        int[] pozycje;
        int kroki;

        Node(int[] pozycje, int kroki) {
            this.pozycje = pozycje;
            this.kroki = kroki;
        }
    }

    static class Region {
        ArrayList<String> wiersze = new ArrayList<>();
        ArrayList<int[]> roboty = new ArrayList<>();
        ArrayList<int[]> schronienia = new ArrayList<>();

        public void dodajWiersz(String wiersz) {
            int r = wiersze.size();

            for (int k = 0; k < wiersz.length(); k++) {
                char c = wiersz.charAt(k);

                if (c == '@') {
                    roboty.add(new int[]{r, k});
                } else if (c == 'S') {
                    schronienia.add(new int[]{r, k});
                }
            }

            wiersze.add(wiersz);
        }

        boolean wolne(int r, int k) {
            if (r < 0 || r >= wiersze.size()) {
                return false;
            }

            if (k < 0 || k >= wiersze.get(r).length()) {
                return false;
            }

            return wiersze.get(r).charAt(k) != '#';
        }

        long[] odleglosci(int[] start) {
            int[] dr = {-1, 1, 0, 0};
            int[] dk = {0, 0, -1, 1};

            int szer = 0;

            for (String w : wiersze) {
                szer = Math.max(szer, w.length());
            }

            int[][] odl = new int[wiersze.size()][szer];

            for (int[] w : odl) {
                Arrays.fill(w, -1);
            }

            Queue<int[]> kolejka = new LinkedList<>();

            odl[start[0]][start[1]] = 0;
            kolejka.add(start);

            while (!kolejka.isEmpty()) {
                int[] p = kolejka.poll();

                for (int d = 0; d < 4; d++) {
                    int nr = p[0] + dr[d];
                    int nk = p[1] + dk[d];

                    if (wolne(nr, nk) && odl[nr][nk] == -1) {
                        odl[nr][nk] = odl[p[0]][p[1]] + 1;
                        kolejka.add(new int[]{nr, nk});
                    }
                }
            }

            long[] wynik = new long[schronienia.size()];

            for (int i = 0; i < schronienia.size(); i++) {
                int[] s = schronienia.get(i);

                wynik[i] = odl[s[0]][s[1]] == -1
                        ? 1000000000L
                        : odl[s[0]][s[1]];
            }

            return wynik;
        }

        long minimum1() {
            int n = roboty.size();
            int m = schronienia.size();

            if (n == 0) {
                return 1;
            }

            if (m < n) {
                return -1;
            }

            long[][] koszt = new long[n + 1][m + 1];

            for (int i = 0; i < n; i++) {
                long[] o = odleglosci(roboty.get(i));

                for (int j = 0; j < m; j++) {
                    koszt[i + 1][j + 1] = o[j];
                }
            }

            return Przydzial.rozwiaz(koszt, n, m);
        }

        boolean koniec(int[] pozycje) {
            HashSet<Integer> cele = new HashSet<>();

            for (int[] s : schronienia) {
                cele.add(s[0] * 1000 + s[1]);
            }

            for (int p : pozycje) {
                if (!cele.contains(p)) {
                    return false;
                }
            }

            return true;
        }

        int minimum2() {
            if (roboty.isEmpty()) {
                return 0;
            }

            if (schronienia.size() < roboty.size()) {
                return -1;
            }

            int[] start = new int[roboty.size()];

            for (int i = 0; i < roboty.size(); i++) {
                start[i] = roboty.get(i)[0] * 1000
                        + roboty.get(i)[1];
            }

            Arrays.sort(start);

            Queue<Node> kolejka = new LinkedList<>();
            HashSet<String> odwiedzone = new HashSet<>();

            kolejka.add(new Node(start, 0));
            odwiedzone.add(Arrays.toString(start));

            int[] dr = {-1, 1, 0, 0};
            int[] dk = {0, 0, -1, 1};

            while (!kolejka.isEmpty()) {
                Node obecny = kolejka.poll();

                if (koniec(obecny.pozycje)) {
                    return obecny.kroki;
                }

                for (int d = 0; d < 4; d++) {
                    int[] nowe = obecny.pozycje.clone();

                    HashSet<Integer> zajete = new HashSet<>();

                    for (int p : obecny.pozycje) {
                        zajete.add(p);
                    }

                    for (int i = 0; i < nowe.length; i++) {
                        int r = obecny.pozycje[i] / 1000;
                        int k = obecny.pozycje[i] % 1000;

                        int nr = r + dr[d];
                        int nk = k + dk[d];
                        int cel = nr * 1000 + nk;

                        if (wolne(nr, nk) && !zajete.contains(cel)) {
                            nowe[i] = cel;
                        }
                    }

                    HashSet<Integer> noweZajete = new HashSet<>();

                    for (int p : nowe) {
                        noweZajete.add(p);
                    }

                    for (int i = 0; i < nowe.length; i++) {
                        int p = nowe[i];

                        int licznik = 0;

                        for (int x : nowe) {
                            if (x == p) {
                                licznik++;
                            }
                        }

                        if (licznik > 1) {
                            nowe[i] = obecny.pozycje[i];
                        }
                    }

                    Arrays.sort(nowe);

                    String klucz = Arrays.toString(nowe);

                    if (!odwiedzone.contains(klucz)) {
                        odwiedzone.add(klucz);
                        kolejka.add(new Node(nowe, obecny.kroki + 1));
                    }
                }
            }

            return -1;
        }
    }

    static class Przydzial {
        public static long rozwiaz(long[][] a, int n, int m) {
            long INF = Long.MAX_VALUE / 4;

            long[] u = new long[n + 1];
            long[] v = new long[m + 1];

            int[] p = new int[m + 1];
            int[] droga = new int[m + 1];

            for (int i = 1; i <= n; i++) {
                p[0] = i;

                int j0 = 0;

                long[] minv = new long[m + 1];
                boolean[] uzyte = new boolean[m + 1];

                Arrays.fill(minv, INF);

                do {
                    uzyte[j0] = true;

                    int i0 = p[j0];
                    long delta = INF;
                    int j1 = 0;

                    for (int j = 1; j <= m; j++) {
                        if (!uzyte[j]) {
                            long cur = a[i0][j] - u[i0] - v[j];

                            if (cur < minv[j]) {
                                minv[j] = cur;
                                droga[j] = j0;
                            }

                            if (minv[j] < delta) {
                                delta = minv[j];
                                j1 = j;
                            }
                        }
                    }

                    for (int j = 0; j <= m; j++) {
                        if (uzyte[j]) {
                            u[p[j]] += delta;
                            v[j] -= delta;
                        } else {
                            minv[j] -= delta;
                        }
                    }

                    j0 = j1;

                } while (p[j0] != 0);

                do {
                    int j1 = droga[j0];
                    p[j0] = p[j1];
                    j0 = j1;
                } while (j0 != 0);
            }

            long suma = 0;

            for (int j = 1; j <= m; j++) {
                if (p[j] != 0) {
                    suma += a[p[j]][j];
                }
            }

            return suma;
        }
    }

    public static void main(String[] args) throws Exception {
        ArrayList<Region> regiony = new ArrayList<>();

        Region obecny = new Region();

        Scanner skaner = new Scanner(new File("input.txt"));

        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();

            if (linia.isEmpty()) {
                if (!obecny.wiersze.isEmpty()) {
                    regiony.add(obecny);
                    obecny = new Region();
                }
            } else {
                obecny.dodajWiersz(linia);
            }
        }

        skaner.close();

        if (!obecny.wiersze.isEmpty()) {
            regiony.add(obecny);
        }

        long wynik1 = 1;
        long wynik2 = 1;

        for (Region r : regiony) {
            long a = r.minimum1();
            int b = r.minimum2();

            System.out.println("Part 1 - Region: " + a);
            System.out.println("Part 2 - Region: " + b);

            if (a < 0 || b < 0) {
                System.out.println("Brak rozwiazania.");
                return;
            }

            wynik1 *= a;
            wynik2 *= b;
        }

        System.out.println();
        System.out.println("Part 1 - Odpowiedz: " + wynik1);
        System.out.println("Part 2 - Odpowiedz: " + wynik2);
    }
}
