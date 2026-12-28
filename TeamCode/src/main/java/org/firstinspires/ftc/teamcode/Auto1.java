package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;

@Autonomous(name = "Auto1")
public class Auto1 extends LinearOpMode {

    private DcMotor launcher;
    private DcMotor intake;
    private DcMotor leftRearWheel;
    private DcMotor rightRearWheel;
    private DcMotor next;

    // Encoder constants
    static final double TICKS_PER_REV = 537.7;
    double targetRotations = 4.0;
    int targetTicks = (int) (targetRotations * TICKS_PER_REV);

    @Override
    public void runOpMode() {
        // Hardware Mapping - Matching TeleOp1 configuration
        launcher = hardwareMap.get(DcMotor.class, "motor00");
        leftRearWheel = hardwareMap.get(DcMotor.class, "motor01");
        rightRearWheel = hardwareMap.get(DcMotor.class, "motor02");
        intake = hardwareMap.get(DcMotor.class, "motor03");
        next = hardwareMap.get(DcMotor.class, "motor04");

        // Motor Directions
        intake.setDirection(DcMotor.Direction.REVERSE);
        launcher.setDirection(DcMotor.Direction.REVERSE);
        rightRearWheel.setDirection(DcMotor.Direction.FORWARD);
        leftRearWheel.setDirection(DcMotor.Direction.FORWARD);
        next.setDirection(DcMotor.Direction.FORWARD);

        // Reset Encoders
        leftRearWheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        rightRearWheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        
        leftRearWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightRearWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addData("Status", "Initialized - Auto1 Ready");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {
            // Drive forward 4 rotations
            telemetry.addData("Status", "Driving Forward");
            telemetry.update();
            driveForward(targetTicks, 0.6);
            
            sleep(1000); // Wait 1 second
            
            // Drive "opposite" — back to the start (position 0)
            telemetry.addData("Status", "Driving Backward");
            telemetry.update();
            driveForward(0, 0.6);
            
            telemetry.addData("Status", "Sequence Complete");
            telemetry.update();
        }
    }

    public void driveForward(int ticks, double power) {
        leftRearWheel.setTargetPosition(ticks);
        rightRearWheel.setTargetPosition(ticks);

        leftRearWheel.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightRearWheel.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        leftRearWheel.setPower(power);
        rightRearWheel.setPower(power);

        while (opModeIsActive() && (leftRearWheel.isBusy() || rightRearWheel.isBusy())) {
            telemetry.addData("Path", "Driving to %d", ticks);
            telemetry.addData("Working", "L: %d, R: %d", 
                    leftRearWheel.getCurrentPosition(), rightRearWheel.getCurrentPosition());
            telemetry.update();
        }

        // Stop all motion
        leftRearWheel.setPower(0);
        rightRearWheel.setPower(0);

        // Turn off RUN_TO_POSITION
        leftRearWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightRearWheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
}
