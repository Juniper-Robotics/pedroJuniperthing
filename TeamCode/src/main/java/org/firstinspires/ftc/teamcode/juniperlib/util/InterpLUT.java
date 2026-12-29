package org.firstinspires.ftc.teamcode.juniperlib.util;

import java.util.ArrayList;
import java.util.List;


public interface InterpLUT<R, T> {
    class Point<R, T> {
        public final R in;
        public final T out;

        public Point(R in, T out) {
            this.in = in;
            this.out = out;
        }

        public R getIN() {
            return in;
        }
        public T getOUT() {
            return out;
        }
    }

    void addPoint(Point<R, T> point);
    void addPoint(Point<R, T>... points);
    T calculateValue(R in);
    boolean validInput(R in);

    List<Point<R, T>> getPoints();
}
