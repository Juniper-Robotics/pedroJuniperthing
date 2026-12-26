package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nMotor;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class IntakeMotor extends Feature {

    private final nMotor m;
    public IntakeMotor (HardwareMap map) {
        super("intake motor", new ArrayList<>());

        m = new nMotor(RobotConstants.intake.motor.NAME, map);
        m.setCurrentUnit(CurrentUnit.AMPS);
        m.setCurrentAlert(RobotConstants.intake.motor.STALL_ALERT);
        hw.add(m);
    }

    @Override
    protected void updateCall() {

    }

    public void setPower(double n) {
        m.setPower(Utils.minMaxClip(n, -1, 1));
    }
    public double getPower() {
        return m.getPower();
    }
    public double getCurrent() {
        return m.getCurrent();
    }
    public boolean aboveCurrentAlert() {
        return m.aboveCurrentAlert();
    }
}
