package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.Servo;

/**
 * Shared logic for the single-servo test OpModes.
 * Each servo test just extends this and returns its config name.
 */
public abstract class ServoTestBase extends LinearOpMode {

    private static final double START_POS = 0.5;
    private static final double STEP = 0.05;

    /** Config name from RobotConfig. */
    protected abstract String servoName();

    /** Readable label for telemetry. */
    protected abstract String label();

    @Override
    public void runOpMode() {
        Servo servo = hardwareMap.get(Servo.class, servoName());

        double pos = START_POS;
        boolean lastRB = false, lastLB = false, lastA = false;

        telemetry.addLine(label() + " Servo Test ready.");
        telemetry.addLine("Servo will move to 0.5 when you press START.");
        telemetry.update();
        waitForStart();

        servo.setPosition(pos);

        while (opModeIsActive()) {
            if (gamepad1.right_bumper && !lastRB) pos += STEP;
            if (gamepad1.left_bumper && !lastLB)  pos -= STEP;
            if (gamepad1.a && !lastA)             pos = START_POS;
            lastRB = gamepad1.right_bumper;
            lastLB = gamepad1.left_bumper;
            lastA = gamepad1.a;

            pos = Math.max(0.0, Math.min(1.0, pos));
            pos = Math.round(pos * 100.0) / 100.0; // avoid 0.30000000004 drift
            servo.setPosition(pos);

            telemetry.addLine("=== CONTROLS (gamepad 1) ===");
            telemetry.addLine("RB: +0.05    LB: -0.05");
            telemetry.addLine("A: back to 0.5");
            telemetry.addLine("Write down the positions you need");
            telemetry.addLine("(e.g. open / closed, min / max angle)");
            telemetry.addLine();
            telemetry.addData("Servo", "%s (\"%s\")", label(), servoName());
            telemetry.addData("Position", "%.2f", pos);
            telemetry.update();
        }
    }
}
