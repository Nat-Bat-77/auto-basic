package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Flower servo: Control Hub servo port 3. */
@TeleOp(name = "Test: Servo - Flower", group = "Testing")
public class FlowerServoTest extends ServoTestBase {
    @Override protected String servoName() { return RobotConfig.FLOWER; }
    @Override protected String label() { return "Flower"; }
}
