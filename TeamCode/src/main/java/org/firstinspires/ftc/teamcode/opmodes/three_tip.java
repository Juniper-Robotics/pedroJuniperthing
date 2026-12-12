package org.firstinspires.ftc.teamcode.opmodes;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.robot.Robot;

@Autonomous(name = "Three Tip")
public class three_tip extends OpMode {
    private enum Phase { WAITING_TO_SHOOT, SHOT_REQUESTED, DRIVING, DONE }
    private enum Collection { OFF, FLOWER, INTAKE }

    private static final double PATH_TIMEOUT_SECONDS = 6.0;
    private static final double SHOT_TIMEOUT_SECONDS = 4.0;

    private final ElapsedTime phaseTimer = new ElapsedTime();
    private Robot robot;
    private RouteStep[] route;
    private int stepIndex = -1;
    private Phase phase = Phase.DONE;
    private boolean flowerRequested;
    private boolean intakeToggle;
    private boolean shotRequested;
    private boolean shotStarted;
    private String status = "Ready";

    @Override
    public void init() {
        ThreeTipPaths paths = new ThreeTipPaths();
        try {
            robot = new Robot(hardwareMap);
            robot.getDrive().setPose(paths.startPose());
            robot.switchGoal();
            robot.bindFlowerTake(() -> flowerRequested);
            robot.bindIntake(() -> intakeToggle);
            robot.bindShoot(() -> shotRequested);
            robot.init(false);
        } catch (IllegalArgumentException e) {
            telemetry.addData("Robot setup", e.getMessage());
            telemetry.update();
            requestOpModeStop();
            return;
        }

        route = new RouteStep[] {
                new RouteStep("Approach first flower", paths.firstflower(), Collection.OFF, false),
                new RouteStep("Collect first flower", paths.firstflowerintake(), Collection.FLOWER, false),
                new RouteStep("Cross to second flower and score", paths.secondhalfflowerout(), Collection.OFF, true),
                new RouteStep("Collect second flower", paths.intakesecondflower(), Collection.FLOWER, false),
                new RouteStep("Back out and score second flower", paths.reversesecondflower(), Collection.OFF, true),
                new RouteStep("Push partner preload", paths.partnerpreloadpush(), Collection.OFF, false),
                new RouteStep("Return to first side and score", paths.firstside(), Collection.OFF, true),
                new RouteStep("Collect from garden", paths.garden(), Collection.INTAKE, false),
                new RouteStep("Return from garden and score", paths.gardenshoot(), Collection.OFF, true),
                new RouteStep("Park", paths.park(), Collection.OFF, false)
        };
        telemetry.addLine("Ready for Three Tip. Aim target: tipped hive.");
        telemetry.update();
    }

    @Override
    public void start() {
        if (route != null) {
            robot.start();
            beginShot("Wait for flywheel before shooting preload");
        }
    }

    @Override
    public void loop() {
        if (phase == Phase.DONE) {
            return;
        }

        robot.update();
        intakeToggle = false;
        shotRequested = false;
        switch (phase) {
            case WAITING_TO_SHOOT:
                boolean preload = stepIndex < 0;
                double targetRpm = robot.getShooterTargetRpm();
                boolean flywheelReady = !preload
                        || (targetRpm > 0 && robot.getShooterMeasuredRpm() >= targetRpm);
                boolean mechanismsReady = robot.getState() == Robot.State.REST;
                if (mechanismsReady && flywheelReady) {
                    shotRequested = true;
                    phase = Phase.SHOT_REQUESTED;
                    phaseTimer.reset();
                    if (preload) {
                        status = "Shoot starting preload";
                    }
                } else if (phaseTimer.seconds() >= SHOT_TIMEOUT_SECONDS) {
                    finish(mechanismsReady ? "Preload flywheel did not reach target RPM"
                            : "Mechanisms did not return to rest");
                }
                break;
            case SHOT_REQUESTED:
                Robot.State robotState = robot.getState();
                shotStarted |= robotState == Robot.State.SHOOTING;
                if (shotStarted && robotState == Robot.State.REST) {
                    startNextPath();
                } else if (phaseTimer.seconds() >= SHOT_TIMEOUT_SECONDS) {
                    finish("Shot timed out");
                }
                break;
            case DRIVING:
                if (!robot.getDrive().isBusy()) {
                    RouteStep step = route[stepIndex];
                    if (step.scoreAfter) {
                        beginShot(step.description);
                    } else {
                        startNextPath();
                    }
                } else if (phaseTimer.seconds() >= PATH_TIMEOUT_SECONDS) {
                    finish("Path timed out: " + route[stepIndex].description);
                }
                break;
            default:
                break;
        }

        telemetry.addData("Auto", status);
        telemetry.addData("Robot state", robot.getState());
        telemetry.addData("Flywheel RPM (measured / target)", "%.0f / %.0f",
                robot.getShooterMeasuredRpm(), robot.getShooterTargetRpm());
        telemetry.update();
    }

    private void beginShot(String description) {
        shotStarted = false;
        flowerRequested = false;
        if (robot.getState() == Robot.State.INTAKING) {
            intakeToggle = true;
        }
        robot.getDrive().manual(0, 0, 0);
        phaseTimer.reset();
        phase = Phase.WAITING_TO_SHOOT;
        status = description;
    }

    private void startNextPath() {
        stepIndex++;
        if (stepIndex >= route.length) {
            finish("Parked");
            return;
        }

        RouteStep step = route[stepIndex];
        flowerRequested = step.collection == Collection.FLOWER;
        boolean intakeRunning = robot.getState() == Robot.State.INTAKING;
        intakeToggle = intakeRunning != (step.collection == Collection.INTAKE);
        robot.getDrive().follow(step.path);
        phaseTimer.reset();
        phase = Phase.DRIVING;
        status = step.description;
    }

    private void finish(String description) {
        phase = Phase.DONE;
        status = description;
        robot.stop();
    }

    @Override
    public void stop() {
        if (robot != null && robot.getState() != Robot.State.STOPPED) {
            robot.stop();
        }
    }

    private static final class RouteStep {
        private final String description;
        private final Path path;
        private final Collection collection;
        private final boolean scoreAfter;

        private RouteStep(String description, Path path, Collection collection, boolean scoreAfter) {
            this.description = description;
            this.path = path;
            this.collection = collection;
            this.scoreAfter = scoreAfter;
        }
    }
}

class ThreeTipPaths {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56.8511, 8, 90);
<<<<<<< Updated upstream
    private final Pose firstflower = poseFactory.of(25.1672, 47.4051, 180);
    private final Pose firstflowerControl1 = poseFactory.of(57.0531, 45.2821, 0);
    private final Pose firstflowerintakeStart = poseFactory.of(16.1672, 47.4051, 180);
    private final Pose firstflowerintake = poseFactory.of(7.4083, 46.9793, 180);
    private final Pose secondhalfflowerout = poseFactory.of(46.5327, 116.2284, 87.9988);
=======
    private final Pose firstflower = poseFactory.of(20.1672, 47.4051, 180);
    private final Pose firstflowerControl1 = poseFactory.of(57.0531, 45.2821, 0);
    private final Pose firstflowerintakeStart = poseFactory.of(16.1672, 47.4051, 180);
    private final Pose firstflowerintake = poseFactory.of(16.4083, 46.9793, 180);
    private final Pose secondhalfflowerout = poseFactory.of(56.5327, 120.2284, 87.9988);
>>>>>>> Stashed changes
    private final Pose secondhalffloweroutControl1 = poseFactory.of(42.1812, 52.9989, 0);
    private final Pose secondhalffloweroutControl2 = poseFactory.of(24.4166, 107.6464, 0);
    private final Pose secondhalffloweroutControl3 = poseFactory.of(45.1301, 86.0866, 0);
    private final Pose secondhalffloweroutSegment1Start = poseFactory.of(56.5327, 126.2284, 180);
    private final Pose secondhalffloweroutSegment1End = poseFactory.of(56.5327, 126.2284, 90);
    private final Pose intakesecondflowerStart = poseFactory.of(46.5327, 120.2284, 90);
    private final Pose intakesecondflower = poseFactory.of(46.5398, 126.5004, 90);
    private final Pose reversesecondflower = poseFactory.of(46.5136, 120.2548, 89.7929);
    private final Pose partnerpreloadpush = poseFactory.of(14.9913, 103.4131, -96.1333);
    private final Pose partnerpreloadpushControl1 = poseFactory.of(12.3109, 134.3047, 0);
<<<<<<< Updated upstream
    private final Pose partnerpreloadpushSegment1Start = poseFactory.of(8.9913, 103.4131, 90);
    private final Pose partnerpreloadpushSegment1End = poseFactory.of(8.9913, 103.4131, 180);
/*    private final Pose firstsideStart = poseFactory.of(8.9913, 103.4131, 270);
    private final Pose firstside = poseFactory.of(56.6521, 7.8847, 180);
=======
    private final Pose partnerpreloadpushSegment1Start = poseFactory.of(14.9913, 103.4131, 90);
    private final Pose partnerpreloadpushSegment1End = poseFactory.of(14.9913, 103.4131, 180);
    private final Pose firstsideStart = poseFactory.of(14.9913, 103.4131, 270);
    private final Pose firstside = poseFactory.of(56.6521, 14.8847, 180);
>>>>>>> Stashed changes
    private final Pose firstsideControl1 = poseFactory.of(18.4433, 43.5534, 0);
    private final Pose gardenStart = poseFactory.of(56.6521, 14.8847, 180);
    private final Pose garden = poseFactory.of(9.5269, 14.858, 180);
    private final Pose gardenshoot = poseFactory.of(57.1048, 14.5297, 180);
    private final Pose park = poseFactory.of(12.345, 96.4234, 91.3069);
    private final Pose parkControl1 = poseFactory.of(9.9774, 24.8694, 0);
<<<<<<< Updated upstream
    private final Pose parkSegment1Start = poseFactory.of(8.345, 96.4234, 180);
    private final Pose parkSegment1End = poseFactory.of(8.345, 96.4234, 135);*/
=======
    private final Pose parkSegment1Start = poseFactory.of(12.345, 96.4234, 180);
    private final Pose parkSegment1End = poseFactory.of(12.345, 96.4234, 135);
>>>>>>> Stashed changes

    public Pose startPose() {
        return start;
    } //shoot before leaving start pose

    public Path firstflower() {
        return Paths.curve(start, firstflowerControl1, firstflower).linear(start, firstflower);
    }

    public Path firstflowerintake() {
        return Paths.line(firstflowerintakeStart, firstflowerintake).linear(firstflowerintakeStart, firstflowerintake);
    }

    public Path secondhalfflowerout() { // shoot after this, wait for that shot and then only go into the next path
        return Paths.curve(firstflowerintake, secondhalffloweroutControl1, secondhalffloweroutControl2, secondhalffloweroutControl3, secondhalfflowerout).heading(Interpolator.piecewise().until(0.3486, Interpolator.linear(secondhalffloweroutSegment1Start, secondhalffloweroutSegment1End)).until(1, Interpolator.tangent));
    }

    public Path intakesecondflower() {
        return Paths.line(intakesecondflowerStart, intakesecondflower).linear(intakesecondflowerStart, intakesecondflower);
    }

    public Path reversesecondflower() { // shoot after this, wait for the shot then only go into next one
        return Paths.line(intakesecondflower, reversesecondflower).reverseTangent();
    }

    public Path partnerpreloadpush() {
        return Paths.curve(reversesecondflower, partnerpreloadpushControl1, partnerpreloadpush).heading(Interpolator.piecewise().until(0.3204, Interpolator.linear(partnerpreloadpushSegment1Start, partnerpreloadpushSegment1End)).until(1, Interpolator.tangent));
    }

    public Path firstside() { // shoot after this,
        return Paths.curve(firstsideStart, firstsideControl1, firstside).linear(firstsideStart, firstside);
    }

    public Path garden() {
        return Paths.line(gardenStart, garden).linear(gardenStart, garden);
    }

    public Path gardenshoot() {
        return Paths.line(garden, gardenshoot).constant(gardenshoot);
    } //shoot after this

    public Path park() {
        return Paths.curve(gardenshoot, parkControl1, park).heading(Interpolator.piecewise().until(0.0951, Interpolator.linear(parkSegment1Start, parkSegment1End)).until(1, Interpolator.tangent));
    }
}
