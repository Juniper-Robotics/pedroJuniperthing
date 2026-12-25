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
            public static final String LEFT_SERVO = "p1";
            public static final String RIGHT_SERVO = "p2";
            public static final double LEFT_UP = 0.7;
            public static final double RIGHT_UP = (1 - LEFT_UP) + 0.02;
            public static final double LEFT_IN = .43;
            public static final double RIGHT_IN = (1 - LEFT_IN) + 0.02;
            public static final double LEFT_DOWN = .4;
            public static final double RIGHT_DOWN = (1 - LEFT_DOWN) + 0.02;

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
        // Least-squares curvature and Y slope from the eight calibration samples.
        private static final double RPM_PER_X_INCH_SQUARED = 0.12082889;
        private static final double RPM_PER_Y_INCH = -2.51121618;
        private static final double MIN_CALIBRATED_Y = 2.68;
        private static final double MAX_CALIBRATED_Y = 13.58;

        public static final double FLYWHEEL_GEAR_RATIO = 29.0 / 45.0;
        public static final long PREP_MS = 500;
        public static final long BLOCKER_OPEN_DELAY_MS = 100;
        public static final long SHOOT_MS = 750;
        public static final double FIRST_GOAL_X = 57.03;
        public static final double FIRST_GOAL_Y = 54.20;
        public static final double TIPPED_HIVE_X = 57.71;
        public static final double TIPPED_HIVE_Y = 86.33;
        public static final double OFFSET_STEP = 0.5;

        /** Interpolate between nearby samples with quadratic X and linear Y corrections. */
        public static double lookupFlywheelRpm(double x, double y) {
            if (!Double.isFinite(x) || !Double.isFinite(y)) {
                return FALLBACK_FLYWHEEL_RPM;
            }

            int last = FLYWHEEL_LOOKUP.length - 1;
            double sampleX = Math.max(FLYWHEEL_LOOKUP[0][0], Math.min(x, FLYWHEEL_LOOKUP[last][0]));
            double sampleY = Math.max(MIN_CALIBRATED_Y, Math.min(y, MAX_CALIBRATED_Y));

            int upper = 1;
            while (upper < last && sampleX > FLYWHEEL_LOOKUP[upper][0]) {
                upper++;
            }

            double[] left = FLYWHEEL_LOOKUP[upper - 1];
            double[] right = FLYWHEEL_LOOKUP[upper];
            double fraction = (sampleX - left[0]) / (right[0] - left[0]);
            double referenceY = left[1] + fraction * (right[1] - left[1]);
            double interpolatedRpm = left[2] + fraction * (right[2] - left[2]);

            // This quadratic adjustment is zero at both calibration endpoints.
            double xCorrection = RPM_PER_X_INCH_SQUARED * (sampleX - left[0]) * (sampleX - right[0]);
            double yCorrection = RPM_PER_Y_INCH * (sampleY - referenceY);
            return interpolatedRpm + xCorrection + yCorrection;
        }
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
        }
    }
}
