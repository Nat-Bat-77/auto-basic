package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Use this to find the 4 shooting presets (X / Y / B / A) for BiohuzzTeleOp.
 *
 * Same driving, intake, feeding and flower controls as the match TeleOp,
 * but driver 2 sets RPM and hood directly instead of using presets.
 * Drive to a shooting spot, adjust until shots go in, then copy the
 * RPM + HOOD numbers from telemetry into BiohuzzTeleOp.
 *
 * DRIVER 1: same as match (drive, RT intake, LT spit 1st stage)
 * DRIVER 2:
 *   D-pad up / down     +100 / -100 RPM
 *   Y / A               +500 / -500 RPM
 *   D-pad right / left  hood +0.01 / -0.01 (fine)
 *   B / X               hood +0.05 / -0.05 (coarse)
 *   BACK                shooter off
 *   RT >= 0.3 (hold)    FEED (blocker open, intake + transfer at RT)
 *   LT                  reverse intake + transfer
 *   RB                  toggle flower
 */
@TeleOp(name = "Tune: Shooter Presets", group = "Testing")
public class ShooterPresetTuner extends LinearOpMode {

    static final double RPM_SMALL  = 100;
    static final double RPM_BIG    = 500;
    static final double HOOD_SMALL = 0.01;
    static final double HOOD_BIG   = 0.05;

    static final double FEED_THRESHOLD      = 0.3;
    static final double TRIGGER_DEADBAND    = 0.05;
    static final double READY_TOLERANCE_RPM = 150;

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
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
            m.setVelocityPIDFCoefficients(
                    RobotConfig.SHOOTER_P, RobotConfig.SHOOTER_I,
                    RobotConfig.SHOOTER_D, RobotConfig.SHOOTER_F);
        }

        // ---------- Servos ----------
        Servo hood    = hardwareMap.get(Servo.class, RobotConfig.HOOD_ANGLE);
        Servo blocker = hardwareMap.get(Servo.class, RobotConfig.BLOCKER_ARM);
        Servo flower  = hardwareMap.get(Servo.class, RobotConfig.FLOWER);

        // ---------- State ----------
        double targetRpm = 0;
        double hoodPos = RobotConfig.HOOD_DOWN;
        boolean flowerDown = false;

        Edge up2 = new Edge(), down2 = new Edge(), y2 = new Edge(), a2 = new Edge();
        Edge right2 = new Edge(), left2 = new Edge(), b2 = new Edge(), x2 = new Edge();
        Edge back2 = new Edge(), rb2 = new Edge();

        telemetry.addLine("Shooter Preset Tuner ready.");
        telemetry.addLine("On START: shooter 0 RPM, hood down.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {

            // ================= DRIVER 1: DRIVE =================
            double y  = -gamepad1.left_stick_y;
            double x  =  gamepad1.left_stick_x * 1.1;
            double rx =  gamepad1.right_stick_x;
            double denom = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
            fl.setPower((y + x + rx) / denom);
            bl.setPower((y - x + rx) / denom);
            fr.setPower((y - x - rx) / denom);
            br.setPower((y + x - rx) / denom);

            // ================= DRIVER 2: RPM + HOOD =================
            if (up2.pressed(gamepad2.dpad_up))     targetRpm += RPM_SMALL;
            if (down2.pressed(gamepad2.dpad_down)) targetRpm -= RPM_SMALL;
            if (y2.pressed(gamepad2.y))            targetRpm += RPM_BIG;
            if (a2.pressed(gamepad2.a))            targetRpm -= RPM_BIG;
            if (back2.pressed(gamepad2.back))      targetRpm = 0;

            if (right2.pressed(gamepad2.dpad_right)) hoodPos += HOOD_SMALL;
            if (left2.pressed(gamepad2.dpad_left))   hoodPos -= HOOD_SMALL;
            if (b2.pressed(gamepad2.b))              hoodPos += HOOD_BIG;
            if (x2.pressed(gamepad2.x))              hoodPos -= HOOD_BIG;

            targetRpm = clamp(targetRpm, 0, RobotConfig.SHOOTER_MAX_RPM);
            hoodPos = clamp(Math.round(hoodPos * 100.0) / 100.0,
                    RobotConfig.HOOD_MIN, RobotConfig.HOOD_MAX);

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
            boolean feeding = gamepad2.right_trigger >= FEED_THRESHOLD;

            if (feeding) {
                intakePower   = gamepad2.right_trigger;
                transferPower = gamepad2.right_trigger;
            } else if (gamepad2.left_trigger > TRIGGER_DEADBAND) {
                intakePower   = -gamepad2.left_trigger;
                transferPower = -gamepad2.left_trigger;
            } else if (gamepad1.right_trigger > TRIGGER_DEADBAND) {
                intakePower   = gamepad1.right_trigger;
                transferPower = gamepad1.right_trigger;
            } else if (gamepad1.left_trigger > TRIGGER_DEADBAND) {
                intakePower   = -gamepad1.left_trigger;
                transferPower = gamepad1.left_trigger / 3.0;
            } else {
                intakePower = 0;
                transferPower = 0;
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

            telemetry.addLine("=== COPY INTO BiohuzzTeleOp PRESET ===");
            telemetry.addData("RPM", "%.0f", targetRpm);
            telemetry.addData("HOOD", "%.2f", hoodPos);
            telemetry.addLine();
            telemetry.addData("Shooter", shooterState);
            telemetry.addData("Actual L / R", "%.0f / %.0f", leftRpm, rightRpm);
            telemetry.addData("Blocker", feeding ? "OPEN - feeding" : "BLOCKING");
            telemetry.addData("Flower", flowerDown ? "DOWN" : "UP");
            telemetry.addLine();
            telemetry.addLine("D2: dpad U/D rpm +/-100 | Y/A rpm +/-500");
            telemetry.addLine("D2: dpad R/L hood +/-0.01 | B/X hood +/-0.05");
            telemetry.addLine("D2: BACK shooter off | RT feed | LT reverse");
            telemetry.addLine("D1: drive, RT intake, LT spit");
            telemetry.update();
        }
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
