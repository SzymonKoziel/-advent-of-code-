import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Instruction> program = Instruction.parse(Path.of("input.txt"));
        System.out.println("Part 1: " + new Part1().solve(program));
        System.out.println("Part 2: " + new Part2().solve(program));
    }
}

class Instruction {
    static final Pattern PATTERN = Pattern.compile(
            "acc = (?:acc \\+ (-?\\d+)|(-?\\d+) - acc)(?: if acc ([<>]) (-?\\d+))?");

    final boolean add;
    final long x;
    final char op;
    final long y;

    Instruction(boolean add, long x, char op, long y) {
        this.add = add;
        this.x = x;
        this.op = op;
        this.y = y;
    }

    static List<Instruction> parse(Path path) throws Exception {
        List<Instruction> result = new ArrayList<>();
        for (String line : Files.readAllLines(path)) {
            Matcher m = PATTERN.matcher(line.trim());
            if (!m.matches()) continue;
            boolean add = m.group(1) != null;
            long x = Long.parseLong(add ? m.group(1) : m.group(2));
            char op = m.group(3) == null ? 0 : m.group(3).charAt(0);
            long y = m.group(4) == null ? 0 : Long.parseLong(m.group(4));
            result.add(new Instruction(add, x, op, y));
        }
        return result;
    }

    boolean applies(long acc) {
        if (op == '<') return acc < y;
        if (op == '>') return acc > y;
        return true;
    }

    long apply(long acc) {
        if (!applies(acc)) return acc;
        return add ? acc + x : x - acc;
    }
}

class Part1 {
    long solve(List<Instruction> program) {
        long acc = 2026;
        for (Instruction in : program) {
            acc = in.apply(acc);
        }
        return acc;
    }
}

class Part2 {
    static final long INF = Long.MAX_VALUE / 4;

    long solve(List<Instruction> program) {
        List<long[]> set = new ArrayList<>();
        set.add(new long[]{2026, 2026});

        for (int i = program.size() - 1; i >= 0; i--) {
            Instruction in = program.get(i);

            List<long[]> moved = new ArrayList<>();
            for (long[] r : set) {
                if (in.add) {
                    moved.add(new long[]{r[0] - in.x, r[1] - in.x});
                } else {
                    moved.add(new long[]{in.x - r[1], in.x - r[0]});
                }
            }

            List<long[]> result = new ArrayList<>();
            if (in.op == 0) {
                result.addAll(moved);
            } else if (in.op == '<') {
                result.addAll(clip(moved, -INF, in.y - 1));
                result.addAll(clip(set, in.y, INF));
            } else {
                result.addAll(clip(moved, in.y + 1, INF));
                result.addAll(clip(set, -INF, in.y));
            }
            set = normalize(result);
        }

        long count = 0;
        for (long[] r : set) count += r[1] - r[0] + 1;
        return count;
    }

    static List<long[]> clip(List<long[]> set, long lo, long hi) {
        List<long[]> out = new ArrayList<>();
        for (long[] r : set) {
            long a = Math.max(r[0], lo);
            long b = Math.min(r[1], hi);
            if (a <= b) out.add(new long[]{a, b});
        }
        return out;
    }

    static List<long[]> normalize(List<long[]> in) {
        List<long[]> list = new ArrayList<>(in);
        list.sort((a, b) -> Long.compare(a[0], b[0]));
        List<long[]> out = new ArrayList<>();
        for (long[] r : list) {
            if (!out.isEmpty() && r[0] <= out.get(out.size() - 1)[1] + 1) {
                long[] last = out.get(out.size() - 1);
                last[1] = Math.max(last[1], r[1]);
            } else {
                out.add(new long[]{r[0], r[1]});
            }
        }
        return out;
    }
}