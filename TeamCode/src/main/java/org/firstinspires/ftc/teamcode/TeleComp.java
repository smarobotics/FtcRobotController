package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp(name = "TeleComp.java")
public class TeleComp extends LinearOpMode {

    private DcMotor launcher;
    private DcMotor intake;
    private DcMotor leftRearWheel;
    private DcMotor rightRearWheel;
    private DcMotor launcher2;

    @Override
    public void runOpMode() {
        launcher = hardwareMap.get(DcMotor.class, "motor00");
        launcher2 = hardwareMap.get(DcMotor.class, "motor04");
        leftRearWheel = hardwareMap.get(DcMotor.class, "motor01");
        rightRearWheel = hardwareMap.get(DcMotor.class, "motor02");
        intake = hardwareMap.get(DcMotor.class, "motor03");
        //
        intake.setDirection(DcMotor.Direction.REVERSE);
        launcher.setDirection(DcMotor.Direction.FORWARD);
        launcher2.setDirection(DcMotor.Direction.FORWARD);
        rightRearWheel.setDirection(DcMotor.Direction.FORWARD);
        leftRearWheel.setDirection(DcMotor.Direction.FORWARD);
        //
        waitForStart();
        while (opModeIsActive()) {
            leftRearWheel.setPower(gamepad1.right_stick_x);
            rightRearWheel.setPower(gamepad1.left_stick_x);
            //
            if (gamepad2.left_trigger > 0) {
                launcher.setPower(gamepad2.left_trigger);
            }
            else if (gamepad2.right_trigger > 0) {
                launcher.setPower(-gamepad2.right_trigger);
            }
            else {
                launcher.setPower(0.0);
            }
            if (gamepad2.left_trigger > 0) {
                launcher2.setPower(gamepad2.left_trigger);
            }
            else if (gamepad2.right_trigger > 0) {
                launcher2.setPower(-gamepad2.right_trigger);
            }
            else {
                launcher2.setPower(0.0);
            }

    }
}