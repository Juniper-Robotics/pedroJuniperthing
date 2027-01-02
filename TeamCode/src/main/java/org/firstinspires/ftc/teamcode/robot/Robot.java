package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.robot.subsystems.Transfer;

import java.util.function.BooleanSupplier;

public class Robot {
    private Intake in;
    private Transfer tr;
    private Shooter sr;
    private Follower dr;

    private StateMachine sm;
    private BaseState init, intaking, full, eject, prep, shooting;

    private boolean startBool, isTele, flowerActive, isHiveTipped;
    private BooleanSupplier isFull = () -> false, reqEject = () -> false, reqPTO = () -> false, reqShoot = () -> false, flowerReq = () -> false;
    private BooleanSupplier manualFull = () -> false, reqPrep = () -> (reqPTO.getAsBoolean() || reqShoot.getAsBoolean()), checkFull = () -> (isFull.getAsBoolean() || manualFull.getAsBoolean());

    public Robot (HardwareMap m, boolean isTele) {
        in = new Intake(m);
        tr = new Transfer(m);
        sr = new Shooter(m);
        dr = Constants.create(m);

        this.isTele = isTele;
        this.startBool = false;
        this.flowerActive = false;
        this.isHiveTipped = false;

        sm = builder();
        systemBuild();
    }

    // BUILD THE STATEMACHINE
    public StateMachine builder () {
        StateMachine states = new StateMachine();

        init = new BaseState("INIT")
                .setEntry(() -> {
                    in.init(!isTele);
                    tr.init(isTele);
                    sr.init(isTele);
                });

        intaking = new BaseState("INTAKING");

        full = new BaseState("FULL");

        eject = new BaseState("EJECT");

        prep = new BaseState("PREP")
                .setMinTimeMS(RobotConstants.transfer.pto.ENGAGE_MS);

        shooting = new BaseState("SHOOTING")
                .setMinTimeMS(RobotConstants.SHOOTING_MS);

        //TODO: elaborate on transitions with subsystem requirements

        init.addTransition(new Transition(() -> startBool, () -> {if (isTele) return intaking; return full;}));

        intaking.addTransition(new Transition(() -> checkFull.getAsBoolean(), full));
        intaking.addTransition(new Transition(() -> reqEject.getAsBoolean(), eject));
        intaking.addTransition(new Transition(() -> reqPrep.getAsBoolean(), prep));

        full.addTransition(new Transition(() -> !checkFull.getAsBoolean(), intaking));
        full.addTransition(new Transition(() -> reqEject.getAsBoolean(), eject));
        full.addTransition(new Transition(() -> reqPrep.getAsBoolean(), prep));

        eject.addTransition(new Transition(() -> !reqEject.getAsBoolean(), intaking));

        prep.addTransition(new Transition(() -> reqShoot.getAsBoolean(), shooting));
        shooting.addTransition(new Transition(() -> !reqShoot.getAsBoolean(), intaking));

        states.addState(init, intaking, full, eject, prep, shooting);
        return states;
    }

    // BINDINGS for the subsystems
    public void systemBuild() {
        in.bindFlower(() -> flowerActive);

        in.bindUp(() -> false); //ALERT: gamepad? stall?

        //eject
        in.bindEject(() -> reqEject.getAsBoolean());
        tr.bindEject(() -> reqEject.getAsBoolean());


        isFull = tr::isStallDetected;
        in.bindFull(() -> checkFull.getAsBoolean());
        tr.bindFull(() -> checkFull.getAsBoolean());

        in.bindPTO(() -> sm.isCurrentState(prep));
        tr.bindPTO(() -> sm.isCurrentState(prep));
        sr.bindShoot(() -> reqShoot.getAsBoolean());

        in.bindShoot(() -> sm.isCurrentState(shooting));
        tr.bindShoot(() -> sm.isCurrentState(shooting));
    }

    public void init() {
        sm.start();
    }

    public void start() {
        startBool = true;
        in.start();
        tr.start();
        sr.start();
    }

    public void update() {
        if (flowerReq.getAsBoolean()) {
            flowerActive = !flowerActive;
        }

        dr.update();
        sr.updatePoses(dr.pose(), isHiveTipped ? RobotConstants.isTipped : RobotConstants.notTipped);

        sm.run();
        sr.update();
        in.update();
        tr.update();
    }
    public void drive(double fw, double lt, double rt) {
        dr.manual(fw, lt, rt);
    }

    public void bindManualFull(BooleanSupplier f) {
        manualFull = f;
    }
    public void bindEject(BooleanSupplier f) {
        reqEject = f;
    }
    public void bindPrep(BooleanSupplier f) {
        reqPTO = f;
    }
    public void bindShoot(BooleanSupplier f) {
        reqShoot = f;
    }
    public void bindFlower(BooleanSupplier f) {
        flowerReq = f;
    }
    public void toggleHive() {
        isHiveTipped = !isHiveTipped;
    }
    public void setPose(Pose newPose) {
        dr.setPose(newPose);
    }
    public void setPose(double x, double y, double radians) {
        dr.setPose(new Pose(x, y, radians));
    }
}
