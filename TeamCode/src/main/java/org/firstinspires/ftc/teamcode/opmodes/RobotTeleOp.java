package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.robot.Robot;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.teleOp;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.transfer;

@TeleOp(name = "Robot TeleOp")
public class RobotTeleOp extends OpMode {
    private Robot robot;

    @Override
    public void init() {
        try {
            robot = new Robot(hardwareMap);
        } catch (IllegalArgumentException e) {
            telemetry.addData("Robot setup", e.getMessage());
            telemetry.update();
            requestOpModeStop();
            return;
        }

        robot.getDrive().setPose(new Pose(teleOp.START_X, teleOp.START_Y,
                Math.toRadians(teleOp.START_HEADING_DEGREES)));
        robot.bindIntake(() -> gamepad1.right_bumper);
        robot.bindCornerReloc(() -> gamepad1.back);
        robot.bindFlowerTake(() -> gamepad1.x);
        robot.bindReject(() -> gamepad1.b);
        robot.bindShoot(() -> gamepad1.y);
        robot.bindPrepShot(() -> gamepad2.right_bumper);
        robot.bindSwitchGoal(() -> gamepad2.y);
        robot.bindOffsetUp(() -> gamepad2.dpad_up);
        robot.bindOffsetDown(() -> gamepad2.dpad_down);
        robot.bindOffsetLeft(() -> gamepad2.dpad_left);
        robot.bindOffsetRight(() -> gamepad2.dpad_right);
        robot.init(true);

        telemetry.addLine("G1: Left stick drives, right stick turns. RB toggles intake.");
        telemetry.addLine("G1: Hold X for flower or B for reject. Y shoots.");
        telemetry.addData("G1 Back resets pose", "(%.0f, %.0f) in at %.0f degrees",
                teleOp.CORNER_X, teleOp.CORNER_Y, teleOp.CORNER_HEADING_DEGREES);
        telemetry.addLine("G2: RB manual prep, Y switches goal, D-pad adjusts aim.");
        telemetry.addLine("Turret tracks from the outer side of the selected goal.");
        telemetry.update();
    }

    @Override
    public void start() {
        if (robot != null) {
            robot.start();
        }
    }

    @Override
    public void loop() {
        if (robot == null) {
            return;
        }
        robot.getDrive().manual(-gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
        robot.update();
        telemetry.addData("Robot", robot.getState());
        telemetry.addData("Transfer", robot.getTransferState());
        telemetry.addData("Transfer current (A)", "%.2f live / %.2f collection peak",
                robot.getTransferCurrentAmps(), robot.getPeakCollectionCurrentAmps());
        telemetry.addData("Transfer current limit (A)", "%.1f", transfer.CURRENT_ALERT_AMPS);
        telemetry.addData("Transfer overcurrent", robot.isTransferOverCurrent() ? "Active" : "Clear");
        telemetry.addData("Intake cutoff", robot.isCollectionCutoff() ? "Tripped" : "Ready");
        if (robot.isCollectionCutoff()) {
            telemetry.addLine("Transfer overcurrent. Release RB and X to reset.");
        }
        Pose pose = robot.getDrive().pose();
        Pose goal = robot.getGoalPose();
        telemetry.addData("Robot pose", "(%.2f, %.2f), %.1f deg",
                pose.x(), pose.y(), Math.toDegrees(pose.heading()));
        telemetry.addData("Selected goal", "(%.2f, %.2f)", goal.x(), goal.y());
        telemetry.addData("Goal distance (in)", "%.1f",
                Math.hypot(goal.x() - pose.x(), goal.y() - pose.y()));
        telemetry.addData("Turret command", "%.3f", robot.getTurretPosition());
        telemetry.addData("Flywheel RPM (measured / target)", "%.0f / %.0f",
                robot.getShooterMeasuredRpm(), robot.getShooterTargetRpm());
        telemetry.update();
    }

    @Override
    public void stop() {
        if (robot != null) {
            robot.stop();
        }
    }
}
