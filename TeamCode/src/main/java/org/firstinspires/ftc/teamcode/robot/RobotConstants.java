package org.firstinspires.ftc.teamcode.robot;

import com.pedropathing.math.Pose;

public class RobotConstants {

    public static final long SHOOTING_MS = 350;
    public static final Pose notTipped = new Pose(0, 0), isTipped = new Pose(0,0);//TODO: fill

    public class intake {
        public class pivot {
            public static final String LEFT_SERVO = "p2";
            public static final String RIGHT_SERVO = "p1";
            public static final double LEFT_UP = .11;
            public static final double RIGHT_UP = .89;
            public static final double LEFT_IN = 0.44;
            public static final double RIGHT_IN = 0.58;
            public static final double LEFT_DOWN = .45;
            public static final double RIGHT_DOWN = .55;
            public static final double LEFT_SHOOTING = .29;
            public static final double RIGHT_SHOOTING = .71;

        }

        public class flower {
            public static final String SERVO = "flowertake";
            public static final double UP = .88;
            public static final double INIT = 0;
            public static final double INTAKING = .58;
            public static final double ENGAGED = .57;
            public static final double SHOOTING = .8;
        }

        public class motor {
            public static final String NAME = "in";
            public static final double INTAKE_SPEED = 1.0;
            public static final double REVERSE_SPEED = -1.0;
            public static final double SHOOTING_SPEED = 0.8;
            public static final double STALL_ALERT = 8.0;
        }
    }

    public static final class turret {
        public static final String LEFT_SERVO = "servo";
        public static final String RIGHT_SERVO = "servo1";
        public static final double FRONT = 0.40;
        public static final double RIGHT = 0.65;
        public static final double BACK = 0.91;
        public static final double LEFT = 0.14;
        public static final double posPer90 = 0.255;
    }

    public static final class teleOp {
        public static final double TURRET_GOAL_SIDE_SPLIT_Y = 80.0;
        public static final double CORNER_X = 8.0;
        public static final double CORNER_Y = 8.0;
        public static final double CORNER_HEADING_DEGREES = 90.0;
        public static final double START_X = CORNER_X;
        public static final double START_Y = CORNER_Y;
        public static final double START_HEADING_DEGREES = 90.0;
    }

    public static final class blocker {
        public static final String SERVO = "blocker";
        public static final double CLOSED = 0.43;
        public static final double OPEN = 0.08;
    }

    public static final class shooting { //TODO: this whole mess
        public static final String FLYWHEEL_MOTOR = "shooter";
        public static final double teeth_in = 24, teeth_out = 36;

    }

    public class transfer {
        public static final String MOTOR_NAME = "transfer";
        public static final double CURRENT_ALERT_AMPS = 4.3;
        public static final double NEUTRAL_POWER = -0.2;
        public static final double INTAKE_POWER = -1.0;
        public static final double REJECT_POWER = 1.0;
        public static final double SHOOT_POWER = -0.8;
        public class pto {
            public static final String SERVO = "pto";
            public static final double ENGAGED = .4;
            public static final double DISENGAGED = .32;
            public static final long ENGAGE_MS = 50;
        }
    }
}
