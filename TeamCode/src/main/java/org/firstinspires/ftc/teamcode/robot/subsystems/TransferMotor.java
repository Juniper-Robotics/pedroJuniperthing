package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Feature;
import org.firstinspires.ftc.teamcode.juniperlib.util.Utils;
import org.firstinspires.ftc.teamcode.juniperlib.wrappers.nMotor;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;

public class TransferMotor extends Feature {
    private final nMotor m;

    public TransferMotor (HardwareMap map) {
        super("transfer motor", new ArrayList<>());

        m = new nMotor(RobotConstants.transfer.MOTOR_NAME, map);
        m.setDirection(DcMotorSimple.Direction.REVERSE);
        m.setCurrentUnit(CurrentUnit.AMPS);
        m.setCurrentAlert(RobotConstants.transfer.CURRENT_ALERT_AMPS);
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
    public double getCurrentAmps() {
        return m.getCurrent();
    }
    public boolean aboveCurrentAlert() {
        return m.aboveCurrentAlert();
    }
}
