package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

/**
 * Shooter left (Expansion Hub port 3) + right (Expansion Hub port 2).
 *
 * Two modes (press X to switch):
 *  - RPM mode: uses the built-in motor encoders and the SDK velocity PID.
 *  - RAW mode: plain power, one motor at a time, for checking direction,
 *              wiring and encoders. Use this first if anything hums or stalls.
 */
@TeleOp(name = "Test: Shooter RPM", group = "Testing")
public class ShooterTest extends LinearOpMode {

    private static final double PRESET_RPM = 6000;
    private static final double STEP_RPM = 500;
    private static final double MAX_RPM = 6000;
    private static final double RAW_POWER = 1.0;

    @Override
    public void runOpMode() {
        DcMotorEx left  = hardwareMap.get(DcMotorEx.class, RobotConfig.SHOOTER_LEFT);
        DcMotorEx right = hardwareMap.get(DcMotorEx.class, RobotConfig.SHOOTER_RIGHT);

        left.setDirection(RobotConfig.SHOOTER_LEFT_DIR);
        right.setDirection(RobotConfig.SHOOTER_RIGHT_DIR);

        for (DcMotorEx m : new DcMotorEx[]{left, right}) {
            m.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT); // let flywheels coast down
        }

        double targetRpm = 0;
        boolean rawMode = false;
        boolean lastA = false, lastB = false, lastRB = false, lastLB = false, lastX = false;

        telemetry.addLine("Shooter Test ready. Press START.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            // X switches between RPM mode and RAW mode
            if (gamepad1.x && !lastX) {
                rawMode = !rawMode;
                targetRpm = 0;
                left.setPower(0);
                right.setPower(0);
                DcMotor.RunMode mode = rawMode
                        ? DcMotor.RunMode.RUN_WITHOUT_ENCODER
                        : DcMotor.RunMode.RUN_USING_ENCODER;
                left.setMode(mode);
                right.setMode(mode);
            }
            lastX = gamepad1.x;

            String status;

            if (rawMode) {
                // Hold D-pad to run motors at plain power (no PID)
                double lp = 0, rp = 0;
                if (gamepad1.dpad_left)  { lp = RAW_POWER; }
                if (gamepad1.dpad_right) { rp = RAW_POWER; }
                if (gamepad1.dpad_up)    { lp = RAW_POWER; rp = RAW_POWER; }
                left.setPower(lp);
                right.setPower(rp);
                status = String.format("RAW  left=%.2f  right=%.2f", lp, rp);

                // Keep button states fresh so nothing triggers when switching back
                lastA = gamepad1.a;
                lastB = gamepad1.b;
                lastRB = gamepad1.right_bumper;
                lastLB = gamepad1.left_bumper;
            } else {
                // Button edge detection (one step per press)
                if (gamepad1.a && !lastA) targetRpm = 0;
                if (gamepad1.b && !lastB) targetRpm = PRESET_RPM;
                if (gamepad1.right_bumper && !lastRB) targetRpm += STEP_RPM;
                if (gamepad1.left_bumper && !lastLB) targetRpm -= STEP_RPM;
                lastA = gamepad1.a;
                lastB = gamepad1.b;
                lastRB = gamepad1.right_bumper;
                lastLB = gamepad1.left_bumper;

                targetRpm = Math.max(0, Math.min(MAX_RPM, targetRpm));

                if (targetRpm == 0) {
                    left.setPower(0);
                    right.setPower(0);
                } else {
                    double ticksPerSec = rpmToTicksPerSec(targetRpm);
                    left.setVelocity(ticksPerSec);
                    right.setVelocity(ticksPerSec);
                }
                status = String.format("RPM  target=%.0f", targetRpm);
            }

            double leftRpm  = ticksPerSecToRpm(left.getVelocity());
            double rightRpm = ticksPerSecToRpm(right.getVelocity());

            if (rawMode) {
                telemetry.addLine("=== RAW MODE (gamepad 1) ===");
                telemetry.addLine("Hold D-pad LEFT: left motor only");
                telemetry.addLine("Hold D-pad RIGHT: right motor only");
                telemetry.addLine("Hold D-pad UP: both motors");
                telemetry.addLine("X: back to RPM mode");
                telemetry.addLine("Both motors share ONE flywheel, so:");
                telemetry.addLine("1. LEFT alone & RIGHT alone must spin");
                telemetry.addLine("   the wheel the SAME (launch) way.");
                telemetry.addLine("2. With either one held, BOTH RPMs below");
                telemetry.addLine("   should be POSITIVE and about equal.");
                telemetry.addLine("If one RPM is negative, flip that motor's");
                telemetry.addLine("SHOOTER_*_DIR in RobotConfig.");
            } else {
                telemetry.addLine("=== RPM MODE (gamepad 1) ===");
                telemetry.addLine("A: stop (0 RPM)");
                telemetry.addLine("B: 6000 RPM");
                telemetry.addLine("RB: +500 RPM    LB: -500 RPM");
                telemetry.addLine("X: RAW mode (use if it hums/stalls)");
                telemetry.addLine("If it hums and doesn't spin, press A NOW");
            }
            telemetry.addLine();
            telemetry.addData("Mode", status);
            telemetry.addData("Left RPM", "%.0f", leftRpm);
            telemetry.addData("Right RPM", "%.0f", rightRpm);
            telemetry.addData("Avg RPM", "%.0f", (leftRpm + rightRpm) / 2.0);
            if (!rawMode) {
                telemetry.addData("Left error", "%.0f", targetRpm - leftRpm);
                telemetry.addData("Right error", "%.0f", targetRpm - rightRpm);
            }
            telemetry.addData("Left / Right amps", "%.2f / %.2f",
                    left.getCurrent(CurrentUnit.AMPS),
                    right.getCurrent(CurrentUnit.AMPS));
            telemetry.update();
        }

        left.setPower(0);
        right.setPower(0);
    }

    private static double rpmToTicksPerSec(double rpm) {
        return rpm * RobotConfig.SHOOTER_TICKS_PER_REV / 60.0;
    }

    private static double ticksPerSecToRpm(double ticksPerSec) {
        return ticksPerSec * 60.0 / RobotConfig.SHOOTER_TICKS_PER_REV;
    }
}
