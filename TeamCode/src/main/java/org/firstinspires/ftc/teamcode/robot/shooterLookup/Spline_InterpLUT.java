package org.firstinspires.ftc.teamcode.robot.shooterLookup;

import org.firstinspires.ftc.teamcode.juniperlib.util.InterpLUT;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Spline_InterpLUT implements InterpLUT<Double, Double> {
    private ArrayList<Point<Double, Double>> values;
    private ArrayList<Double> in, out, slope;

    public Spline_InterpLUT() {
        values = new ArrayList<>();
    }

    private void buildLUT() {
        ArrayList<Double> x = this.in, y = this.out;

        final int n = x.size();
        Double[] d = new Double[n - 1];
        Double[] m = new Double[n];

        for (int i = 0; i < n - 1; i++) {
            Double h = x.get(i + 1) - x.get(i);
            d[i] = (y.get(i + 1) - y.get(i)) / h;
        }

        m[0] = d[0];
        for (int i = 1; i < n - 1; i++) {
            m[i] = (d[i - 1] + d[i]) * 0.5f;
        }
        m[n - 1] = d[n - 2];

        for (int i = 0; i < n - 1; i++) {
            if (d[i] == 0f) { // successive Y values are equal
                m[i] = Double.valueOf(0f);
                m[i + 1] = Double.valueOf(0f);
            } else {
                double a = m[i] / d[i];
                double b = m[i + 1] / d[i];
                double h = Math.hypot(a, b);
                if (h > 9f) {
                    double t = 3f / h;
                    m[i] = t * a * d[i];
                    m[i + 1] = t * b * d[i];
                }
            }
        }

        in = x;
        out = y;
        slope = (ArrayList<Double>) Arrays.asList(m);
    }


    @Override
    public void addPoint(Point<Double, Double> point) {
        values.add(point);
        in.add(point.in);
        out.add(point.out);
        values.sort(Comparator.comparing(Point::getIN));
        Collections.sort(in);
        Collections.sort(out);

        if (values.size() > 1) buildLUT();
    }

    @Override
    public void addPoint(Point<Double, Double>... points) {
        for (Point<Double, Double> p : points) {
            values.add(p);
            in.add(p.in);
            out.add(p.out);
        }

        values.sort(Comparator.comparing(Point::getIN));
        Collections.sort(in);
        Collections.sort(out);

        if (values.size() > 1) buildLUT();
    }

    @Override
    public Double calculateValue(Double input) {
        if (!validInput(input)) {
            if (input <= in.get(0)) return out.get(0);
            int n = values.size() - 1;
            if (input >= in.get(n)) return out.get(n);

            return 0.0;
        }

        int i = 0;
        while (input > in.get(i + 1)) {
            i += 1;
            if (input == in.get(i)) {
                return out.get(i);
            }
        }

        double h = in.get(i + 1) - in.get(i);
        double t = (input - in.get(i)) / h;
        return ((out.get(i) * (1 + 2 * t)) + (h * slope.get(i) * t)) * (1 - t) * (1 - t)
                + (out.get(i + 1) * (3 - 2 * t)) + (h * slope.get(i + 1) * (t - 1) * t * t);
    }

    @Override
    public boolean validInput(Double in) {
        return (in > values.get(0).getIN())
                && (in < values.get(values.size() - 1).getIN());
    }

    @Override
    public List<Point<Double, Double>> getPoints() {
        return values;
    }
}
