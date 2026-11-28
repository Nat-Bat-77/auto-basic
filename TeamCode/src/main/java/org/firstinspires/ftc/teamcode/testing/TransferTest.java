package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/** Second + third stage transfer (Expansion Hub motor port 1). */
@TeleOp(name = "Test: 2nd + 3rd Transfer", group = "Testing")
public class TransferTest extends LinearOpMode {

    @Override
    public void runOpMode() {
        DcMotor transfer = hardwareMap.get(DcMotor.class, RobotConfig.TRANSFER);
        DcMotorSimple.Direction dir = RobotConfig.TRANSFER_DIR;
        transfer.setDirection(dir);
        transfer.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        boolean lastX = false;

        telemetry.addLine("Transfer Test ready. Press START.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            // Press X to flip direction live while testing
            if (gamepad1.x && !lastX) {
                dir = (dir == DcMotorSimple.Direction.FORWARD)
                        ? DcMotorSimple.Direction.REVERSE
                        : DcMotorSimple.Direction.FORWARD;
                transfer.setDirection(dir);
            }
            lastX = gamepad1.x;

            double power = gamepad1.right_trigger - gamepad1.left_trigger;
            transfer.setPower(power);

            telemetry.addLine("=== CONTROLS (gamepad 1) ===");
            telemetry.addLine("Right trigger: spin FORWARD (toward shooter)");
            telemetry.addLine("Left trigger: spin REVERSE");
            telemetry.addLine("X: flip motor direction");
            telemetry.addLine("Once RT feeds toward the shooter, copy the");
            telemetry.addLine("direction below into RobotConfig.TRANSFER_DIR");
            telemetry.addLine();
            telemetry.addData("Direction", dir);
            telemetry.addData("Power", "%.2f", power);
            telemetry.update();
        }
    }
}
