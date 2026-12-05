package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TeleOp1.java")
public class TeleOp1 extends LinearOpMode {

    private DcMotor launcher;
    private DcMotor intake;
    private DcMotor leftRearWheel;
    private DcMotor rightRearWheel;
    private DcMotor next;

    @Override
    public void runOpMode() {
        launcher = hardwareMap.get(DcMotor.class, "motor00");
        intake = hardwareMap.get(DcMotor.class, "motor03");
        leftRearWheel = hardwareMap.get(DcMotor.class, "motor01");
        rightRearWheel = hardwareMap.get(DcMotor.class, "motor02");
        next = hardwareMap.get(DcMotor.class, "motor04");

        // motor05rand = hardwareMap.get(DcMotor.class, "motor05");
        //
        intake.setDirection(DcMotor.Direction.REVERSE);
        launcher.setDirection(DcMotor.Direction.REVERSE);
        rightRearWheel.setDirection(DcMotor.Direction.FORWARD);
        leftRearWheel.setDirection(DcMotor.Direction.FORWARD);
        next.setDirection(DcMotor.Direction.FORWARD);
        //
        waitForStart();
        while (opModeIsActive()) {
            leftRearWheel.setPower(gamepad1.right_stick_x);
            rightRearWheel.setPower(gamepad1.left_stick_x);
            if (gamepad2.circle) {
                intake.setPower(1.0);
            }
            if (gamepad2.square) {
                intake.setPower(-1.0);
            }
            if (gamepad2.cross) {
                intake.setPower(0.0);
            }
            if (gamepad2.dpad_right) {
                next.setPower(-1.0);
            }
            if (gamepad2.dpad_left) {
                next.setPower(1.0);
            }
            if (gamepad2.dpad_down) {
                next.setPower(0.0);
            }
            if (gamepad2.left_trigger > 0) {
                launcher.setPower(gamepad2.left_trigger);
            }
            else if (gamepad2.right_trigger > 0) {
                launcher.setPower(-gamepad2.right_trigger);
            }
            else {
                launcher.setPower(0.0); // Stop
            }
        }

    }
}