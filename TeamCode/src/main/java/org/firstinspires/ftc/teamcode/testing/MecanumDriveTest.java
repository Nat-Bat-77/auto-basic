package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@TeleOp(name = "Test: Mecanum Drive", group = "Testing")
public class MecanumDriveTest extends LinearOpMode {

    private static final double SLOW_MODE_SCALE = 0.4;
    private static final double SINGLE_WHEEL_POWER = 0.4;

    @Override
    public void runOpMode() {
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

        telemetry.addLine("Mecanum Drive Test ready. Press START.");
        telemetry.update();
        waitForStart();

        while (opModeIsActive()) {
            double flP, blP, brP, frP;
            String mode;

            // Single-wheel check: each wheel should spin FORWARD
            if (gamepad1.dpad_up) {
                flP = SINGLE_WHEEL_POWER; blP = 0; brP = 0; frP = 0;
                mode = "Single wheel: FRONT LEFT";
            } else if (gamepad1.dpad_right) {
                flP = 0; blP = 0; brP = 0; frP = SINGLE_WHEEL_POWER;
                mode = "Single wheel: FRONT RIGHT";
            } else if (gamepad1.dpad_down) {
                flP = 0; blP = 0; brP = SINGLE_WHEEL_POWER; frP = 0;
                mode = "Single wheel: BACK RIGHT";
            } else if (gamepad1.dpad_left) {
                flP = 0; blP = SINGLE_WHEEL_POWER; brP = 0; frP = 0;
                mode = "Single wheel: BACK LEFT";
            } else {
                double y  = -gamepad1.left_stick_y;       // forward / back
                double x  =  gamepad1.left_stick_x * 1.1; // strafe (1.1 counters imperfect strafing)
                double rx =  gamepad1.right_stick_x;      // turn

                double denom = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1.0);
                flP = (y + x + rx) / denom;
                blP = (y - x + rx) / denom;
                frP = (y - x - rx) / denom;
                brP = (y + x - rx) / denom;

                if (gamepad1.left_bumper) {
                    flP *= SLOW_MODE_SCALE; blP *= SLOW_MODE_SCALE;
                    frP *= SLOW_MODE_SCALE; brP *= SLOW_MODE_SCALE;
                    mode = "Drive (SLOW)";
                } else {
                    mode = "Drive";
                }
            }

            fl.setPower(flP);
            bl.setPower(blP);
            br.setPower(brP);
            fr.setPower(frP);

            telemetry.addLine("=== CONTROLS (gamepad 1) ===");
            telemetry.addLine("Left stick: drive + strafe");
            telemetry.addLine("Right stick X: turn");
            telemetry.addLine("Hold LB: slow mode");
            telemetry.addLine("D-pad: spin ONE wheel forward");
            telemetry.addLine("  up=FL  right=FR  down=BR  left=BL");
            telemetry.addLine("If a wheel spins backward, flip its");
            telemetry.addLine("direction in RobotConfig.java");
            telemetry.addLine();
            telemetry.addData("Mode", mode);
            telemetry.addData("FL", "%.2f", flP);
            telemetry.addData("FR", "%.2f", frP);
            telemetry.addData("BL", "%.2f", blP);
            telemetry.addData("BR", "%.2f", brP);
            telemetry.update();
        }
    }
}
