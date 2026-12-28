package org.firstinspires.ftc.teamcode.robot.shooterLookup;

public class shooterPair {
    public final double in, out;

    public shooterPair (double in, double out) {
        this.in = in;
        this.out = out;
    }

    public double getInput() {
        return in;
    }
    public double getOutput() {
        return out;
    }
}
