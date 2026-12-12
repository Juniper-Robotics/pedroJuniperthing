package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;

import org.firstinspires.ftc.teamcode.robot.RobotConstants.shooting;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.teleOp;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;

public class Shooter extends Subsystem {

    private StateMachine state;

    private Blocker blocker;
    private Flywheel flywheel;
    private Turret turret;
    private Pose robotPose, goalPose;

    private static final double FIELD_MID_Y = 72.0;

    private boolean startBool, track;
    private boolean teleOpMode;
    private BooleanSupplier requestShot = () -> false;
    private boolean tippedHive;
    public Shooter (HardwareMap map) {
        super("shooter", new ArrayList<>());

        blocker = new Blocker(map);
        flywheel = new Flywheel(map);
        turret = new Turret(map);

        features.add(blocker);
        features.add(flywheel);
        features.add(turret);
        startBool = false;
        track = false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init, wait, neutral, shooting;

        init = new BaseState("init")
                .setEntry(() -> blocker.setState(Blocker.STATE.ENGAGED))
                .setExit(() -> track = true);

        wait = new BaseState("waiting").setExit(() -> track = true);

        neutral = new BaseState("neutral")
                .setEntry(() -> blocker.setState(Blocker.STATE.ENGAGED));

        shooting = new BaseState("shooting")
                .setEntry(() -> blocker.setState(Blocker.STATE.DISENGAGED));

        init.addTransition(new Transition(() -> startBool, neutral));

        wait.addTransition(new Transition(() -> startBool, neutral));
        neutral.addTransition(new Transition(() -> requestShot.getAsBoolean(), shooting));
        shooting.addTransition(new Transition(() -> !requestShot.getAsBoolean(), neutral));

        states.addState(init, wait, neutral, shooting);
        return states;
    }

    public void init() {
        init(false);
    }
    public void init(boolean teleOp) {
        teleOpMode = teleOp;
        state.start(teleOp ? 1 : 0);
    }
    public void start() {
        startBool = true;
    }

    @Override
    public void update() {
        state.run();
        flywheel.setTarget(startBool ? calculateTargetRpm() : 0);
        super.update();
    }

    private double calculateTargetRpm() {
        if (robotPose == null || goalPose == null) {
            return shooting.FALLBACK_FLYWHEEL_RPM;
        }

        // Driver trim moves the turret aim point, while RPM uses the calibrated physical goal.
        double sampleX = robotPose.x();
        double sampleY = robotPose.y();
        if (tippedHive) {
            sampleX += shooting.FIRST_GOAL_X - shooting.TIPPED_HIVE_X;
            sampleY += shooting.FIRST_GOAL_Y - shooting.TIPPED_HIVE_Y;
        }
        double baseRpm = shooting.lookupFlywheelRpm(sampleX, sampleY);
        double cornerDistance = Math.hypot(robotPose.x() - teleOp.CORNER_X,
                robotPose.y() - teleOp.CORNER_Y);
        if (!Double.isFinite(cornerDistance)) {
            return baseRpm;
        }

        double boostFraction = Math.max(0.0, 1.0 - cornerDistance / shooting.CORNER_SHOT_BOOST_RADIUS_IN);
        return baseRpm + shooting.CORNER_SHOT_RPM_BOOST * boostFraction;
    }

    @Override
    protected void updateCall() {
        if (track && robotPose != null && goalPose != null
                && (!teleOpMode || !isAcrossMidfield(robotPose.y(), goalPose.y()))) {
            turret.aimAt(robotPose.x(), robotPose.y(), robotPose.heading(), goalPose.x(), goalPose.y());
        }
    }

    private static boolean isAcrossMidfield(double robotY, double goalY) {
        return (robotY > FIELD_MID_Y && goalY < FIELD_MID_Y)
                || (robotY < FIELD_MID_Y && goalY > FIELD_MID_Y);
    }

    public boolean isBlockerOpen() {
        return blocker.getState() == Blocker.STATE.DISENGAGED;
    }

    public double getTargetRpm() {
        return flywheel.getTargetVelocity();
    }

    public double getMeasuredRpm() {
        return flywheel.getCurrentVelocity();
    }

    public double getTurretPosition() {
        return turret.getPosition();
    }

    public void stop() {
        startBool = false;
        flywheel.stop();
        blocker.setState(Blocker.STATE.ENGAGED);
    }

    public String currentState() {
        return state.currentState();
    }

    // FLAGS
    public void bindShoot(BooleanSupplier f) {
        requestShot = f;
    }
    public void forceShot() {
        bindShoot(() -> true);
    } // VERY RARELY USE - will not close blcoker
    public void forceBlock() {
        bindShoot(() -> false);
    } // end of auto use case

    public void toggleTrack() {
        track = !track;
    }
    public void forceTrack() {
        track = true;
    }
    public void turnOffTrack() {
        track = false;
    }

    public void updatePoses(Pose r, Pose g) {
        this.robotPose = r;
        this.goalPose = g;
    }

    public void updatePoses(Pose r, Pose g, boolean tippedHive) {
        updatePoses(r, g);
        this.tippedHive = tippedHive;
    }
    public void updateRPose(Pose r) {
        updatePoses(r, goalPose);
    }
    public void updateGPose(Pose g) {
        updatePoses(robotPose, g);
    }
}
