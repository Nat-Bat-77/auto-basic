package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * ONE place for every hardware name on the robot.
 *
 * The strings below must match the names typed into the Driver Station
 * robot configuration EXACTLY (case-sensitive).
 *
 * Directions are also kept here so that once you find the right direction
 * in a test OpMode, you only change it in this file.
 */
public final class RobotConfig {

    private RobotConfig() {}

    // ======================= CONTROL HUB =======================

    // Motors
    // NOTE: the Driver Station names were given from the OTHER end of the robot,
    // so each wheel's DS name is the diagonally opposite wheel. The left side of
    // each line is the REAL wheel (front = the end the drivers call front).
    public static final String BACK_LEFT   = "frontRight";  // Control Hub motor port 0
    public static final String FRONT_LEFT  = "backRight";   // Control Hub motor port 1
    public static final String FRONT_RIGHT = "backLeft";    // Control Hub motor port 2
    public static final String BACK_RIGHT  = "frontLeft";   // Control Hub motor port 3

    // I2C
    public static final String PINPOINT    = "pinpoint";    // Control Hub I2C bus 2 (goBILDA Pinpoint)

    // Servos
    public static final String FLOWER      = "flower";      // Control Hub servo port 3

    // ======================= EXPANSION HUB =======================

    // Motors
    public static final String INTAKE        = "intake";        // Expansion Hub motor port 0 (intake + 1st stage transfer)
    public static final String TRANSFER      = "transfer";      // Expansion Hub motor port 1 (2nd + 3rd stage transfer)
    public static final String SHOOTER_RIGHT = "shooterRight";  // Expansion Hub motor port 2
    public static final String SHOOTER_LEFT  = "shooterLeft";   // Expansion Hub motor port 3

    // Servos
    public static final String HOOD_ANGLE  = "hoodAngle";   // Expansion Hub servo port 0
    public static final String BLOCKER_ARM = "blockerArm";  // Expansion Hub servo port 3

    // ======================= DIRECTIONS =======================
    // Change these once you've confirmed what works on the robot.

    // Mecanum: each physical motor keeps the same direction it had before the remap
    public static final DcMotorSimple.Direction FRONT_LEFT_DIR  = DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction BACK_LEFT_DIR   = DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction FRONT_RIGHT_DIR = DcMotorSimple.Direction.FORWARD;
    public static final DcMotorSimple.Direction BACK_RIGHT_DIR  = DcMotorSimple.Direction.FORWARD;

    // TODO: confirm intake on robot
    public static final DcMotorSimple.Direction INTAKE_DIR   = DcMotorSimple.Direction.FORWARD;
    // Transfer: confirmed on robot
    public static final DcMotorSimple.Direction TRANSFER_DIR = DcMotorSimple.Direction.REVERSE;

    // Shooter: both motors drive the SAME flywheel shaft (one on each side).
    public static final DcMotorSimple.Direction SHOOTER_LEFT_DIR  = DcMotorSimple.Direction.FORWARD;
    public static final DcMotorSimple.Direction SHOOTER_RIGHT_DIR = DcMotorSimple.Direction.REVERSE;

    // ======================= SHOOTER =======================

    /** Encoder ticks per motor revolution. goBILDA 5203 6000rpm (1:1) / bare motor = 28. */
    public static final double SHOOTER_TICKS_PER_REV = 28.0;

    /** Highest RPM the code will ever ask for (motor no-load speed is ~5800-6000). */
    public static final double SHOOTER_MAX_RPM = 6000;

    // Shooter velocity PIDF (REV hub units)
    public static final double SHOOTER_P = 180;
    public static final double SHOOTER_I = 3.0;
    public static final double SHOOTER_D = 0.0;
    public static final double SHOOTER_F = 11.7;

    // ======================= SERVO POSITIONS (tested on robot) =======================

    public static final double FLOWER_UP   = 0.40;  // start position
    public static final double FLOWER_DOWN = 0.80;

    public static final double BLOCKER_BLOCKING = 0.35;  // start position, holds balls back
    public static final double BLOCKER_OPEN     = 0.60;  // out of the way, feeding the shooter

    public static final double HOOD_DOWN = 0.10;  // normal / rest position
    // Hood safe travel limits. TODO: narrow these once you know where the hood hits its hard stops.
    public static final double HOOD_MIN = 0.0;
    public static final double HOOD_MAX = 1.0;
}