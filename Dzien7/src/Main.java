import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;
import java.util.Set;

public class Main {

    static class Zbior {
        private final HashMap<String, String> rodzic = new HashMap<String, String>();
        private final HashMap<String, Double> ox = new HashMap<String, Double>();
        private final HashMap<String, Double> oy = new HashMap<String, Double>();

        private void dodaj(String n) {
            if (rodzic.containsKey(n) == false) {
                rodzic.put(n, n);
                ox.put(n, 0.0);
                oy.put(n, 0.0);
            }
        }

        public Set<String> nazwy() {
            return new HashSet<String>(rodzic.keySet());
        }

        public String znajdz(String n) {
            dodaj(n);
            String p = rodzic.get(n);
            if (p.equals(n)) {
                return n;
            }
            String r = znajdz(p);
            ox.put(n, ox.get(n) + ox.get(p));
            oy.put(n, oy.get(n) + oy.get(p));
            rodzic.put(n, r);
            return r;
        }

        public boolean razem(String a, String b) {
            return znajdz(a).equals(znajdz(b));
        }

        public double px(String n) {
            znajdz(n);
            return ox.get(n);
        }

        public double py(String n) {
            znajdz(n);
            return oy.get(n);
        }

        public boolean polacz(String a, String b, double dx, double dy) {
            String ra = znajdz(a);
            String rb = znajdz(b);
            if (ra.equals(rb)) {
                return false;
            }
            double nx = ox.get(b) + dx - ox.get(a);
            double ny = oy.get(b) + dy - oy.get(a);
            rodzic.put(ra, rb);
            ox.put(ra, nx);
            oy.put(ra, ny);
            return true;
        }
    }

    static class Srodek {
        public final String z;
        public final String a;
        public final String b;

        public Srodek(String z, String a, String b) {
            this.z = z;
            this.a = a;
            this.b = b;
        }
    }

    static class Mapa {
        private static final String POCZATEK = "#ORIGIN";
        private final Zbior zbior = new Zbior();
        private final ArrayList<Srodek> srodki = new ArrayList<Srodek>();

        public void dodaj(String linia) {
            String[] c = linia.trim().split("\\s+");
            if (c.length < 3) {
                return;
            }

            if (c[2].equals("at")) {
                String[] xy = c[3].split(",");
                zbior.polacz(c[0], POCZATEK, Double.parseDouble(xy[0]), Double.parseDouble(xy[1]));
            } else if (c[2].equals("between")) {
                srodki.add(new Srodek(c[0], c[3], c[5]));
            } else if (c[3].equals("from")) {
                String[] xy = c[2].split(",");
                zbior.polacz(c[0], c[4], Double.parseDouble(xy[0]), Double.parseDouble(xy[1]));
            }
        }

        public void rozwiaz() {
            boolean zmiana = true;
            while (zmiana) {
                zmiana = false;
                for (Srodek s : srodki) {
                    if (zbior.razem(s.a, s.b)) {
                        double dx = (zbior.px(s.b) - zbior.px(s.a)) / 2;
                        double dy = (zbior.py(s.b) - zbior.py(s.a)) / 2;
                        if (zbior.polacz(s.z, s.a, dx, dy)) {
                            zmiana = true;
                        }
                    }
                    if (zbior.razem(s.z, s.a)) {
                        double dx = zbior.px(s.z) - zbior.px(s.a);
                        double dy = zbior.py(s.z) - zbior.py(s.a);
                        if (zbior.polacz(s.b, s.z, dx, dy)) {
                            zmiana = true;
                        }
                    }
                    if (zbior.razem(s.z, s.b)) {
                        double dx = zbior.px(s.z) - zbior.px(s.b);
                        double dy = zbior.py(s.z) - zbior.py(s.b);
                        if (zbior.polacz(s.a, s.z, dx, dy)) {
                            zmiana = true;
                        }
                    }
                }
            }
        }

        public String gdzie(String nazwa) {
            if (zbior.razem(nazwa, POCZATEK) == false) {
                return "nie udalo sie znalezc";
            }
            double x = zbior.px(nazwa) - zbior.px(POCZATEK);
            double y = zbior.py(nazwa) - zbior.py(POCZATEK);
            return Math.round(x) + "," + Math.round(y);
        }

        public void rysuj(double x1, double x2, double y1, double y2, int szerokosc, int wysokosc) {
            ArrayList<double[]> punkty = new ArrayList<double[]>();
            for (String n : zbior.nazwy()) {
                if (n.equals(POCZATEK) == false && zbior.razem(n, POCZATEK)) {
                    double x = zbior.px(n) - zbior.px(POCZATEK);
                    double y = zbior.py(n) - zbior.py(POCZATEK);
                    if (x >= x1 && x <= x2 && y >= y1 && y <= y2) {
                        punkty.add(new double[] { x, y });
                    }
                }
            }

            char[][] plansza = new char[wysokosc][szerokosc];
            for (int i = 0; i < wysokosc; i++) {
                for (int j = 0; j < szerokosc; j++) {
                    plansza[i][j] = '.';
                }
            }

            for (double[] p : punkty) {
                int j = (int) ((p[0] - x1) / (x2 - x1 + 1) * szerokosc);
                int i = (int) ((p[1] - y1) / (y2 - y1 + 1) * wysokosc);
                plansza[i][j] = '#';
            }

            for (int i = 0; i < wysokosc; i++) {
                System.out.println(new String(plansza[i]));
            }
            System.out.println("punktow: " + punkty.size());
            System.out.println("x: " + x1 + " .. " + x2 + "   y: " + y1 + " .. " + y2);
            System.out.println();
        }
    }

    public static void main(String[] args) throws Exception {
        Mapa mapa = new Mapa();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNextLine()) {
            String linia = skaner.nextLine().trim();
            if (linia.length() > 0) {
                mapa.dodaj(linia);
            }
        }
        skaner.close();

        mapa.rozwiaz();

        System.out.println("Odpowiedz 1: " + mapa.gdzie("SHOVEL"));
        System.out.println("Odpowiedz 2 (lokacja X): " + mapa.gdzie("X"));
        System.out.println();

        mapa.rysuj(14200, 16600, 9400, 11200, 120, 60);
        mapa.rysuj(16500, 18300, 15800, 18100, 120, 60);
    }
}