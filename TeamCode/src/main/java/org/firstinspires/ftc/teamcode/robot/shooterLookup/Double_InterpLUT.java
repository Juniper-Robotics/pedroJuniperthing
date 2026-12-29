package org.firstinspires.ftc.teamcode.robot.shooterLookup;

import org.firstinspires.ftc.teamcode.juniperlib.util.InterpLUT;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Double_InterpLUT implements InterpLUT<coord, Double> {

    private ArrayList<Point<coord, Double>> values;
    private Linear_InterpLUT low_y, high_y;
    private double bottom = 0.0, top = 0.0;
    private boolean built = false;

    public Double_InterpLUT() {
        values = new ArrayList<>();
    }

    public void buildLUT(boolean twoRows) {
        if (!twoRows) throw new IllegalArgumentException("yeah i'm not dealing with this yet");

        double y0 = values.get(0).in.y;
        Double y1 = null;
        for (Point<coord, Double> p : values) {
            if (Math.abs(p.in.y - y0) > 0.03) {
                y1 = p.in.y;
                break;
            }
        }

        if (y1 == null) throw new IllegalArgumentException("yo so the values should be more than 0.03 apart");

        low_y = new Linear_InterpLUT();
        high_y = new Linear_InterpLUT();
        boolean y0Lower = y0 < y1;

        for (Point<coord, Double> point : values) {
            if (Math.abs(point.in.y - y0) <= 0.03) {
                if (y0Lower) {
                    low_y.addPoint(new Point<>(point.in.x, point.out));
                } else {
                    high_y.addPoint(new Point<>(point.in.x, point.out));
                }
            } else if (Math.abs(point.in.y - y1) <= 0.03) {
                if (!y0Lower) {
                    low_y.addPoint(new Point<>(point.in.x, point.out));
                } else {
                    high_y.addPoint(new Point<>(point.in.x, point.out));
                }
            } else {
                throw new IllegalArgumentException("yo so the values should be more than 0.03 apart");
            }
        }

        bottom = y0Lower ? y0 : y1;
        top = y0Lower ? y1 : y0;

        built = true;
    }

    @Override
    public void addPoint(Point<coord, Double> point) {
        values.add(point);
    }

    @Override
    public void addPoint(Point<coord, Double>... points) {
        Collections.addAll(values, points);
    }

    @Override
    public Double calculateValue(coord in) {
        if (!built || !validInput(in)) return -1.0;

        double x = in.x, low = low_y.calculateValue(x), high = high_y.calculateValue(x);

        double delta = (high - low) / (top - bottom);
        double step = (in.y - bottom) / (top - bottom);

        return (delta * step) + low;
    }

    @Override
    public boolean validInput(coord in) {
        return ((in.y >= bottom) && (in.y <= top)) // y validation
                && (low_y.validInput(in.x) && high_y.validInput(in.x)) // x validation
                ;
    }

    @Override
    public List<Point<coord, Double>> getPoints() {
        return values;
    }
}
