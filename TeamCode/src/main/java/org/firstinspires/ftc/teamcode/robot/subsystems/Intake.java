package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.State;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;
import org.firstinspires.ftc.teamcode.robot.RobotConstants;
import org.firstinspires.ftc.teamcode.robot.RobotConstants.intake;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class Intake extends Subsystem {
    private StateMachine state;

    private Pivot pivot;
    private Flowertake flower;
    private IntakeMotor motor;

    private boolean startBool, isAuto;
    private BooleanSupplier isFull = () -> false, requestFlower = () -> false, requestUp = () -> false, requestEject = () -> false, requestPTO = () -> false, requestShoot = () -> false;

    public Intake (HardwareMap map) {
        super("intake", new ArrayList<>());

        pivot = new Pivot(map);
        flower = new Flowertake(map);
        motor = new IntakeMotor(map);

        features.add(pivot);
        features.add(flower);
        features.add(motor);
        startBool = false;

        isFull = () -> false;
        requestFlower = () -> false;
        requestUp = () -> false;
        requestEject = () -> false;
        requestPTO = () -> false;
        requestShoot = () -> false;

        state = createStates();
    }

    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init = new BaseState("INIT")
                .setEntry(() -> {
                    if (isAuto) {
                        flower.setState(Flowertake.STATE.INIT);
                        pivot.setState(Pivot.STATE.UP);
                    }
                });

        BaseState intaking = new BaseState("INTAKING")
                .setEntry(() -> {
                    flower.setState(Flowertake.STATE.UP);
                    pivot.setState(Pivot.STATE.DOWN);
                    motor.setPower(intake.motor.INTAKE_SPEED);
                });

        BaseState full = new BaseState("FULL")
                .setEntry(() -> {
                    motor.setPower(intake.motor.REVERSE_SPEED);
                });

        BaseState up = new BaseState("UP")
                .setEntry(() -> {
                    flower.setState(Flowertake.STATE.UP);
                    pivot.setState(Pivot.STATE.UP);
                });

        BaseState eject = new BaseState("EJECT")
                .setEntry(() -> {
                    flower.setState(Flowertake.STATE.UP);
                    pivot.setState(Pivot.STATE.INTAKE);
                    motor.setPower(intake.motor.REVERSE_SPEED);
                });

        BaseState flowertake = new BaseState("FLOWER")
                .setEntry(() -> {
                    flower.setState(Flowertake.STATE.DOWN);
                    pivot.setState(Pivot.STATE.INTAKE);
                    motor.setPower(intake.motor.INTAKE_SPEED);
                });

        BaseState prep = new BaseState("PREP")
                .setEntry(() -> {
                    pivot.setState(Pivot.STATE.DOWN);
                    motor.setPower(0);
                });

        BaseState shooting = new BaseState("SHOOTING")
                .setEntry(() -> {
                    motor.setPower(intake.motor.SHOOTING_SPEED);
                });

        //TRANSITIONS
        //TODO: implement stall detection intake


        Supplier<State> flowerIsActive = () -> {
            if (requestFlower.getAsBoolean()) return flowertake;
            return intaking;
        };
        Supplier<State> fullTransfer = () -> {
            if (isFull.getAsBoolean()) return full;
            return intaking;
        };
        Transition prepShot = new Transition(() -> requestPTO.getAsBoolean(), prep);
        Transition forceEject = new Transition(() -> requestEject.getAsBoolean(), eject);

        init.addTransition(new Transition(() -> startBool, () -> {
            if (isAuto) return full; return intaking;
        }));

        intaking.addTransition(new Transition(() -> isFull.getAsBoolean(), full));
        intaking.addTransition(new Transition(() -> requestFlower.getAsBoolean(), flowertake));
        intaking.addTransition(new Transition(() -> requestUp.getAsBoolean(), up));
        intaking.addTransition(prepShot);

        flowertake.addTransition(new Transition(() -> !requestFlower.getAsBoolean(), intaking));
        flowertake.addTransition(new Transition(() -> isFull.getAsBoolean(), full));
        flowertake.addTransition(prepShot);

        up.addTransition(new Transition(() -> !requestUp.getAsBoolean(), fullTransfer));
        up.addTransition(prepShot);

        full.addTransition(new Transition(() -> !isFull.getAsBoolean(), intaking));
        full.addTransition(new Transition(() -> requestUp.getAsBoolean(), up));
        full.addTransition(prepShot);

//        prep.addTransition(new Transition(() -> !requestPTO.getAsBoolean(), fullTransfer)); //ALERT: fix later
        prep.addTransition(new Transition(() -> requestShoot.getAsBoolean(), shooting));
        shooting.addTransition(new Transition(() -> !requestShoot.getAsBoolean(), flowerIsActive));

        intaking.addTransition(forceEject);
        flowertake.addTransition(forceEject);
        up.addTransition(forceEject);
        full.addTransition(forceEject);

        eject.addTransition(new Transition(() -> !requestEject.getAsBoolean(), flowerIsActive));

        states.addState(init, intaking, full, up, eject, flowertake, prep, shooting);

        return states;
    }

    public void init(boolean isAuto) {
        this.isAuto = isAuto;
        state.start();
    }

    public void start() {
        startBool = true;
    }

    @Override
    protected void updateCall() {
        state.run();
    }

    //TODO: flags,

    public String currentState() {
        return state.currentState();
    }

    // FLAGS

    public void bindFull(BooleanSupplier f) {
        isFull = f;
    }
    public void bindFlower(BooleanSupplier f) {
        requestFlower = f;
    }
    public void bindUp(BooleanSupplier f) {
        requestUp = f;
    }
    public void bindEject(BooleanSupplier f) {
        requestEject = f;
    }
    public void bindPTO(BooleanSupplier f) {
        requestPTO = f;
    }
    public void bindShoot(BooleanSupplier f) {
        requestShoot = f;
    }

    // MANUAL FLAGS
    public void fullOn() {
        bindFull(() -> true);
    }
    public void fullOff() {
        bindFull(() -> false);
    }
    public void flowerOn() {
        bindFlower(() -> true);
    }
    public void flowerOff() {
        bindFlower(() -> false);
    }
    public void upOn() {
        bindUp(() -> true);
    }
    public void upOff() {
        bindUp(() -> false);
    }
    public void ejectOn() {
        bindEject(() -> true);
    }
    public void ejectOff() {
        bindEject(() -> false);
    }
    public void PTO_ON() {
        bindPTO(() -> true);
    }
    public void PTO_OFF() {
        bindPTO(() -> false);
    }
    public void shootOn() {
        bindShoot(() -> true);
    }
    public void shootOff() {
        bindShoot(() -> false);
    }

    // STATE FLAGS
    public boolean isIntaking() {
        String curState = currentState();
        return curState.equals("INTAKING") || curState.equals("FLOWER");
    }
    public boolean isFlowerDeployed() {
        String curState = currentState();
        return curState.equals("FLOWER") || (curState.equals("FULL") && requestFlower.getAsBoolean())
                || (flower.getState().equals(Flowertake.STATE.DOWN));
    }
    public boolean isFull() {
        return currentState().equals("FULL");
    }
    public boolean isReady() {
        return currentState().equals("PREP");
    }
    public boolean isShooting() {
        return currentState().equals("SHOOTING");
    }
}


