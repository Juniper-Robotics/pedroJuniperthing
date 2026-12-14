package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.Robot;

@Autonomous(name = "Two Tip")
public class two_tip extends OpMode {
    private enum Phase { DRIVING, COLLECTING, WAITING_TO_SHOOT, SHOOTING, DONE }

    private static final double PATH_TIMEOUT_SECONDS = 6.0;
    private static final double SHOT_TIMEOUT_SECONDS = 4.0;
    private static final double COLLECTION_DWELL_MS = 250.0;
    private static final double FLYWHEEL_TOLERANCE_RPM = 50.0;

    private final ElapsedTime timer = new ElapsedTime();
    private Robot robot;
    private Path[] paths;
    private int pathIndex = -1;
    private Phase phase = Phase.DONE;
    private boolean collect;
    private boolean shoot;
    private boolean sawShooting;
    private String status = "Ready";

    @Override
    public void init() {
        two_paths route = new two_paths();
        try {
            robot = new Robot(hardwareMap);
            robot.getDrive().setPose(route.startPose());
            robot.switchGoal();
            robot.bindFlowerTake(() -> collect);
            robot.bindShoot(() -> shoot);
            robot.bindShotSpeedReady(this::isFlywheelReady);
            robot.init(false);
        } catch (IllegalArgumentException e) {
            telemetry.addData("Robot setup", e.getMessage());
            telemetry.update();
            requestOpModeStop();
            return;
        }

        paths = new Path[] {route.path1(), route.path2(), route.path3(), route.path4(),
                route.path5(), route.path6(), route.path7()};
        telemetry.addLine("Two Tip ready. Aim target is the tipped hive.");
        telemetry.update();
    }

    @Override
    public void start() {
        if (paths != null) {
            robot.start();
            beginShot("Starting preload");
        }
    }

    @Override
    public void loop() {
        if (phase == Phase.DONE) {
            return;
        }

        robot.update();
        shoot = false;
        switch (phase) {
            case DRIVING:
                if (!robot.getDrive().isBusy()) {
                    if (isCollectionPath()) {
                        robot.getDrive().manual(0, 0, 0);
                        enter(Phase.COLLECTING, "Finish collecting on path " + (pathIndex + 1));
                    } else if (pathIndex == 3 || pathIndex == 5) {
                        beginShot(pathIndex == 3 ? "Score first flower" : "Score second flower");
                    } else {
                        startNextPath();
                    }
                } else if (timer.seconds() >= PATH_TIMEOUT_SECONDS) {
                    finish("Path " + (pathIndex + 1) + " timed out");
                }
                break;
            case COLLECTING:
                if (timer.milliseconds() >= COLLECTION_DWELL_MS) {
                    startNextPath();
                }
                break;
            case WAITING_TO_SHOOT:
                if (robot.getState() == Robot.State.REST && isFlywheelReady()) {
                    shoot = true;
                    enter(Phase.SHOOTING, status);
                } else if (timer.seconds() >= SHOT_TIMEOUT_SECONDS) {
                    finish("Shot preparation timed out: " + status);
                }
                break;
            case SHOOTING:
                Robot.State state = robot.getState();
                sawShooting |= state == Robot.State.SHOOTING;
                if (sawShooting && state == Robot.State.REST) {
                    startNextPath();
                } else if (timer.seconds() >= SHOT_TIMEOUT_SECONDS) {
                    finish("Shot timed out: " + status);
                }
                break;
            default:
                break;
        }

        telemetry.addData("Auto", status);
        telemetry.addData("Robot", robot.getState());
        telemetry.addData("Flywheel RPM (measured / target)", "%.0f / %.0f",
                robot.getShooterMeasuredRpm(), robot.getShooterTargetRpm());
        telemetry.update();
    }

    private boolean isFlywheelReady() {
        double target = robot.getShooterTargetRpm();
        double measured = robot.getShooterMeasuredRpm();
        return target > 0 && Math.abs(measured - target) <= FLYWHEEL_TOLERANCE_RPM;
    }

    private boolean isCollectionPath() {
        return pathIndex == 1 || pathIndex == 4;
    }

    private void beginShot(String description) {
        collect = false;
        sawShooting = false;
        robot.getDrive().manual(0, 0, 0);
        enter(Phase.WAITING_TO_SHOOT, description);
    }

    private void startNextPath() {
        pathIndex++;
        if (pathIndex >= paths.length) {
            finish("Route complete");
            return;
        }
        // Deploy as the robot leaves the preload shot, before reaching the first flower.
        collect = pathIndex == 0 || isCollectionPath();
        robot.getDrive().follow(paths[pathIndex]);
        enter(Phase.DRIVING, "Path " + (pathIndex + 1));
    }

    private void enter(Phase next, String description) {
        phase = next;
        status = description;
        timer.reset();
    }

    private void finish(String description) {
        enter(Phase.DONE, description);
        robot.stop();
    }

    @Override
    public void stop() {
        if (robot != null && robot.getState() != Robot.State.STOPPED) {
            robot.stop();
        }
    }
}

class two_paths {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56.8511, 8, 90);
    private final Pose path1 = poseFactory.of(23.4869, 48.4265, 180);
    private final Pose path1Control1 = poseFactory.of(54.3295, 35.2388, 0);
    private final Pose point2Start = poseFactory.of(23.4869, 48.4265, 180);
    private final Pose point2 = poseFactory.of(13.196, 47.6602, 180);
    private final Pose point3 = poseFactory.of(23.414, 47.7439, -179.5308);
    private final Pose point4Start = poseFactory.of(23.414, 47.7439, 180);
    private final Pose point4 = poseFactory.of(46.8732, 119.0789, 90);
    private final Pose point4Control1 = poseFactory.of(36.3935, 55.7225, 0);
    private final Pose point4Control2 = poseFactory.of(17.4374, 101.8588, 0);
    private final Pose point5Start = poseFactory.of(46.8732, 119.0789, 90);
    private final Pose point5 = poseFactory.of(46.71, 130.0745, 90);
    private final Pose point6 = poseFactory.of(46.6838, 119.2542, 89.8612);
    private final Pose point7 = poseFactory.of(8.8817, 121.0069, 90);
    private final Pose point7Control1 = poseFactory.of(26.9246, 123.1351, 0);

    public Pose startPose() {
        return start;
    }

    public Path path1() { // shoot before taking this path
        return Paths.curve(start, path1Control1, path1).linear(start, path1);
    }

    public Path path2() { // wait after going in
        return Paths.line(point2Start, point2).linear(point2Start, point2);
    }

    public Path path3() {
        return Paths.line(point2, point3).reverseTangent();
    }

    public Path path4() {
        return Paths.curve(point4Start, point4Control1, point4Control2, point4).linear(point4Start, point4);
    }

    public Path path5() { // shoot before taking this path, wait after going in
        return Paths.line(point5Start, point5).linear(point5Start, point5);
    }

    public Path path6() {
        return Paths.line(point5, point6).reverseTangent();
    }

    public Path path7() { // shoot before taking this final path
        return Paths.curve(point6, point7Control1, point7).constant(point7);
    }
}
