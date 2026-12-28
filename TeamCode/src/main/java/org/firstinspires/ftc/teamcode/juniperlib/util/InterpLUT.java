package org.firstinspires.ftc.teamcode.juniperlib.util;

import java.util.ArrayList;

public interface InterpLUT<T> {
    void addPoint(T point);
    void addPoint(T... points);
    double calculateValue(double in);
    boolean validInput(double in);

    ArrayList<T> getPoints();
}
