package org.firstinspires.ftc.teamcode.robot;

public class RobotConstants {
    public static void requireServoCalibration(String name, double... positions) {
        for (double position : positions) {
            if (!(position >= 0.0 && position <= 1.0)) {
                throw new IllegalArgumentException("Set the " + name + " servo endpoints in RobotConstants.");
            }
        }
    }


    public class intake {
        public class pivot {
            public static final String LEFT_SERVO = "p2";
            public static final String RIGHT_SERVO = "p1";
            public static final double LEFT_UP = .11;
            public static final double RIGHT_UP = .89;
            public static final double LEFT_DOWN = .45;
            public static final double RIGHT_DOWN = .55;
            public static final double LEFT_SHOOTING = .29;
            public static final double RIGHT_SHOOTING = .71;

        }

        public class flower {
            public static final String SERVO = "flowertake";
            public static final double UP = .88;
            public static final double INIT = 0;
            public static final double INTAKING = 0;
            public static final double ENGAGED = .57;
            public static final double SHOOTING = .8;
        }

        public class motor {
            public static final String NAME = "in";
            public static final double INTAKE_SPEED = 1.0;
            public static final double SHOOTING_SPEED = 0.8;
        }
    }

    public static final class turret {
        public static final String LEFT_SERVO = "servo";
        public static final String RIGHT_SERVO = "servo1";
        public static final double FRONT = 0.40;
        public static final double RIGHT = 0.65;
        public static final double BACK = 0.91;
        public static final double LEFT = 0.14;
    }

    public static final class teleOp {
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

    public static final class shooting {
        public static final String FLYWHEEL_MOTOR = "shooter";
        public static final double FALLBACK_FLYWHEEL_RPM = 3000.0;
        public static final double CORNER_SHOT_RPM_BOOST = 150.0;
        public static final double CORNER_SHOT_BOOST_RADIUS_IN = 12.0;
        // Field X, field Y, and commanded RPM along the measured shooting lane.
        private static final double[][] FLYWHEEL_LOOKUP = {
                {39.49, 2.68, 3200.0},
                {52.32, 4.65, 3050.0},
                {61.42, 5.87, 3000.0},
                {72.87, 6.69, 3000.0},
                {84.29, 7.48, 3000.0},
                {96.46, 13.58, 3000.0},
                {112.24, 7.64, 3100.0},
                {121.89, 7.80, 3200.0}
        };
        public static final double FLYWHEEL_GEAR_RATIO = 29.0 / 45.0;
        public static final long PREP_MS = 500;
        public static final long BLOCKER_OPEN_DELAY_MS = 100;
        public static final long SHOOT_MS = 750;
        public static final double FIRST_GOAL_X = 57.03;
        public static final double FIRST_GOAL_Y = 54.20;
        public static final double TIPPED_HIVE_X = 57.71;
        public static final double TIPPED_HIVE_Y = 86.33;
        public static final double OFFSET_STEP = 0.5;

        /** Project the field position onto the closest segment of the measured shooting lane. */
        public static double lookupFlywheelRpm(double x, double y) {
            if (!Double.isFinite(x) || !Double.isFinite(y)) {
                return FALLBACK_FLYWHEEL_RPM;
            }

            double nearestDistanceSquared = Double.POSITIVE_INFINITY;
            double rpm = FALLBACK_FLYWHEEL_RPM;
            for (int i = 0; i < FLYWHEEL_LOOKUP.length - 1; i++) {
                double[] a = FLYWHEEL_LOOKUP[i];
                double[] b = FLYWHEEL_LOOKUP[i + 1];
                double dx = b[0] - a[0];
                double dy = b[1] - a[1];
                double fraction = ((x - a[0]) * dx + (y - a[1]) * dy) / (dx * dx + dy * dy);
                fraction = Math.max(0.0, Math.min(1.0, fraction));
                double errorX = x - (a[0] + fraction * dx);
                double errorY = y - (a[1] + fraction * dy);
                double distanceSquared = errorX * errorX + errorY * errorY;
                if (distanceSquared < nearestDistanceSquared) {
                    nearestDistanceSquared = distanceSquared;
                    rpm = a[2] + fraction * (b[2] - a[2]);
                }
            }
            return rpm;
        }
    }

    public class transfer {
        public static final String MOTOR_NAME = "transfer";
        public static final double CURRENT_ALERT_AMPS = 8.0;
        public static final double NEUTRAL_POWER = -0.5;
        public static final double INTAKE_POWER = -1.0;
        public static final double REJECT_POWER = 1.0;
        public static final double SHOOT_POWER = -0.8;
        public class pto {
            public static final String SERVO = "pto";
            public static final double ENGAGED = .4;
            public static final double DISENGAGED = .32;
        }
    }
}
