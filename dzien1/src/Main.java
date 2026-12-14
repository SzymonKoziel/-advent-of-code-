import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Scanner;

public class Main {

    static class Numerek {
        private final long id;
        private int licznik;

        public Numerek(long id) {
            this.id = id;
            this.licznik = 1;
        }

        public long getId() {
            return id;
        }

        public int getLicznik() {
            return licznik;
        }

        public void zwieksz() {
            licznik++;
        }
    }

    static class Magazyn {
        private final ArrayList<Numerek> numerki = new ArrayList<Numerek>();

        public void dodaj(long id) {
            for (Numerek n : numerki) {
                if (n.getId() == id) {
                    n.zwieksz();
                    return;
                }
            }
            numerki.add(new Numerek(id));
        }

        public ArrayList<Numerek> najczestsze(int ile) {
            ArrayList<Numerek> kopia = new ArrayList<Numerek>(numerki);
            Collections.sort(kopia, new Comparator<Numerek>() {
                public int compare(Numerek a, Numerek b) {
                    return Integer.compare(b.getLicznik(), a.getLicznik());
                }
            });
            return new ArrayList<Numerek>(kopia.subList(0, ile));
        }

        public ArrayList<Numerek> najrzadsze(int ile) {
            ArrayList<Numerek> kopia = new ArrayList<Numerek>(numerki);
            Collections.sort(kopia, new Comparator<Numerek>() {
                public int compare(Numerek a, Numerek b) {
                    return Integer.compare(a.getLicznik(), b.getLicznik());
                }
            });
            return new ArrayList<Numerek>(kopia.subList(0, ile));
        }
    }

    static long pomnoz(ArrayList<Numerek> lista) {
        long wynik = 1;
        for (Numerek n : lista) {
            wynik = wynik * n.getId();
        }
        return wynik;
    }

    public static void main(String[] args) throws Exception {
        Magazyn magazyn = new Magazyn();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNext()) {
            magazyn.dodaj(Long.parseLong(skaner.next()));
        }
        skaner.close();

        System.out.println("Odpowiedz 1: " + pomnoz(magazyn.najczestsze(3)));
        System.out.println("Odpowiedz 2: " + pomnoz(magazyn.najrzadsze(3)));
    }
}