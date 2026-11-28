package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.testing.RobotConfig;

/**
 * Biohuzz Autonomous - Task 1: drive straight FORWARD, then stop.
 *
 * How it works (time-based):
 *   1. Waits for START (the robot does not move during INIT).
 *   2. Gently ramps the wheels up to DRIVE_POWER over RAMP_SECONDS
 *      (avoids wheel slip and the robot jerking/tipping).
 *   3. Keeps driving forward until DRIVE_SECONDS has passed.
 *   4. Stops all four wheels (BRAKE) and holds still for the rest of auto.
 *
 * "Forward" is the same direction as pushing the left stick UP in
 * Biohuzz TeleOp, because it uses the same motor names and directions
 * from testing/RobotConfig.java.
 *
 * TUNING: set the robot on the field, run it, measure how far it went,
 * then change DRIVE_SECONDS (longer = farther). Distance per second
 * changes with battery charge, so test with a charged battery.
 *
 * After auto ends, the Driver Station will pre-select "Biohuzz TeleOp".
 */
@Autonomous(name = "Biohuzz Auto: Drive Forward", group = "Competition",
        preselectTeleOp = "Biohuzz TeleOp")
public class BiohuzzAutoDriveForward extends LinearOpMode {

    // ===================== SETTINGS - CHANGE THESE =====================
    /** Wheel power while driving, 0.0 - 1.0. Keep it low (0.3 - 0.5) at first. */
    static final double DRIVE_POWER = 0.4;

    /** Total time to drive forward, in seconds (includes the ramp-up). */
    static final double DRIVE_SECONDS = 1.5;

    /** Time to ramp from 0 to DRIVE_POWER, in seconds. */
    static final double RAMP_SECONDS = 0.3;

    /** Optional wait after START before moving (e.g. to let an alliance partner go first). */
    static final double START_DELAY_SECONDS = 0.0;
    // ===================================================================

    private DcMotor fl, bl, br, fr;

    @Override
    public void runOpMode() {
        // ---------- Drivetrain (same setup as Biohuzz TeleOp) ----------
        fl = hardwareMap.get(DcMotor.class, RobotConfig.FRONT_LEFT);
        bl = hardwareMap.get(DcMotor.class, RobotConfig.BACK_LEFT);
        br = hardwareMap.get(DcMotor.class, RobotConfig.BACK_RIGHT);
        fr = hardwareMap.get(DcMotor.class, RobotConfig.FRONT_RIGHT);
        fl.setDirection(RobotConfig.FRONT_LEFT_DIR);
        bl.setDirection(RobotConfig.BACK_LEFT_DIR);
        br.setDirection(RobotConfig.BACK_RIGHT_DIR);
        fr.setDirection(RobotConfig.FRONT_RIGHT_DIR);
        for (DcMotor m : new DcMotor[]{fl, bl, br, fr}) {
            m.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            m.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }
        setDrivePower(0);

        telemetry.addLine("Biohuzz Auto: Drive Forward ready.");
        telemetry.addData("Plan", "forward at %.2f power for %.1f s", DRIVE_POWER, DRIVE_SECONDS);
        telemetry.addLine("Robot will NOT move until START.");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;

        ElapsedTime timer = new ElapsedTime();

        // ---------- Optional start delay ----------
        while (opModeIsActive() && timer.seconds() < START_DELAY_SECONDS) {
            telemetry.addData("Step", "waiting %.1f s", START_DELAY_SECONDS - timer.seconds());
            telemetry.update();
        }

        // ---------- Step 1: drive forward ----------
        timer.reset();
        while (opModeIsActive() && timer.seconds() < DRIVE_SECONDS) {
            double t = timer.seconds();
            double power = (RAMP_SECONDS > 0 && t < RAMP_SECONDS)
                    ? DRIVE_POWER * (t / RAMP_SECONDS)
                    : DRIVE_POWER;
            setDrivePower(power);

            telemetry.addData("Step", "1 - DRIVING FORWARD");
            telemetry.addData("Time", "%.2f / %.2f s", t, DRIVE_SECONDS);
            telemetry.addData("Power", "%.2f", power);
            telemetry.update();
        }

        // ---------- Stop and hold ----------
        setDrivePower(0);
        while (opModeIsActive()) {
            telemetry.addData("Step", "DONE - stopped");
            telemetry.update();
            sleep(50);
        }
    }

    /** Same power on all four mecanum wheels = straight forward (negative = backward). */
    private void setDrivePower(double power) {
        fl.setPower(power);
        bl.setPower(power);
        br.setPower(power);
        fr.setPower(power);
    }
}
