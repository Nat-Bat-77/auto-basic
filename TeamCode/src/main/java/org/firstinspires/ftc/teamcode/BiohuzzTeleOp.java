package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.testing.RobotConfig;

/**
 * Biohuzz match TeleOp.
 *
 * DRIVER 1 (gamepad1)
 *   Left stick        drive + strafe
 *   Right stick X     turn
 *   RT (variable)     intake + 2nd/3rd transfer IN at RT power
 *   LT (variable)     intake / 1st stage OUT at LT power,
 *                     2nd/3rd transfer IN at LT/3 power
 *
 * DRIVER 2 (gamepad2) - overrides driver 1 on intake/transfer
 *   X / Y / B / A     shooting presets (sets shooter RPM + hood)
 *   BACK              shooter off, hood down
 *   D-pad up / down   +100 / -100 RPM on ALL presets
 *   D-pad right/left  +0.05 / -0.05 hood on ALL presets
 *   RT >= 0.3 (hold)  FEED: blocker open, intake + transfer at RT power
 *   LT (variable)     reverse intake + transfer at LT power
 *   RB                toggle flower up / down
 *
 * Servo positions, motor directions and shooter PIDF live in testing/RobotConfig.java.
 */
@TeleOp(name = "Biohuzz TeleOp", group = "Competition")
public class BiohuzzTeleOp extends LinearOpMode {

    // =====================================================================
    //  SHOOTING PRESETS - FILL THESE IN after testing with
    //  "Tune: Shooter Presets" (in the Testing group).
    //    RPM  = shooter motor RPM (0 - 6000)
    //    HOOD = hood servo position (0.10 = normal down)
    //  Placeholders below: the hood stays down until you fill these in.
    // =====================================================================
    static final double PRESET_X_RPM = 3000, PRESET_X_HOOD = 0.10; // TODO
    static final double PRESET_Y_RPM = 3500, PRESET_Y_HOOD = 0.10; // TODO
    static final double PRESET_B_RPM = 4000, PRESET_B_HOOD = 0.10; // TODO
    static final double PRESET_A_RPM = 4500, PRESET_A_HOOD = 0.10; // TODO

    // In-match trim steps (driver 2 d-pad), applied to every preset
    static final double RPM_STEP  = 100;
    static final double HOOD_STEP = 0.05;

    // Triggers
    static final double FEED_THRESHOLD   = 0.3;   // driver 2 RT must be at least this to feed
    static final double TRIGGER_DEADBAND = 0.05;

    /** Telemetry shows READY when both shooter motors are within this many RPM of target. Display only. */
    static final double READY_TOLERANCE_RPM = 150;

    private enum Preset { OFF, X, Y, B, A }

    /** Rising-edge detector: true only on the loop the button is first pressed. */
    private static class Edge {
        private boolean last = false;

        boolean pressed(boolean now) {
            boolean rose = now && !last;
            last = now;
            return rose;
        }
    }

    @Override
    public void runOpMode() {
        for (LynxModule hub : hardwareMap.getAll(LynxModule.class)) {
            hub.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }

        // ---------- Drivetrain ----------
        DcMotor fl = hardwareMap.get(DcMotor.class, RobotConfig.FRONT_LEFT);
        DcMotor bl = hardwareMap.get(DcMotor.class, RobotConfig.BACK_LEFT);
        DcMotor br = hardwareMap.get(DcMotor.class, RobotConfig.BACK_RIGHT);
        DcMotor fr = hardwareMap.get(DcMotor.class, RobotConfig.FRONT_RIGHT);
        fl.setDirection(RobotConfig.FRONT_LEFT_DIR);
        bl.setDirection(RobotConfig.BACK_LEFT_DIR);
        br.setDirection(RobotConfig.BACK_RIGHT_DIR);
        fr.setDirection(RobotConfig.FRONT_RIGHT_DIR);
        for (DcMotor m : new DcMotor[]{fl, bl, br, fr}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        // ---------- Intake / transfer ----------
        DcMotor intake   = hardwareMap.get(DcMotor.class, RobotConfig.INTAKE);
        DcMotor transfer = hardwareMap.get(DcMotor.class, RobotConfig.TRANSFER);
        intake.setDirection(RobotConfig.INTAKE_DIR);
        transfer.setDirection(RobotConfig.TRANSFER_DIR);
        for (DcMotor m : new DcMotor[]{intake, transfer}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        // ---------- Shooter ----------
        DcMotorEx shooterL = hardwareMap.get(DcMotorEx.class, RobotConfig.SHOOTER_LEFT);
        DcMotorEx shooterR = hardwareMap.get(DcMotorEx.class, RobotConfig.SHOOTER_RIGHT);
        shooterL.setDirection(RobotConfig.SHOOTER_LEFT_DIR);
        shooterR.setDirection(RobotConfig.SHOOTER_RIGHT_DIR);
        for (DcMotorEx m : new DcMotorEx[]{shooterL, shooterR}) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT); // flywheel coasts down
            m.setVelocityPIDFCoefficients(
                    RobotConfig.SHOOTER_P, RobotConfig.SHOOTER_I,
                    RobotConfig.SHOOTER_D, RobotConfig.SHOOTER_F);
        }

        // ---------- Servos ----------
        Servo hood    = hardwareMap.get(Servo.class, RobotConfig.HOOD_ANGLE);
        Servo blocker = hardwareMap.get(Servo.class, RobotConfig.BLOCKER_ARM);
        Servo flower  = hardwareMap.get(Servo.class, RobotConfig.FLOWER);

        // ---------- State ----------
        Preset preset = Preset.OFF;
        double rpmOffset = 0;
        double hoodOffset = 0;
        boolean flowerDown = false;

        Edge x2 = new Edge(), y2 = new Edge(), b2 = new Edge(), a2 = new Edge();
        Edge back2 = new Edge(), rb2 = new Edge();
        Edge up2 = new Edge(), down2 = new Edge(), left2 = new Edge(), right2 = new Edge();

        telemetry.addLine("Biohuzz TeleOp ready.");
        telemetry.addLine("On START: shooter 0 RPM, hood down,");
        telemetry.addLine("blocker blocking, flower up.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {

            // ================= DRIVER 1: DRIVE =================
            double y  = -gamepad1.left_stick_y;
            double x  =  gamepad1.left_stick_x * 1.1; // counter imperfect strafing
            double rx =  gamepad1.right_stick_x;
            double denom = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            fl.setPower((y + x + rx) / denom);
            bl.setPower((y - x + rx) / denom);
            fr.setPower((y - x - rx) / denom);
            br.setPower((y + x - rx) / denom);

            // ================= DRIVER 2: PRESETS + TRIM =================
            if (x2.pressed(gamepad2.x)) preset = Preset.X;
            if (y2.pressed(gamepad2.y)) preset = Preset.Y;
            if (b2.pressed(gamepad2.b)) preset = Preset.B;
            if (a2.pressed(gamepad2.a)) preset = Preset.A;
            if (back2.pressed(gamepad2.back)) preset = Preset.OFF;

            if (up2.pressed(gamepad2.dpad_up))       rpmOffset  += RPM_STEP;
            if (down2.pressed(gamepad2.dpad_down))   rpmOffset  -= RPM_STEP;
            if (right2.pressed(gamepad2.dpad_right)) hoodOffset += HOOD_STEP;
            if (left2.pressed(gamepad2.dpad_left))   hoodOffset -= HOOD_STEP;
            hoodOffset = Math.round(hoodOffset * 100.0) / 100.0; // avoid floating-point drift

            double targetRpm;
            double hoodPos;
            if (preset == Preset.OFF) {
                targetRpm = 0;
                hoodPos = RobotConfig.HOOD_DOWN;
            } else {
                targetRpm = clamp(presetRpm(preset) + rpmOffset, 0, RobotConfig.SHOOTER_MAX_RPM);
                hoodPos = clamp(presetHood(preset) + hoodOffset, RobotConfig.HOOD_MIN, RobotConfig.HOOD_MAX);
            }

            if (targetRpm <= 0) {
                shooterL.setPower(0);
                shooterR.setPower(0);
            } else {
                double ticksPerSec = targetRpm * RobotConfig.SHOOTER_TICKS_PER_REV / 60.0;
                shooterL.setVelocity(ticksPerSec);
                shooterR.setVelocity(ticksPerSec);
            }
            hood.setPosition(hoodPos);

            // ======= INTAKE / TRANSFER / BLOCKER (driver 2 overrides driver 1) =======
            double intakePower;
            double transferPower;
            String feedSource;
            boolean feeding = gamepad2.right_trigger >= FEED_THRESHOLD;

            if (feeding) {
                intakePower   = gamepad2.right_trigger;
                transferPower = gamepad2.right_trigger;
                feedSource = "D2 FEEDING";
            } else if (gamepad2.left_trigger > TRIGGER_DEADBAND) {
                intakePower   = -gamepad2.left_trigger;
                transferPower = -gamepad2.left_trigger;
                feedSource = "D2 REVERSE ALL";
            } else if (gamepad1.right_trigger > TRIGGER_DEADBAND) {
                intakePower   = gamepad1.right_trigger;
                transferPower = gamepad1.right_trigger;
                feedSource = "D1 INTAKE";
            } else if (gamepad1.left_trigger > TRIGGER_DEADBAND) {
                intakePower   = -gamepad1.left_trigger;
                transferPower = gamepad1.left_trigger / 3.0;
                feedSource = "D1 SPIT 1st stage";
            } else {
                intakePower = 0;
                transferPower = 0;
                feedSource = "idle";
            }
            intake.setPower(intakePower);
            transfer.setPower(transferPower);
            blocker.setPosition(feeding ? RobotConfig.BLOCKER_OPEN : RobotConfig.BLOCKER_BLOCKING);

            // ================= FLOWER =================
            if (rb2.pressed(gamepad2.right_bumper)) flowerDown = !flowerDown;
            flower.setPosition(flowerDown ? RobotConfig.FLOWER_DOWN : RobotConfig.FLOWER_UP);

            // ================= TELEMETRY =================
            double leftRpm  = shooterL.getVelocity() * 60.0 / RobotConfig.SHOOTER_TICKS_PER_REV;
            double rightRpm = shooterR.getVelocity() * 60.0 / RobotConfig.SHOOTER_TICKS_PER_REV;

            String shooterState;
            if (targetRpm <= 0) {
                shooterState = "OFF";
            } else if (Math.abs(targetRpm - leftRpm) <= READY_TOLERANCE_RPM
                    && Math.abs(targetRpm - rightRpm) <= READY_TOLERANCE_RPM) {
                shooterState = "READY";
            } else {
                shooterState = "spinning up";
            }

            telemetry.addData("Shooter", "%s  [preset %s]", shooterState, preset);
            telemetry.addData("Target RPM", "%.0f", targetRpm);
            telemetry.addData("Actual L / R", "%.0f / %.0f", leftRpm, rightRpm);
            telemetry.addData("Hood", "%.2f", hoodPos);
            telemetry.addData("Trim", "RPM %+.0f | hood %+.2f", rpmOffset, hoodOffset);
            telemetry.addData("Blocker", feeding ? "OPEN - feeding" : "BLOCKING");
            telemetry.addData("Flower", flowerDown ? "DOWN" : "UP");
            telemetry.addData("Intake / Transfer", "%.2f / %.2f  (%s)",
                    intakePower, transferPower, feedSource);
            telemetry.addLine();
            telemetry.addLine("D2: X/Y/B/A preset | BACK shooter off");
            telemetry.addLine("D2: dpad U/D rpm +/-100 | R/L hood +/-0.05");
            telemetry.addLine("D2: RT feed | LT reverse all | RB flower");
            telemetry.update();
        }
    }

    private static double presetRpm(Preset p) {
        switch (p) {
            case X: return PRESET_X_RPM;
            case Y: return PRESET_Y_RPM;
            case B: return PRESET_B_RPM;
            case A: return PRESET_A_RPM;
            default: return 0;
        }
    }

    private static double presetHood(Preset p) {
        switch (p) {
            case X: return PRESET_X_HOOD;
            case Y: return PRESET_Y_HOOD;
            case B: return PRESET_B_HOOD;
            case A: return PRESET_A_HOOD;
            default: return RobotConfig.HOOD_DOWN;
        }
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
