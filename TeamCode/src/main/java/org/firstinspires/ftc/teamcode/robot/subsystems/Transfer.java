package org.firstinspires.ftc.teamcode.robot.subsystems;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.State;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.juniperlib.templates.Subsystem;

import org.firstinspires.ftc.teamcode.robot.RobotConstants;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class Transfer extends Subsystem {

    private StateMachine state;

    private PTO pto;
    private TransferMotor motor;

    private boolean startBool, isTele;
    private BooleanSupplier requestFull = () -> false, requestEject = () -> false, requestShoot = () -> false, requestPTO = () -> false;
    public Transfer (HardwareMap map) {
        super("transfer", new ArrayList<>());

        pto = new PTO(map);
        motor = new TransferMotor(map);

        features.add(pto);
        features.add(motor);
        startBool = false;

        requestFull = () -> false;
        requestEject = () -> false;
        requestPTO = () -> false;
        requestShoot = () -> false;

        state = createStates();
    }

    //TODO: clean slop
    // current detection
    private StateMachine createStates() {
        StateMachine states = new StateMachine();

        BaseState init = new BaseState("INIT")
                .setEntry(() -> {
                    motor.setPower(0);
                    pto.setState(PTO.STATE.DISENGAGED);
                });
        BaseState intaking = new BaseState("INTAKING")
                .setEntry(() -> {
                    pto.setState(PTO.STATE.DISENGAGED);
                    motor.setPower(RobotConstants.transfer.INTAKE_POWER);
                });
        BaseState neutral = new BaseState("NEUTRAL")
                .setEntry(() -> {
                    pto.setState(PTO.STATE.DISENGAGED);
                    motor.setPower(RobotConstants.transfer.NEUTRAL_POWER);
                });
        BaseState eject = new BaseState("REJECT")
                .setEntry(() -> motor.setPower(RobotConstants.transfer.REJECT_POWER));
        BaseState prep = new BaseState("ENGAGE PTO")
                .setEntry(() -> {
                    motor.setPower(0);
                    pto.setState(PTO.STATE.ENGAGED);
                });
        BaseState shooting = new BaseState("SHOOTING")
                .setEntry(() -> motor.setPower(RobotConstants.transfer.SHOOT_POWER))
                .setExit(() -> {
                    motor.setPower(0);
                    pto.setState(PTO.STATE.DISENGAGED);
                });

        Supplier<State> isFull = () -> {if (!requestFull.getAsBoolean()) return intaking; return neutral;};

        init.addTransition(new Transition(() -> startBool, () -> {
            if (isTele) return intaking; return neutral;
        }));

        intaking.addTransition(new Transition(() -> requestFull.getAsBoolean(), neutral));
//        intaking.addTransition(new Transition(motor::aboveCurrentAlert, neutral)); //ALERT: should this be considered within robot?
        intaking.addTransition(new Transition(() -> requestPTO.getAsBoolean(), prep));
        intaking.addTransition(new Transition(() -> requestEject.getAsBoolean(), eject));

        neutral.addTransition(new Transition(() -> !requestFull.getAsBoolean(), intaking));
        neutral.addTransition(new Transition(() -> requestEject.getAsBoolean(), eject));
        neutral.addTransition(new Transition(() -> requestPTO.getAsBoolean(), prep));

        eject.addTransition(new Transition(() -> !requestEject.getAsBoolean(), intaking));

        prep.addTransition(new Transition(() -> requestShoot.getAsBoolean(), shooting));
//        prep.addTransition(new Transition(() -> !requestPTO.getAsBoolean(), isFull)); //ALERT: fix later

        shooting.addTransition(new Transition(() -> !requestShoot.getAsBoolean(), intaking));

        states.addState(init, neutral, intaking, eject, prep, shooting);
        return states;
    }

    public void init() {
        init(false);
    }
    public void initTele() {
        init(true);
    }

    public void init(boolean teleOp) {
        isTele = teleOp;
        state.start();
    }

    public void start() {
        startBool = true;
    }

    @Override
    protected void updateCall() {
        state.run();
    }

    public String currentState() {
        return state.currentState();
    }

    // FLAGS
    public void bindFull(BooleanSupplier f) {
        requestFull = f;
    }
    public void bindPTO(BooleanSupplier f) {
        requestPTO = f;
    }
    public void bindShoot(BooleanSupplier f) {
        requestShoot = f;
    }
    public void bindEject(BooleanSupplier f) {
        requestEject = f;
    }

    // MANUAL FLAGS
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
    public void ejectOn() {
        bindEject(() -> true);
    }
    public void ejectOff() {
        bindEject(() -> false);
    }

    // STATE FLAGS
    public boolean isStallDetected() {
        return motor.aboveCurrentAlert();
    }
    public boolean isFull() {
        return currentState().equals("NEUTRAL");
    }
    public boolean isPTODisengaged() {
        return pto.getState() == PTO.STATE.DISENGAGED;
    }
    public boolean isPTOEngaged() {
        return pto.getState() == PTO.STATE.ENGAGED;
    }
    public boolean isShooting() {
        return "SHOOTING".equals(currentState());
    }
}

