package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot.subsystems.Blocker;
import org.firstinspires.ftc.teamcode.robot.subsystems.IntakeMotor;
import org.firstinspires.ftc.teamcode.robot.subsystems.Pivot;
import org.firstinspires.ftc.teamcode.robot.subsystems.TransferMotor;

@TeleOp
public class intakePivotTest extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        Pivot pivot = new Pivot(hardwareMap);
        IntakeMotor in = new IntakeMotor(hardwareMap);
        TransferMotor tr = new TransferMotor(hardwareMap);
        Blocker bl = new Blocker(hardwareMap);

        waitForStart();

        bl.setState(Blocker.STATE.ENGAGED);
        pivot.setState(Pivot.STATE.UP);
        in.setPower(0);
        tr.setPower(0);

        while (opModeIsActive()) {
            bl.update();
            pivot.update();
            in.update();
            tr.update();

            if (gamepad1.right_bumper) {
                in.setPower(1);
            } else if (gamepad1.left_bumper) {
                in.setPower(-1);
            } else {
                in.setPower(0);
            }

            if (gamepad1.right_trigger > 0.3) {
                tr.setPower(1);
            } else if (gamepad1.left_trigger > 0.3) {
                tr.setPower(-1);
            } else {
                tr.setPower(0.2);
            }

            if (gamepad1.dpadUpWasPressed()) {
                pivot.setState(Pivot.STATE.UP);
            } else if (gamepad1.dpadLeftWasPressed() || gamepad1.dpadRightWasPressed()) {
                pivot.setState(Pivot.STATE.INTAKE);
            } else if (gamepad1.dpadDownWasPressed()) {
                pivot.setState(Pivot.STATE.DOWN);
            }

            telemetry.addLine("PIVOT: \n dpad up = up \n dpad l/r = intake \n dpad down = down");
            telemetry.addLine("INTAKE (hold down): \n right bumper = forward \n left bumper = reverse");
            telemetry.addLine("TRANSFER (hold down): \n nothing = 0.2 \n right trigger = forward \n left trigger = reverse");
            telemetry.addLine("\nCURRENT STATE:");
            telemetry.addData(" transfer speed: ", tr.getPower());
            telemetry.addData(" intake speed: ", in.getPower());
            telemetry.addData(" pivot state: ", pivot.getStateNAME());
            telemetry.update();
        }
    }
}
