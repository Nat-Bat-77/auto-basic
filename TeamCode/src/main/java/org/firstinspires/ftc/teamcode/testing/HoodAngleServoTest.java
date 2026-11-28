package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Hood angle servo: Expansion Hub servo port 0. */
@TeleOp(name = "Test: Servo - Hood Angle", group = "Testing")
public class HoodAngleServoTest extends ServoTestBase {
    @Override protected String servoName() { return RobotConfig.HOOD_ANGLE; }
    @Override protected String label() { return "Hood Angle"; }
}
