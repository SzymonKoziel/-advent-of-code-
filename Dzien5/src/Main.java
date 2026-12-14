import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Scanner;

public class Main {

    static abstract class Przycisk {
        public abstract long nacisnij(long x);
    }

    static class Dopisz extends Przycisk {
        private final String a;

        public Dopisz(String a) {
            this.a = a;
        }

        public long nacisnij(long x) {
            if (x == 0) {
                return Long.parseLong(a);
            }
            return Long.parseLong(x + a);
        }
    }

    static class Razy extends Przycisk {
        private final long a;

        public Razy(long a) {
            this.a = a;
        }

        public long nacisnij(long x) {
            return x * a;
        }
    }

    static class Podziel extends Przycisk {
        private final long a;

        public Podziel(long a) {
            this.a = a;
        }

        public long nacisnij(long x) {
            return x / a;
        }
    }

    static class Zamien extends Przycisk {
        private final String a;
        private final String b;

        public Zamien(String a, String b) {
            this.a = a;
            this.b = b;
        }

        public long nacisnij(long x) {
            return Long.parseLong(("" + x).replace(a, b));
        }
    }

    static class Osemkowy extends Przycisk {
        public long nacisnij(long x) {
            return Long.parseLong(Long.toOctalString(x));
        }
    }

    static class Backspace extends Przycisk {
        public long nacisnij(long x) {
            return x / 10;
        }
    }

    static class Mikrofalowka {
        private final ArrayList<Przycisk> przyciski = new ArrayList<Przycisk>();

        public void dodaj(String napis) {
            String t = napis.replace("[", "").replace("]", "").trim();
            if (t.length() == 0) {
                return;
            }

            if (t.equals("oct")) {
                przyciski.add(new Osemkowy());
            } else if (t.equals("bksp")) {
                przyciski.add(new Backspace());
            } else if (t.contains("->")) {
                String[] czesci = t.split("->");
                przyciski.add(new Zamien(czesci[0], czesci[1]));
            } else if (t.startsWith("*")) {
                przyciski.add(new Razy(Long.parseLong(t.substring(1))));
            } else if (t.startsWith("/")) {
                przyciski.add(new Podziel(Long.parseLong(t.substring(1))));
            } else {
                przyciski.add(new Dopisz(t));
            }
        }

        public long sumaOsiagalnych(int ileNacisniec) {
            HashSet<Long> wszystkie = new HashSet<Long>();
            HashSet<Long> obecne = new HashSet<Long>();
            wszystkie.add(0L);
            obecne.add(0L);

            for (int runda = 0; runda < ileNacisniec; runda++) {
                HashSet<Long> nowe = new HashSet<Long>();
                for (Long x : obecne) {
                    for (Przycisk p : przyciski) {
                        nowe.add(p.nacisnij(x));
                    }
                }
                wszystkie.addAll(nowe);
                obecne = nowe;
            }

            long suma = 0;
            for (Long x : wszystkie) {
                suma = suma + x;
            }
            return suma;
        }

        public long sumaWszystkich(long limit) {
            HashSet<Long> odwiedzone = new HashSet<Long>();
            LinkedList<Long> kolejka = new LinkedList<Long>();
            odwiedzone.add(0L);
            kolejka.add(0L);

            while (kolejka.isEmpty() == false) {
                long x = kolejka.removeFirst();
                for (Przycisk p : przyciski) {
                    long wynik;
                    try {
                        wynik = p.nacisnij(x);
                    } catch (NumberFormatException e) {
                        continue;
                    }
                    if (wynik < 0 || wynik > limit) {
                        continue;
                    }
                    if (odwiedzone.contains(wynik) == false) {
                        odwiedzone.add(wynik);
                        kolejka.add(wynik);
                    }
                }
            }

            long suma = 0;
            for (Long x : odwiedzone) {
                suma = suma + x;
            }
            return suma;
        }
    }

    public static void main(String[] args) throws Exception {
        Mikrofalowka mikrofalowka = new Mikrofalowka();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNext()) {
            mikrofalowka.dodaj(skaner.next());
        }
        skaner.close();

        System.out.println("Odpowiedz 1: " + mikrofalowka.sumaOsiagalnych(3));
        System.out.println("Odpowiedz 2: " + mikrofalowka.sumaWszystkich(9999));
    }
}