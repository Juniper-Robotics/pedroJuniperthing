package org.firstinspires.ftc.teamcode.robot;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.juniperlib.statemachine.BaseState;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.StateMachine;
import org.firstinspires.ftc.teamcode.juniperlib.statemachine.Transition;
import org.firstinspires.ftc.teamcode.robot.subsystems.Intake;
import org.firstinspires.ftc.teamcode.robot.subsystems.Shooter;
import org.firstinspires.ftc.teamcode.robot.subsystems.Transfer;

import java.util.function.BooleanSupplier;

public class Robot {
    private Intake in;
    private Transfer tr;
    private Shooter sr;

    private StateMachine sm;
    private BaseState init, intaking, full, eject, prep, shooting;

    private boolean startBool, isTele, flowerActive;
    private BooleanSupplier isFull, reqEject, reqPTO, reqShoot, reqPrep = () -> (reqPTO.getAsBoolean() || reqShoot.getAsBoolean());

    public Robot (HardwareMap m, boolean isTele) {
        in = new Intake(m);
        tr = new Transfer(m);
        sr = new Shooter(m);

        this.isTele = isTele;
        this.startBool = false;
        this.flowerActive = false;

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

        init.addTransition(new Transition(() -> startBool, () -> {if (isTele) return intaking; return full;}));

        intaking.addTransition(new Transition(isFull, full));
        intaking.addTransition(new Transition(reqEject, eject));
        intaking.addTransition(new Transition(reqPrep, prep));

        full.addTransition(new Transition(() -> !isFull.getAsBoolean(), intaking));
        full.addTransition(new Transition(reqEject, eject));
        full.addTransition(new Transition(reqPrep, prep));

        eject.addTransition(new Transition(() -> !reqEject.getAsBoolean(), intaking));

        prep.addTransition(new Transition(reqShoot, shooting));
        shooting.addTransition(new Transition(() -> !reqShoot.getAsBoolean(), intaking));

        return states;
    }

    // BINDINGS for the subsystems
    public void systemBuild() {
        in.bindFlower(() -> flowerActive);

        in.bindUp(() -> false); //ALERT: gamepad? stall?

        //eject
        in.bindReject(reqEject);
        tr.bindEject(reqEject);


        isFull = tr::isStallDetected;
        in.bindFull(isFull);
        tr.bindFull(isFull);

        in.bindPTO(reqPrep);
        tr.bindPTO(reqPrep);
        sr
    }
}
