package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/** Intake + first stage transfer (Expansion Hub motor port 0). */
@TeleOp(name = "Test: Intake + 1st Transfer", group = "Testing")
public class IntakeTest extends LinearOpMode {

    @Override
    public void runOpMode() {
        DcMotor intake = hardwareMap.get(DcMotor.class, RobotConfig.INTAKE);
        DcMotorSimple.Direction dir = RobotConfig.INTAKE_DIR;
        intake.setDirection(dir);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        boolean lastX = false;

        telemetry.addLine("Intake Test ready. Press START.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            // Press X to flip direction live while testing
            if (gamepad1.x && !lastX) {
                dir = (dir == DcMotorSimple.Direction.FORWARD)
                        ? DcMotorSimple.Direction.REVERSE
                        : DcMotorSimple.Direction.FORWARD;
                intake.setDirection(dir);
            }
            lastX = gamepad1.x;

            double power = gamepad1.right_trigger - gamepad1.left_trigger;
            intake.setPower(power);

            telemetry.addLine("=== CONTROLS (gamepad 1) ===");
            telemetry.addLine("Right trigger: spin FORWARD (intake)");
            telemetry.addLine("Left trigger: spin REVERSE (outtake)");
            telemetry.addLine("X: flip motor direction");
            telemetry.addLine("Once RT pulls game pieces IN, copy the");
            telemetry.addLine("direction below into RobotConfig.INTAKE_DIR");
            telemetry.addLine();
            telemetry.addData("Direction", dir);
            telemetry.addData("Power", "%.2f", power);
            telemetry.update();
        }
    }
}
