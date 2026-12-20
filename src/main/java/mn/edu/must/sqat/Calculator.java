package mn.edu.must.sqat;

/**
 * Лаб 15 — Энгийн тооны машин.
 *
 * <p>Эхлэлийн код: add, subtract бэлэн байгаа.
 * PR #1-ээр multiply, divide-ыг тесттэй нь хамт нэмнэ.</p>
 */
public final class Calculator {

    /** Хоёр тооны нийлбэр. */
    public int add(int a, int b) {
        return a + b;
    }

    /** Хоёр тооны ялгавар. */
    public int subtract(int a, int b) {
        return a - b;
    }

    /**
     * Хоёр тооны үржвэр.
     *
     * @throws ArithmeticException үр дүн int-ийн мужаас хэтэрвэл (чимээгүй overflow-ийн оронд)
     */
    public int multiply(int a, int b) {
        return Math.multiplyExact(a, b);
    }

    /**
     * Бүхэл хуваалт: үр дүн 0 руу таслагдана (divide(-7, 2) == -3, -4 биш).
     *
     * @throws IllegalArgumentException b == 0 үед
     * @throws ArithmeticException      divide(Integer.MIN_VALUE, -1) — үр дүн int-д багтахгүй
     */
    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("0-д хуваах боломжгүй");
        }
        if (a == Integer.MIN_VALUE && b == -1) {
            throw new ArithmeticException("int overflow: Integer.MIN_VALUE / -1");
        }
        return a / b;
    }

    /** a нь b-ийн хэдэн хувь болохыг буцаана; b == 0 үед 0. */
    public double percentOf(int a, int b) {
        if (b == 0) {
            return 0;
        }
        return a * 100.0 / b;
    }
}
