import java.io.File;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    static class Slowo {
        private final String ziarno;

        public Slowo(String ziarno) {
            this.ziarno = ziarno;
        }

        private long dlugoscPoKroku(long n) {
            return ziarno.length() + n * (n + 1) / 2;
        }

        public char znak(long p) {
            while (p > ziarno.length()) {
                long lewo = 1;
                long prawo = 200000000L;
                while (lewo < prawo) {
                    long srodek = (lewo + prawo) / 2;
                    if (dlugoscPoKroku(srodek) >= p) {
                        prawo = srodek;
                    } else {
                        lewo = srodek + 1;
                    }
                }
                long n = lewo;
                long k = p - dlugoscPoKroku(n - 1);
                p = 2 * n - k;
            }
            return ziarno.charAt((int) (p - 1));
        }

        public String haslo(long start, int dlugosc) {
            StringBuilder wynik = new StringBuilder();
            for (int i = 0; i < dlugosc; i++) {
                wynik.append(znak(start + i));
            }
            return wynik.toString();
        }
    }

    public static void main(String[] args) throws Exception {
        ArrayList<String> wartosci = new ArrayList<String>();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();
            if (linia.length() == 0) {
                continue;
            }
            int dwukropek = linia.indexOf(':');
            if (dwukropek != -1) {
                linia = linia.substring(dwukropek + 1).trim();
            }
            wartosci.add(linia);
        }
        skaner.close();

        String ziarno = wartosci.get(0);
        long start = Long.parseLong(wartosci.get(1));
        int dlugosc = Integer.parseInt(wartosci.get(2));

        Slowo slowo = new Slowo(ziarno);

        System.out.println("Odpowiedz 1: " + slowo.haslo(start, dlugosc));
        System.out.println("Odpowiedz 2: " + slowo.haslo(start + 100000000000000L, dlugosc));
    }
}