package org.firstinspires.ftc.teamcode.robot.shooterLookup;

public class DATA {

    public final double x, y, rpm, hood;

    public DATA (double x, double y, double rpm, double hood) {
        this.x = x;
        this.y = y;
        this.rpm = rpm;
        this.hood = hood;
    }
    public DATA (double x, double y, double rpm) {
        this.x = x;
        this.y = y;
        this.rpm = rpm;
        this.hood = 0;
    }

    public shooterPair xRPM() {
        return new shooterPair(x, rpm);
    }
    public shooterPair yRPM() {
        return new shooterPair(y, rpm);
    }
}

