package org.firstinspires.ftc.teamcode.robot.shooterLookup;

import org.firstinspires.ftc.teamcode.juniperlib.util.InterpLUT;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Linear_InterpLUT implements InterpLUT<shooterPair> {
    private ArrayList<shooterPair> values;

    @Override
    public void addPoint(shooterPair point) {
        values.add(point);
        values.sort(Comparator.comparing(shooterPair::getInput));
    }

    @Override
    public void addPoint(shooterPair... points) {
        for (shooterPair p : points) {
            values.add(p);
        }
        values.sort(Comparator.comparing(shooterPair::getInput));
    }

    @Override
    public double calculateValue(double in) {
        if (!validInput(in)) return 0.0;

        Comparator<shooterPair> comp = Comparator.comparing(shooterPair::getInput);
        shooterPair temp = new shooterPair(in, 0);
        int i = Collections.binarySearch(values, temp, comp);

        if (i < 0) {
            shooterPair below = values.get(-i - 2), above = values.get(-i - 1);

            double step = (in - below.getInput()) / (above.getInput() - below.getInput());
            double delta = above.getOutput() - below.getOutput();

            return (step * delta) + below.getOutput();
        }

        //exact point
        return values.get(i).getOutput();
    }

    @Override
    public boolean validInput(double in) {
        return (in >= values.get(0).getInput())
                && (in <= values.get(values.size() - 1).getInput());
    }

    @Override
    public ArrayList<shooterPair> getPoints() {
        return values;
    }
}
