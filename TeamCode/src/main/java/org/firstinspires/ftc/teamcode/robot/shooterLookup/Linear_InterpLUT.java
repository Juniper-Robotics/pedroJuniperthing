package org.firstinspires.ftc.teamcode.robot.shooterLookup;

import org.firstinspires.ftc.teamcode.juniperlib.util.InterpLUT;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Linear_InterpLUT implements InterpLUT<Double, Double> {
    private ArrayList<Point<Double, Double>> values;

    public Linear_InterpLUT() {
        values = new ArrayList<>();
    }

    @Override
    public void addPoint(Point<Double, Double> point) {
        values.add(point);
        values.sort(Comparator.comparing(Point::getIN));
    }

    @Override
    public void addPoint(Point<Double, Double>... points) {
        Collections.addAll(values, points);
        values.sort(Comparator.comparing(Point::getIN));
    }

    @Override
    public Double calculateValue(Double in) {
        if (!validInput(in)) return 0.0;

        Comparator<Point<Double, Double>> comp = Comparator.comparing(Point::getIN);
        Point<Double, Double> temp = new Point<>(in, 0.0);
        int i = Collections.binarySearch(values, temp, comp);

        if (i < 0) {
            Point<Double, Double> below = values.get(-i - 2), above = values.get(-i - 1);

            double step = (in - below.getIN()) / (above.getIN() - below.getIN());
            double delta = above.getOUT() - below.getOUT();

            return (step * delta) + below.getOUT();
        }

        //exact point
        return values.get(i).getOUT();
    }

    @Override
    public boolean validInput(Double in) {
        return (in >= values.get(0).getIN())
                && (in <= values.get(values.size() - 1).getIN());
    }

    @Override
    public List<Point<Double, Double>> getPoints() {
        return values;
    }
}
