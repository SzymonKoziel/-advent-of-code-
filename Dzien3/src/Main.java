import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static class Mapa {
        private final ArrayList<String> wiersze = new ArrayList<String>();

        public void dodajWiersz(String wiersz) {
            wiersze.add(wiersz);
        }

        public int ileWierszy() {
            return wiersze.size();
        }

        public int ileKolumn() {
            if (wiersze.size() == 0) {
                return 0;
            }
            return wiersze.get(0).length();
        }

        public boolean czyDrzewo(int w, int k) {
            if (w < 0 || w >= wiersze.size()) {
                return false;
            }
            String wiersz = wiersze.get(w);
            if (k < 0 || k >= wiersz.length()) {
                return false;
            }
            return wiersz.charAt(k) == '#';
        }
    }

    static class Liczydlo {
        private final Mapa mapa;

        public Liczydlo(Mapa mapa) {
            this.mapa = mapa;
        }

        public long policzProste() {
            long ile = 0;

            for (int w = 0; w < mapa.ileWierszy(); w++) {
                for (int k = 0; k < mapa.ileKolumn(); k++) {
                    if (mapa.czyDrzewo(w, k) == false) {
                        continue;
                    }

                    int bok = 1;
                    while (w + bok < mapa.ileWierszy() && k + bok < mapa.ileKolumn()) {
                        if (mapa.czyDrzewo(w, k + bok)
                                && mapa.czyDrzewo(w + bok, k)
                                && mapa.czyDrzewo(w + bok, k + bok)) {
                            ile++;
                        }
                        bok++;
                    }
                }
            }

            return ile;
        }

        public long policzObrocone() {
            long ile = 0;
            int max = Math.max(mapa.ileWierszy(), mapa.ileKolumn());

            for (int w = 0; w < mapa.ileWierszy(); w++) {
                for (int k = 0; k < mapa.ileKolumn(); k++) {
                    if (mapa.czyDrzewo(w, k) == false) {
                        continue;
                    }

                    for (int a = 1; a <= max; a++) {
                        for (int b = 0; b <= max; b++) {
                            if (mapa.czyDrzewo(w + a, k + b)
                                    && mapa.czyDrzewo(w + a - b, k + b + a)
                                    && mapa.czyDrzewo(w - b, k + a)) {
                                ile++;
                            }
                        }
                    }
                }
            }

            return ile;
        }
    }

    public static void main(String[] args) throws Exception {
        Mapa mapa = new Mapa();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();
            if (linia.length() > 0) {
                mapa.dodajWiersz(linia);
            }
        }
        skaner.close();

        Liczydlo liczydlo = new Liczydlo(mapa);
        System.out.println("Odpowiedz 1: " + liczydlo.policzProste());
        System.out.println("Odpowiedz 2: " + liczydlo.policzObrocone());
    }
}