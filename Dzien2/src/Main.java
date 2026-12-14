import java.io.File;
import java.util.Scanner;

public class Main {

    static class Trasa {
        private final String kolory = "roygbv";

        public int ileKolorow() {
            return kolory.length();
        }

        public int numerKoloru(char kolor) {
            return kolory.indexOf(kolor);
        }

        public char kolorNumer(int numer) {
            return kolory.charAt(numer);
        }
    }

    static class Robot {
        private final Trasa trasa;
        private int pozycja;
        private long przejechane;

        public Robot(Trasa trasa) {
            this.trasa = trasa;
            this.pozycja = 0;
            this.przejechane = 0;
        }

        public void idzDo(char kolor) {
            int cel = trasa.numerKoloru(kolor);
            if (cel == -1) {
                return;
            }

            int odleglosc = cel - pozycja;
            while (odleglosc <= 0) {
                odleglosc = odleglosc + trasa.ileKolorow();
            }

            przejechane = przejechane + odleglosc;
            pozycja = cel;
        }

        public int getPozycja() {
            return pozycja;
        }

        public long getPrzejechane() {
            return przejechane;
        }
    }

    static class Program {
        private final Trasa trasa;
        private final String tekst;
        private final int[] ile;

        public Program(Trasa trasa, String tekst) {
            this.trasa = trasa;
            this.tekst = tekst;
            this.ile = new int[trasa.ileKolorow()];
            for (int i = 0; i < tekst.length(); i++) {
                int numer = trasa.numerKoloru(tekst.charAt(i));
                if (numer != -1) {
                    ile[numer]++;
                }
            }
        }

        public long czesc1() {
            Robot robot = new Robot(trasa);
            for (int i = 0; i < tekst.length(); i++) {
                robot.idzDo(tekst.charAt(i));
            }
            return robot.getPrzejechane();
        }

        public long czesc2() {
            Robot robot = new Robot(trasa);
            int zostalo = 0;
            for (int i = 0; i < ile.length; i++) {
                zostalo = zostalo + ile[i];
            }

            while (zostalo > 0) {
                int najlepszy = -1;
                int najdalej = -1;

                for (int i = 0; i < ile.length; i++) {
                    if (ile[i] > 0) {
                        int odleglosc = i - robot.getPozycja();
                        while (odleglosc <= 0) {
                            odleglosc = odleglosc + trasa.ileKolorow();
                        }
                        if (odleglosc > najdalej) {
                            najdalej = odleglosc;
                            najlepszy = i;
                        }
                    }
                }

                robot.idzDo(trasa.kolorNumer(najlepszy));
                ile[najlepszy]--;
                zostalo--;
            }

            return robot.getPrzejechane();
        }
    }

    public static void main(String[] args) throws Exception {
        StringBuilder budowniczy = new StringBuilder();

        Scanner skaner = new Scanner(new File("input.txt"));
        while (skaner.hasNext()) {
            budowniczy.append(skaner.next());
        }
        skaner.close();

        Program program = new Program(new Trasa(), budowniczy.toString());

        System.out.println("Odpowiedz 1: " + program.czesc1());
        System.out.println("Odpowiedz 2: " + program.czesc2());
    }
}