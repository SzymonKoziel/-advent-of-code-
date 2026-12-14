import java.io.File;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static class Plansza {
        private static final String KSZTALTY = "|-F7LJ";
        private static final int[] KIERUNKI = { 5, 10, 6, 12, 3, 9 };
        private static final int[] CZAS = { 2, 3, 5, 7, 11, 13 };
        private static final int[] DR = { -1, 0, 1, 0 };
        private static final int[] DK = { 0, 1, 0, -1 };

        private final ArrayList<String> wiersze;
        private final int[][] kandydaci;
        private final int h;
        private final int w;

        public Plansza(ArrayList<String> wiersze) {
            this.wiersze = wiersze;
            this.h = wiersze.size();
            this.w = wiersze.get(0).length();
            this.kandydaci = new int[h][w];

            for (int r = 0; r < h; r++) {
                for (int k = 0; k < w; k++) {
                    char c = wiersze.get(r).charAt(k);
                    if (c == '#') {
                        kandydaci[r][k] = 0;
                    } else if (c == '.') {
                        kandydaci[r][k] = 63;
                    } else {
                        kandydaci[r][k] = 1 << KSZTALTY.indexOf(c);
                    }
                }
            }
        }

        private boolean przeszkoda(int r, int k) {
            if (r < 0 || r >= h || k < 0 || k >= w) {
                return true;
            }
            return wiersze.get(r).charAt(k) == '#';
        }

        private boolean pasuje(int r, int k, int ksztalt) {
            for (int d = 0; d < 4; d++) {
                int nr = r + DR[d];
                int nk = k + DK[d];
                int ma = (KIERUNKI[ksztalt] >> d) & 1;

                if (przeszkoda(nr, nk)) {
                    if (ma == 1) {
                        return false;
                    }
                    continue;
                }

                int przeciwny = (d + 2) % 4;
                boolean znaleziono = false;
                for (int t = 0; t < 6; t++) {
                    if (((kandydaci[nr][nk] >> t) & 1) == 1) {
                        if (((KIERUNKI[t] >> przeciwny) & 1) == ma) {
                            znaleziono = true;
                            break;
                        }
                    }
                }
                if (znaleziono == false) {
                    return false;
                }
            }
            return true;
        }

        public void rozwiaz() {
            boolean zmiana = true;
            while (zmiana) {
                zmiana = false;
                for (int r = 0; r < h; r++) {
                    for (int k = 0; k < w; k++) {
                        if (wiersze.get(r).charAt(k) == '#') {
                            continue;
                        }
                        for (int s = 0; s < 6; s++) {
                            if (((kandydaci[r][k] >> s) & 1) == 1) {
                                if (pasuje(r, k, s) == false) {
                                    kandydaci[r][k] = kandydaci[r][k] & ~(1 << s);
                                    zmiana = true;
                                }
                            }
                        }
                    }
                }
            }
        }

        public long czasDruku() {
            long suma = 0;
            for (int r = 0; r < h; r++) {
                for (int k = 0; k < w; k++) {
                    if (Integer.bitCount(kandydaci[r][k]) == 1) {
                        int s = Integer.numberOfTrailingZeros(kandydaci[r][k]);
                        long wspolczynnik = 1 + r + 1000L * k;
                        suma = suma + CZAS[s] * wspolczynnik;
                    }
                }
            }
            return suma;
        }
    }

    static class Petla {
        private static final int[] MASKI = { 5, 10, 6, 12, 3, 9 };
        private static final int[] CZAS = { 2, 3, 5, 7, 11, 13 };
        private static final String KSZTALTY = "|-F7LJ";

        private final ArrayList<String> wiersze;
        private final int h;
        private final int w;
        private final boolean[] sciana;
        private final byte[] stan;
        private final int[] drugi;
        private final ArrayDeque<Integer> kolejka = new ArrayDeque<Integer>();
        private int n = 0;
        private int krawedzie = 0;

        private int[] sladKraw = new int[1024];
        private int sladKrawN = 0;
        private int[] sladDrugi = new int[1024];
        private int sladDrugiN = 0;

        public Petla(ArrayList<String> wiersze) {
            this.wiersze = wiersze;
            this.h = wiersze.size();
            this.w = wiersze.get(0).length();
            this.sciana = new boolean[h * w];
            this.stan = new byte[2 * h * w];
            this.drugi = new int[h * w];

            for (int c = 0; c < h * w; c++) {
                drugi[c] = c;
                sciana[c] = wiersze.get(c / w).charAt(c % w) == '#';
                if (sciana[c] == false) {
                    n++;
                }
            }
            for (int c = 0; c < h * w; c++) {
                if (sciana[c]) {
                    for (int d = 0; d < 4; d++) {
                        int e = krawedz(c, d);
                        if (e >= 0) {
                            stan[e] = 2;
                        }
                    }
                }
            }
        }

        private int krawedz(int c, int d) {
            int r = c / w;
            int k = c % w;
            if (d == 0) {
                return r == 0 ? -1 : 2 * (c - w) + 1;
            }
            if (d == 1) {
                return k == w - 1 ? -1 : 2 * c;
            }
            if (d == 2) {
                return r == h - 1 ? -1 : 2 * c + 1;
            }
            return k == 0 ? -1 : 2 * (c - 1);
        }

        private int stopien(int c) {
            int s = 0;
            for (int d = 0; d < 4; d++) {
                int e = krawedz(c, d);
                if (e >= 0 && stan[e] == 1) {
                    s++;
                }
            }
            return s;
        }

        private void zapiszKraw(int e) {
            if (sladKrawN == sladKraw.length) {
                sladKraw = java.util.Arrays.copyOf(sladKraw, sladKraw.length * 2);
            }
            sladKraw[sladKrawN++] = e;
        }

        private void zapiszDrugi(int c) {
            if (sladDrugiN + 2 > sladDrugi.length) {
                sladDrugi = java.util.Arrays.copyOf(sladDrugi, sladDrugi.length * 2);
            }
            sladDrugi[sladDrugiN++] = c;
            sladDrugi[sladDrugiN++] = drugi[c];
        }

        private void cofnij(int m1, int m2) {
            while (sladDrugiN > m2) {
                sladDrugiN -= 2;
                drugi[sladDrugi[sladDrugiN]] = sladDrugi[sladDrugiN + 1];
            }
            while (sladKrawN > m1) {
                int e = sladKraw[--sladKrawN];
                if (stan[e] == 1) {
                    krawedzie--;
                }
                stan[e] = 0;
            }
            kolejka.clear();
        }

        private boolean ustaw(int e, byte val) {
            if (stan[e] == val) {
                return true;
            }
            if (stan[e] != 0) {
                return false;
            }
            int u = e / 2;
            int v = (e % 2 == 0) ? u + 1 : u + w;

            if (val == 1) {
                if (stopien(u) >= 2 || stopien(v) >= 2) {
                    return false;
                }
                int a = drugi[u];
                int b = drugi[v];
                if (a == v) {
                    if (krawedzie + 1 != n) {
                        return false;
                    }
                } else {
                    zapiszDrugi(a);
                    zapiszDrugi(b);
                    drugi[a] = b;
                    drugi[b] = a;
                }
                krawedzie++;
            }

            stan[e] = val;
            zapiszKraw(e);
            kolejka.add(u);
            kolejka.add(v);
            return true;
        }

        private boolean propaguj() {
            while (kolejka.isEmpty() == false) {
                int c = kolejka.poll();
                if (sciana[c]) {
                    continue;
                }
                int on = 0;
                int nieznane = 0;
                int[] nie = new int[4];
                for (int d = 0; d < 4; d++) {
                    int e = krawedz(c, d);
                    if (e < 0) {
                        continue;
                    }
                    if (stan[e] == 1) {
                        on++;
                    } else if (stan[e] == 0) {
                        nie[nieznane++] = e;
                    }
                }

                if (on > 2 || on + nieznane < 2) {
                    kolejka.clear();
                    return false;
                }
                if (on == 2) {
                    for (int i = 0; i < nieznane; i++) {
                        if (ustaw(nie[i], (byte) 2) == false) {
                            kolejka.clear();
                            return false;
                        }
                    }
                } else if (on + nieznane == 2) {
                    for (int i = 0; i < nieznane; i++) {
                        if (ustaw(nie[i], (byte) 1) == false) {
                            kolejka.clear();
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        private boolean poczatek() {
            for (int c = 0; c < h * w; c++) {
                if (sciana[c]) {
                    continue;
                }
                char z = wiersze.get(c / w).charAt(c % w);
                int idx = KSZTALTY.indexOf(z);
                if (idx >= 0) {
                    for (int d = 0; d < 4; d++) {
                        boolean ma = ((MASKI[idx] >> d) & 1) == 1;
                        int e = krawedz(c, d);
                        if (e < 0) {
                            if (ma) {
                                return false;
                            }
                            continue;
                        }
                        if (ustaw(e, (byte) (ma ? 1 : 2)) == false) {
                            return false;
                        }
                    }
                }
                kolejka.add(c);
            }
            return propaguj();
        }

        private boolean szukaj(int start) {
            if (krawedzie == n) {
                return true;
            }

            int pierwsza = -1;
            int najlepsza = -1;
            int najmniej = 99;
            int krawedzWybrana = -1;

            for (int c = start; c < h * w; c++) {
                if (sciana[c]) {
                    continue;
                }
                int on = 0;
                int nieznane = 0;
                int pierwsze = -1;
                for (int d = 0; d < 4; d++) {
                    int e = krawedz(c, d);
                    if (e < 0) {
                        continue;
                    }
                    if (stan[e] == 1) {
                        on++;
                    } else if (stan[e] == 0) {
                        if (pierwsze == -1) {
                            pierwsze = e;
                        }
                        nieznane++;
                    }
                }
                if (on >= 2) {
                    continue;
                }
                if (pierwsza == -1) {
                    pierwsza = c;
                }
                if (nieznane > 0 && nieznane < najmniej) {
                    najmniej = nieznane;
                    najlepsza = c;
                    krawedzWybrana = pierwsze;
                }
            }

            if (najlepsza == -1) {
                return false;
            }

            int m1 = sladKrawN;
            int m2 = sladDrugiN;

            if (ustaw(krawedzWybrana, (byte) 1) && propaguj() && szukaj(pierwsza)) {
                return true;
            }
            cofnij(m1, m2);

            if (ustaw(krawedzWybrana, (byte) 2) && propaguj() && szukaj(pierwsza)) {
                return true;
            }
            cofnij(m1, m2);

            return false;
        }

        public boolean rozwiaz() {
            if (poczatek() == false) {
                return false;
            }
            return szukaj(0);
        }

        public long czasDruku() {
            long suma = 0;
            for (int c = 0; c < h * w; c++) {
                if (sciana[c]) {
                    continue;
                }
                int maska = 0;
                for (int d = 0; d < 4; d++) {
                    int e = krawedz(c, d);
                    if (e >= 0 && stan[e] == 1) {
                        maska = maska | (1 << d);
                    }
                }
                for (int s = 0; s < 6; s++) {
                    if (MASKI[s] == maska) {
                        long wspolczynnik = 1 + (c / w) + 1000L * (c % w);
                        suma = suma + CZAS[s] * wspolczynnik;
                    }
                }
            }
            return suma;
        }
    }

    public static void main(String[] args) throws Exception {
        final ArrayList<String> wiersze = new ArrayList<String>();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();
            if (linia.length() > 0) {
                wiersze.add(linia);
            }
        }
        skaner.close();

        Plansza plansza = new Plansza(wiersze);
        plansza.rozwiaz();
        System.out.println("Odpowiedz 1: " + plansza.czasDruku());

        Thread watek = new Thread(null, new Runnable() {
            public void run() {
                Petla petla = new Petla(wiersze);
                if (petla.rozwiaz()) {
                    System.out.println("Odpowiedz 2: " + petla.czasDruku());
                } else {
                    System.out.println("Odpowiedz 2: brak rozwiazania");
                }
            }
        }, "petla", 1L << 29);
        watek.start();
        watek.join();
    }
}