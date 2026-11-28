package org.firstinspires.ftc.teamcode.testing;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

/** Blocker arm servo: Expansion Hub servo port 3. */
@TeleOp(name = "Test: Servo - Blocker Arm", group = "Testing")
public class BlockerArmServoTest extends ServoTestBase {
    @Override protected String servoName() { return RobotConfig.BLOCKER_ARM; }
    @Override protected String label() { return "Blocker Arm"; }
}
