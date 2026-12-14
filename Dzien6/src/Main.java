import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Scanner;

public class Main {

    static class Siatka {
        private final HashMap<Long, HashSet<Long>> sasiedzi = new HashMap<Long, HashSet<Long>>();

        private HashSet<Long> pobierz(long id) {
            if (sasiedzi.containsKey(id) == false) {
                sasiedzi.put(id, new HashSet<Long>());
            }
            return sasiedzi.get(id);
        }

        public void polacz(long a, long b) {
            pobierz(a).add(b);
            pobierz(b).add(a);
        }

        public ArrayList<Long> rogi() {
            ArrayList<Long> wynik = new ArrayList<Long>();
            for (Long id : sasiedzi.keySet()) {
                if (sasiedzi.get(id).size() == 2) {
                    wynik.add(id);
                }
            }
            return wynik;
        }

        public HashMap<Long, Integer> odleglosci(long start) {
            HashMap<Long, Integer> odl = new HashMap<Long, Integer>();
            LinkedList<Long> kolejka = new LinkedList<Long>();
            odl.put(start, 0);
            kolejka.add(start);

            while (kolejka.isEmpty() == false) {
                long x = kolejka.removeFirst();
                for (Long s : sasiedzi.get(x)) {
                    if (odl.containsKey(s) == false) {
                        odl.put(s, odl.get(x) + 1);
                        kolejka.add(s);
                    }
                }
            }
            return odl;
        }

        public long srodek() {
            ArrayList<Long> rogi = rogi();
            ArrayList<HashMap<Long, Integer>> wszystkieOdl = new ArrayList<HashMap<Long, Integer>>();
            for (Long r : rogi) {
                wszystkieOdl.add(odleglosci(r));
            }

            long najlepszy = -1;
            int najmniejszeMax = Integer.MAX_VALUE;

            for (Long id : sasiedzi.keySet()) {
                int max = 0;
                for (HashMap<Long, Integer> odl : wszystkieOdl) {
                    int d = odl.get(id);
                    if (d > max) {
                        max = d;
                    }
                }
                if (max < najmniejszeMax) {
                    najmniejszeMax = max;
                    najlepszy = id;
                }
            }
            return najlepszy;
        }

        public HashMap<Long, int[]> wspolrzedneLokalne() {
            int n = (int) Math.round(Math.sqrt(sasiedzi.size()));
            ArrayList<Long> rogi = rogi();

            long c0 = rogi.get(0);
            HashMap<Long, Integer> odl0 = odleglosci(c0);

            long c1 = -1;
            for (Long r : rogi) {
                if (odl0.get(r) == n - 1) {
                    c1 = r;
                    break;
                }
            }
            HashMap<Long, Integer> odl1 = odleglosci(c1);

            HashMap<Long, int[]> wynik = new HashMap<Long, int[]>();
            for (Long id : sasiedzi.keySet()) {
                int d0 = odl0.get(id);
                int d1 = odl1.get(id);
                int u = (d0 - d1 + n - 1) / 2;
                int v = (d0 + d1 - (n - 1)) / 2;
                wynik.put(id, new int[] { u, v });
            }
            return wynik;
        }
    }

    static class Zespolona {
        public final double re;
        public final double im;

        public Zespolona(double re, double im) {
            this.re = re;
            this.im = im;
        }

        public Zespolona plus(Zespolona o) {
            return new Zespolona(re + o.re, im + o.im);
        }

        public Zespolona minus(Zespolona o) {
            return new Zespolona(re - o.re, im - o.im);
        }

        public Zespolona razy(Zespolona o) {
            return new Zespolona(re * o.re - im * o.im, re * o.im + im * o.re);
        }

        public Zespolona dzielone(Zespolona o) {
            double m = o.re * o.re + o.im * o.im;
            return new Zespolona((re * o.re + im * o.im) / m, (im * o.re - re * o.im) / m);
        }

        public double odlegloscOd(Zespolona o) {
            double a = re - o.re;
            double b = im - o.im;
            return Math.sqrt(a * a + b * b);
        }
    }

    static class Ustawiacz {
        private final HashMap<Long, int[]> lokalne;

        public Ustawiacz(HashMap<Long, int[]> lokalne) {
            this.lokalne = lokalne;
        }

        private Zespolona lok(long id, int znak) {
            int[] p = lokalne.get(id);
            return new Zespolona(p[0], znak * p[1]);
        }

        public long[] gdzie(long szukany, Zespolona r1, Zespolona r2, Zespolona r3) {
            int[] znaki = { 1, -1 };
            for (int znak : znaki) {
                Zespolona l1 = lok(1, znak);
                Zespolona l2 = lok(2, znak);
                Zespolona l3 = lok(3, znak);

                Zespolona w = r2.minus(r1).dzielone(l2.minus(l1));
                Zespolona przewidziane3 = r1.plus(w.razy(l3.minus(l1)));

                if (przewidziane3.odlegloscOd(r3) < 0.001) {
                    Zespolona wynik = r1.plus(w.razy(lok(szukany, znak).minus(l1)));
                    return new long[] { Math.round(wynik.re), Math.round(wynik.im) };
                }
            }
            return null;
        }
    }

    public static void main(String[] args) throws Exception {
        Siatka siatka = new Siatka();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();
            if (linia.length() == 0) {
                continue;
            }
            int kreska = linia.indexOf('-');
            long a = Long.parseLong(linia.substring(0, kreska).trim());
            String reszta = linia.substring(kreska + 1);
            String[] czesci = reszta.split(",");
            for (int i = 0; i < czesci.length; i++) {
                String t = czesci[i].trim();
                if (t.length() > 0) {
                    siatka.polacz(a, Long.parseLong(t));
                }
            }
        }
        skaner.close();

        System.out.println("Odpowiedz 1: " + siatka.srodek());

        Ustawiacz ustawiacz = new Ustawiacz(siatka.wspolrzedneLokalne());
        long[] wynik = ustawiacz.gdzie(2026,
                new Zespolona(47, 30),
                new Zespolona(29, 59),
                new Zespolona(56, 35));

        if (wynik == null) {
            System.out.println("Odpowiedz 2: nie udalo sie dopasowac");
        } else {
            System.out.println("Odpowiedz 2: " + wynik[0] + "," + wynik[1]);
        }
    }
}