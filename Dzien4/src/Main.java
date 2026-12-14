import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static class Kod {
        private final String tekst;

        public Kod(String tekst) {
            this.tekst = tekst;
        }

        public int dlugosc() {
            return tekst.length();
        }

        public char znak(int i) {
            return tekst.charAt(i);
        }
    }

    static class Drukarka {

        public boolean pasuje(Kod kod, int okres) {
            char[] wybrane = new char[okres];
            for (int i = 0; i < okres; i++) {
                wybrane[i] = '?';
            }

            for (int i = 0; i < kod.dlugosc(); i++) {
                char c = kod.znak(i);
                if (c == '?') {
                    continue;
                }
                int reszta = i % okres;
                if (wybrane[reszta] == '?') {
                    wybrane[reszta] = c;
                } else if (wybrane[reszta] != c) {
                    return false;
                }
            }
            return true;
        }

        public int minimum(Kod kod) {
            for (int okres = 1; okres <= kod.dlugosc(); okres++) {
                if (pasuje(kod, okres)) {
                    return okres;
                }
            }
            return 1;
        }
    }

    public static void main(String[] args) throws Exception {
        ArrayList<Kod> kody = new ArrayList<Kod>();
        StringBuilder wszystko = new StringBuilder();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();
            if (linia.length() > 0) {
                kody.add(new Kod(linia));
                wszystko.append(linia);
            }
        }
        skaner.close();

        Drukarka drukarka = new Drukarka();

        long suma = 0;
        for (Kod kod : kody) {
            suma = suma + drukarka.minimum(kod);
        }

        Kod duzy = new Kod(wszystko.toString());

        System.out.println("Odpowiedz 1: " + suma);
        System.out.println("Odpowiedz 2: " + drukarka.minimum(duzy));
    }
}