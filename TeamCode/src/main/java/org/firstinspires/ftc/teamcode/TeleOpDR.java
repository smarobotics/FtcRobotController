package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TeleOpDR.java")
public class TeleOpDR extends LinearOpMode {

    private DcMotor leftRearWheel;
    private DcMotor rightRearWheel;

    @Override
    public void runOpMode() {

        leftRearWheel = hardwareMap.get(DcMotor.class, "motor01");
        rightRearWheel = hardwareMap.get(DcMotor.class, "motor02");

        // motor05rand = hardwareMap.get(DcMotor.class, "motor05");
        //

        rightRearWheel.setDirection(DcMotor.Direction.REVERSE);
        leftRearWheel.setDirection(DcMotor.Direction.FORWARD);

        //
        waitForStart();
        while (opModeIsActive()) {
            leftRearWheel.setPower(gamepad1.right_stick_x);
            rightRearWheel.setPower(gamepad1.left_stick_x);

        }

    }
}