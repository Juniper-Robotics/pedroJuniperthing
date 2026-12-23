package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.turret;

import java.util.ArrayList;

public class Turret extends Feature {

    private final double posPerDegree = turret.posPer90 / 90.0;
    private final Servo left;
    private final Servo right;

    public Turret(HardwareMap map) {
        super("turret", new ArrayList<>());
        left = map.get(Servo.class, turret.LEFT_SERVO);
        right = map.get(Servo.class, turret.RIGHT_SERVO);
    }

    public void init(double targetAngle) {
        setTargetAngle(targetAngle);
    }

    @Override
    public void updateCall() {

    }

    public void setTargetAngle(double degrees) {
        double position = angleToPos(degrees);
        left.setPosition(position);
        right.setPosition(position);
    }

    //    public double aimAt(double robotX, double robotY, double heading, double goalX, double goalY) {
//        double dx = goalX - robotX;
//        double dy = goalY - robotY;
//        if (dx == 0 && dy == 0) {
//            return Math.toDegrees(Utils.angleWrap(Math.toRadians(posToAngle(getPosition()))));
//        }
//
//        double bearing = Math.atan2(dy, dx);
//        double clockwiseDegrees = Math.toDegrees(Utils.angleWrap(heading - bearing));
//        setTargetAngle(clockwiseDegrees);
//        return clockwiseDegrees;
//    }

    public void aimAt(double dx, double dy, double headingRad) {
        double theta = Math.atan2(dy, dx);
        double target = Math.toDegrees(Utils.angleWrap(headingRad - theta));
        setTargetAngle(target);
    }

    public double getPosition() {
        return left.getPosition();
    }


    public double posToAngle(double pos) {
        return Double.NaN; //TODO: fix logic
    }

    public double angleToPos(double degrees) {
        // NEEDS TO DO
        if ((degrees * posPerDegree) + turret.FRONT > 1.0) {
            degrees -= 360;
        }

        double pos = (degrees * posPerDegree) + turret.FRONT;
        return Utils.minMaxClip(pos, 0.0, 1.0);
    }

}
