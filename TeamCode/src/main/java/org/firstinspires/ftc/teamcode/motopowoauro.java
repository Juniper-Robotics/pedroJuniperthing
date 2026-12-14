package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Autonomous(name = "Motor Power Auto")
public class motopowoauro extends LinearOpMode {
    private static final long DRIVE_TIME_MS = 2_000;

    @Override
    public void runOpMode() throws InterruptedException {
        DcMotor frontLeft = hardwareMap.get(DcMotor.class, "fl");
        DcMotor frontRight = hardwareMap.get(DcMotor.class, "fr");
        DcMotor backLeft = hardwareMap.get(DcMotor.class, "bl");
        DcMotor backRight = hardwareMap.get(DcMotor.class, "br");
        frontLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        backLeft.setDirection(DcMotorSimple.Direction.REVERSE);
        frontRight.setDirection(DcMotorSimple.Direction.FORWARD);
        backRight.setDirection(DcMotorSimple.Direction.FORWARD);

        DcMotor[] drive = {frontLeft, frontRight, backLeft, backRight};
        for (DcMotor motor : drive) {
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        }

        waitForStart();
        if (!opModeIsActive()) {
            return;
        }

        try {
            for (DcMotor motor : drive) {
                motor.setPower(1.0);
            }
            sleep(DRIVE_TIME_MS);
        } finally {
            for (DcMotor motor : drive) {
                motor.setPower(0.0);
            }
        }
    }
}
