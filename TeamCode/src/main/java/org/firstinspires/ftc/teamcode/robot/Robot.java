package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.shooting;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.teleOp;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.robot.subsystems.Transfer;

import java.util.function.BooleanSupplier;

public class Robot {
//    public enum State {
//        WAITING_FOR_START, REST, INTAKING, FLOWERTAKE, REJECT,
//        TIMED_PREP, MANUAL_PREP, OPENING_BLOCKER, SHOOTING, STOPPED
//    }
//
//    private final Intake intake;
//    private final Transfer transfer;
//    private final Shooter shooter;
//    private final Follower drive;
//    private final ElapsedTime phaseTimer = new ElapsedTime();
//    private double peakCollectionCurrentAmps;
//    private boolean collectionCutoff;
//    private boolean teleOpMode;
//    private boolean ballsStaged;
//
//    private final Button reject = new Button();
//    private final Button intakeRequest = new Button();
//    private final Button flower = new Button();
//    private final Button prep = new Button();
//    private final Button shoot = new Button();
//    private BooleanSupplier shotSpeedReady = () -> true;
//    private final Button switchGoal = new Button();
//    private final Button cornerReloc = new Button();
//    private final Button offsetUp = new Button();
//    private final Button offsetDown = new Button();
//    private final Button offsetLeft = new Button();
//    private final Button offsetRight = new Button();
//
//    private State state = State.WAITING_FOR_START;
//    private boolean initialized;
//    private boolean ptoTimerStarted;
//    private boolean blockerTimerStarted;
//    private boolean manualShotRequested;
//    private boolean returnToFlower;
//    private boolean secondGoal;
//    private double offsetX;
//    private double offsetY;
//
//    public Robot(HardwareMap map) {
//        intake = new Intake(map);
//        transfer = new Transfer(map);
//        shooter = new Shooter(map);
//        drive = Constants.create(map);
//
//        intake.bindIntake(() -> state == State.INTAKING && transfer.isPTODisengaged());
//        intake.bindStagedPivot(() -> teleOpMode && ballsStaged);
//        intake.bindFlower(() -> (state == State.FLOWERTAKE && transfer.isPTODisengaged())
//                || (returnToFlower && wantsPto()));
//        intake.bindReject(() -> state == State.REJECT);
//        intake.bindPTO(this::wantsPto);
//        intake.bindShoot(() -> state == State.SHOOTING);
//
//        transfer.bindIntake(() -> state == State.INTAKING || state == State.FLOWERTAKE);
//        transfer.bindReject(() -> state == State.REJECT);
//        transfer.bindPTO(this::wantsPto);
//        transfer.bindShoot(() -> state == State.SHOOTING);
//
//        shooter.bindShoot(() -> state == State.OPENING_BLOCKER || state == State.SHOOTING);
//    }
//
//    public void init(boolean teleOp) {
//        teleOpMode = teleOp;
//        intake.init(teleOp);
//        transfer.init(teleOp);
//        shooter.init(teleOp);
//        initialized = true;
//    }
//
//    public void start() {
//        if (!initialized || state != State.WAITING_FOR_START) {
//            return;
//        }
//
//        intake.start();
//        transfer.start();
//        shooter.start();
//        transitionTo(State.REST);
//    }
//
//    public void update() {
//        if (state == State.WAITING_FOR_START || state == State.STOPPED) {
//            return;
//        }
//
//        drive.update();
//        readControls();
//        updateCollectionCutoff();
//        advanceState();
//        shooter.updatePoses(drive.pose(), getGoalPose(), secondGoal);
//        shooter.update();
//        transfer.update();
//        intake.update();
//    }
//
//    public void stop() {
//        boolean canceledBeforeTeleOpStart = teleOpMode && state == State.WAITING_FOR_START;
//        state = State.STOPPED;
//        if (canceledBeforeTeleOpStart) {
//            return;
//        }
//
//        intake.stop();
//        transfer.stop();
//        shooter.stop();
//        drive.manual(0, 0, 0);
//        drive.update();
//    }
//
//    public State getState() {
//        return state;
//    }
//
//    public Follower getDrive() {
//        return drive;
//    }
//
//    public double getTransferCurrentAmps() {
//        return transfer.getCurrentAmps();
//    }
//
//    public double getPeakCollectionCurrentAmps() {
//        return peakCollectionCurrentAmps;
//    }
//
//    public boolean isTransferOverCurrent() {
//        return transfer.isOverCurrent();
//    }
//
//    public boolean isCollectionCutoff() {
//        return collectionCutoff;
//    }
//
//    public String getTransferState() {
//        return transfer.currentState();
//    }
//
//    public double getShooterTargetRpm() {
//        return shooter.getTargetRpm();
//    }
//
//    public double getShooterMeasuredRpm() {
//        return shooter.getMeasuredRpm();
//    }
//
//    public double getTurretPosition() {
//        return shooter.getTurretPosition();
//    }
//
//    public Pose getGoalPose() {
//        double goalX = secondGoal ? shooting.TIPPED_HIVE_X : shooting.FIRST_GOAL_X;
//        double goalY = secondGoal ? shooting.TIPPED_HIVE_Y : shooting.FIRST_GOAL_Y;
//        return new Pose(goalX + offsetX, goalY + offsetY);
//    }
//
//    public void bindReject(BooleanSupplier input) { reject.input = input; }
//    public void bindIntake(BooleanSupplier input) { intakeRequest.input = input; }
//    public void bindFlowerTake(BooleanSupplier input) { flower.input = input; }
//    public void bindPrepShot(BooleanSupplier input) { prep.input = input; }
//    public void bindShoot(BooleanSupplier input) { shoot.input = input; }
//    public void bindShotSpeedReady(BooleanSupplier input) { shotSpeedReady = input; }
//    public void bindSwitchGoal(BooleanSupplier input) { switchGoal.input = input; }
//    public void bindCornerReloc(BooleanSupplier input) { cornerReloc.input = input; }
//    public void bindOffsetUp(BooleanSupplier input) { offsetUp.input = input; }
//    public void bindOffsetDown(BooleanSupplier input) { offsetDown.input = input; }
//    public void bindOffsetLeft(BooleanSupplier input) { offsetLeft.input = input; }
//    public void bindOffsetRight(BooleanSupplier input) { offsetRight.input = input; }
//
//    public void switchGoal() { secondGoal = !secondGoal; }
//    public void moveOffsetUp() { offsetY += shooting.OFFSET_STEP; }
//    public void moveOffsetDown() { offsetY -= shooting.OFFSET_STEP; }
//    public void moveOffsetLeft() { offsetX -= shooting.OFFSET_STEP; }
//    public void moveOffsetRight() { offsetX += shooting.OFFSET_STEP; }
//
//    /** Reset the pose to the configured field corner. */
//    public void relocalizeAtCorner() {
//        drive.setPose(new Pose(teleOp.CORNER_X, teleOp.CORNER_Y,
//                Math.toRadians(teleOp.CORNER_HEADING_DEGREES)));
//    }
//
//    private void readControls() {
//        reject.sample();
//        intakeRequest.sample();
//        flower.sample();
//        prep.sample();
//        shoot.sample();
//
//        if (switchGoal.sample()) switchGoal();
//        if (cornerReloc.sample()) relocalizeAtCorner();
//        if (offsetUp.sample()) moveOffsetUp();
//        if (offsetDown.sample()) moveOffsetDown();
//        if (offsetLeft.sample()) moveOffsetLeft();
//        if (offsetRight.sample()) moveOffsetRight();
//    }
//
//    private void updateCollectionCutoff() {
//        transfer.sampleCurrent();
//        boolean collecting = state == State.INTAKING || state == State.FLOWERTAKE;
//        boolean collectionRequested = intakeRequest.held || flower.held;
//        if (collecting || (state == State.REST && collectionRequested)) {
//            peakCollectionCurrentAmps = Math.max(peakCollectionCurrentAmps, transfer.getCurrentAmps());
//        }
//        boolean overCurrent = transfer.isOverCurrent();
//        if (overCurrent && (collecting || (state == State.REST && collectionRequested))) {
//            collectionCutoff = true;
//            ballsStaged = true;
//        } else if (!overCurrent && !collectionRequested && !collecting) {
//            collectionCutoff = false;
//        }
//    }
//
//    private void advanceState() {
//        switch (state) {
//            case REST:
//                if (shoot.pressed) {
//                    beginPrep(State.TIMED_PREP);
//                } else if (prep.pressed) {
//                    beginPrep(State.MANUAL_PREP);
//                } else if (reject.held) {
//                    transitionTo(State.REJECT);
//                } else if (!collectionCutoff && intakeRequest.pressed) {
//                    transitionTo(State.INTAKING);
//                } else if (!collectionCutoff && flower.held) {
//                    transitionTo(State.FLOWERTAKE);
//                }
//                break;
//            case INTAKING:
//                if (collectionCutoff || intakeRequest.pressed) transitionTo(State.REST);
//                break;
//            case FLOWERTAKE:
//                if (collectionCutoff) {
//                    transitionTo(State.REST);
//                } else if (shoot.pressed) {
//                    beginPrep(State.TIMED_PREP);
//                } else if (prep.pressed) {
//                    beginPrep(State.MANUAL_PREP);
//                } else if (!flower.held) {
//                    transitionTo(State.REST);
//                }
//                break;
//            case REJECT:
//                if (!reject.held) transitionTo(State.REST);
//                break;
//            case MANUAL_PREP:
//                if (prep.pressed) {
//                    finishShot();
//                    break;
//                }
//                manualShotRequested |= shoot.pressed;
//                if (ptoReady() && manualShotRequested) beginOpeningBlocker();
//                break;
//            case TIMED_PREP:
//                if (ptoReady()) beginOpeningBlocker();
//                break;
//            case OPENING_BLOCKER:
//                if (shooter.isBlockerOpen()) {
//                    if (!blockerTimerStarted) {
//                        blockerTimerStarted = true;
//                        phaseTimer.reset();
//                    }
//                    if (phaseTimer.milliseconds() >= shooting.BLOCKER_OPEN_DELAY_MS
//                            && shotSpeedReady.getAsBoolean()) {
//                        transitionTo(State.SHOOTING);
//                    }
//                }
//                break;
//            case SHOOTING:
//                if (phaseTimer.milliseconds() >= shooting.SHOOT_MS) {
//                    ballsStaged = false;
//                    finishShot();
//                }
//                break;
//            default:
//                break;
//        }
//    }
//
//    private void beginPrep(State next) {
//        returnToFlower = state == State.FLOWERTAKE;
//        ptoTimerStarted = false;
//        manualShotRequested = false;
//        transitionTo(next);
//    }
//
//    private boolean ptoReady() {
//        if (!transfer.isPTOEngaged()) {
//            return false;
//        }
//        if (!ptoTimerStarted) {
//            ptoTimerStarted = true;
//            phaseTimer.reset();
//        }
//        return phaseTimer.milliseconds() >= shooting.PREP_MS;
//    }
//
//    private void beginOpeningBlocker() {
//        blockerTimerStarted = false;
//        transitionTo(State.OPENING_BLOCKER);
//    }
//
//    private void finishShot() {
//        transitionTo(returnToFlower && flower.held ? State.FLOWERTAKE : State.REST);
//        returnToFlower = false;
//    }
//
//    private boolean isPreparing() {
//        return state == State.TIMED_PREP || state == State.MANUAL_PREP;
//    }
//
//    private boolean wantsPto() {
//        return isPreparing() || state == State.OPENING_BLOCKER || state == State.SHOOTING;
//    }
//
//    private void transitionTo(State next) {
//        if (next == State.INTAKING || next == State.FLOWERTAKE || next == State.REJECT) {
//            ballsStaged = false;
//        }
//        state = next;
//        phaseTimer.reset();
//    }
//
//    private static final class Button {
//        private BooleanSupplier input = () -> false;
//        private boolean held;
//        private boolean pressed;
//
//        private boolean sample() {
//            boolean active = input.getAsBoolean();
//            pressed = active && !held;
//            held = active;
//            return pressed;
//        }
//    }
}
