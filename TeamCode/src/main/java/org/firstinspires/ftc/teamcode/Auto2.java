package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import java.util.List;

@Autonomous(name = "Auto2")
public class Auto2 extends LinearOpMode {

    /* 
     * CONFIGURATION
     * AI Model classes: "Yellow" (Pollen), "Blue" (Nectar), "Red" (Nectar)
     * AprilTag IDs: 20 for Blue Alliance, 24 for Red Alliance
     */
    private String targetObjectClass = "Yellow"; 
    private int targetAprilTagId = 20; 

    // Hardware - Synced with TeleOp1
    private DcMotor launcher;
    private DcMotor intake;
    private DcMotor leftRearWheel;
    private DcMotor rightRearWheel;
    private DcMotor next; 
    private Limelight3A limelight;

    // Tuning Constants
    private static final double DRIVE_SPEED = 0.4;
    private static final double TURN_SPEED = 0.15;
    private static final double STEER_GAIN = 0.05;
    private static final double INTAKE_POWER = 1.0;
    
    // Thresholds for distance (Area percentage of Limelight view) - Tune these for accuracy
    private static final double OBJECT_CLOSE_TA = 4.0; // Distance to stop for intake
    private static final double AT_STOP_TA = 0.5;      // Distance to stop at AprilTag (~3ft)
    
    private static final long BLIND_DRIVE_MS = 3500;
    private static final double AT_DRIVE_SPEED = 0.35;
    private static final double AT_TURN_SPEED = 0.25;
    private static final double AT_STEER_GAIN = 0.04;
    private static final double ROTATE_POWER = 0.3;
    private static final long ROTATE_180_MS = 2500; 
    private static final long SCAN_TIMEOUT_MS = 10000; 

    @Override
    public void runOpMode() {
        // Hardware Map - SYNCED WITH TeleOp1 (motor00: launcher, motor03: intake, etc.)
        launcher = hardwareMap.get(DcMotor.class, "motor00");
        leftRearWheel = hardwareMap.get(DcMotor.class, "motor01");
        rightRearWheel = hardwareMap.get(DcMotor.class, "motor02");
        intake = hardwareMap.get(DcMotor.class, "motor03");
        next = hardwareMap.get(DcMotor.class, "motor04");
        
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        // Motor Directions - SYNCED WITH TeleOp1
        intake.setDirection(DcMotor.Direction.REVERSE);
        launcher.setDirection(DcMotor.Direction.REVERSE);
        rightRearWheel.setDirection(DcMotor.Direction.FORWARD);
        leftRearWheel.setDirection(DcMotor.Direction.FORWARD);
        next.setDirection(DcMotor.Direction.FORWARD);

        // Zero all motors
        stopDrive();
        intake.setPower(0);
        launcher.setPower(0);
        next.setPower(0);

        // Start Limelight on pipeline 0 (AI Detector: Pollen/Nectar)
        limelight.pipelineSwitch(0);
        limelight.start();

        // Selection Menu: Allow switching target configuration during Init
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.dpad_up) targetObjectClass = "Yellow";
            if (gamepad1.dpad_left) targetObjectClass = "Blue";
            if (gamepad1.dpad_right) targetObjectClass = "Red";
            
            if (gamepad1.x) targetAprilTagId = 20;
            if (gamepad1.b) targetAprilTagId = 24;

            telemetry.addData("Status", "Auto2 BioBuzz Ready");
            telemetry.addData("Selection", "DPAD: Yell/Blue/Red | X/B: Tag 20/24");
            telemetry.addData("Target Object", targetObjectClass);
            telemetry.addData("Target Tag ID", targetAprilTagId);
            telemetry.update();
        }

        waitForStart();
        if (isStopRequested()) return;
        
        // PHASE 1 — Active tracking: drive toward target AI object
        phase1_trackObjectToRange();
        if (isStopRequested()) return;
        
        // PHASE 2 — Blind drive: intake running to grab object
        phase2_blindDrivePickup();
        if (isStopRequested()) return;
        
        // PHASE 3 — Switch to pipeline 1, search for AprilTag
        limelight.pipelineSwitch(1);
        sleep(500); 
        phase3_findAndApproachTag();
        if (isStopRequested()) return;
        
        // PHASE 4 — Spin 180 degrees to prepare for launch
        phase4_rotate180();
        if (isStopRequested()) return;
        
        // PHASE 5 — Launch sequence (spins up launcher then feeds with 'next' motor)
        phase5_launchSequence();
    }
    
    // PHASE 1 — Track target AI class with Limelight
    private void phase1_trackObjectToRange() {
        while (opModeIsActive()) {
            LLResult result = limelight.getLatestResult();

            if (result == null || !result.isValid()) {
                spinToSearch("Searching for " + targetObjectClass);
                continue;
            }

            List<LLResultTypes.DetectorResult> detectorResults = result.getDetectorResults();
            LLResultTypes.DetectorResult target = null;
            for (LLResultTypes.DetectorResult dr : detectorResults) {
                if (dr.getClassName().equalsIgnoreCase(targetObjectClass)) {
                    target = dr;
                    break;
                }
            }

            if (target == null) {
                spinToSearch("Target " + targetObjectClass + " not found");
                continue;
            }

            double tx = target.getTargetXDegrees();
            double ta = target.getTargetArea();

            telemetry.addData("Phase 1", "Tracking " + targetObjectClass);
            telemetry.addData("TX", tx);
            telemetry.addData("TA", ta);
            telemetry.update();

            // Steer toward target
            double steer = tx * STEER_GAIN;
            leftRearWheel.setPower(clamp(DRIVE_SPEED + steer));
            rightRearWheel.setPower(clamp(DRIVE_SPEED - steer));

            // Check if we are close enough to start intake
            if (ta >= OBJECT_CLOSE_TA) {
                stopDrive();
                return;
            }
        }
    }

    // PHASE 2 — Intake on, drive blind to secure the pickup
    private void phase2_blindDrivePickup() {
        intake.setPower(INTAKE_POWER);
        leftRearWheel.setPower(DRIVE_SPEED * 0.8);
        rightRearWheel.setPower(DRIVE_SPEED);
        sleep(BLIND_DRIVE_MS);
        stopDrive();
        intake.setPower(0);
    }
    
    // PHASE 3 — Find and approach target AprilTag
    private void phase3_findAndApproachTag() {
        long searchStart = System.currentTimeMillis();
        boolean tagFound = false;

        // Search Loop
        while (opModeIsActive()) {
            if (System.currentTimeMillis() - searchStart > SCAN_TIMEOUT_MS) {
                stopDrive();
                return;
            }

            LLResult result = limelight.getLatestResult();
            if (result != null && result.isValid()) {
                List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
                for (LLResultTypes.FiducialResult tag : tags) {
                    if (tag.getFiducialId() == targetAprilTagId) {
                        tagFound = true;
                        break;
                    }
                }
            }

            if (tagFound) break;

            leftRearWheel.setPower(AT_TURN_SPEED * 2);
            rightRearWheel.setPower(-(AT_TURN_SPEED * 2));
            telemetry.addData("Phase 3", "Spinning for Tag %d", targetAprilTagId);
            telemetry.update();
        }

        // Approach Loop
        while (opModeIsActive()) {
            LLResult result = limelight.getLatestResult();
            if (result == null || !result.isValid()) {
                stopDrive();
                continue;
            }

            List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
            LLResultTypes.FiducialResult target = null;
            for (LLResultTypes.FiducialResult tag : tags) {
                if (tag.getFiducialId() == targetAprilTagId) {
                    target = tag;
                    break;
                }
            }

            if (target == null) {
                stopDrive();
                continue;
            }

            double tx = target.getTargetXDegrees();
            double ta = target.getTargetArea();

            if (ta >= AT_STOP_TA) {
                stopDrive();
                return;
            }

            double steer = tx * AT_STEER_GAIN;
            leftRearWheel.setPower(clamp(AT_DRIVE_SPEED + steer));
            rightRearWheel.setPower(clamp(AT_DRIVE_SPEED - steer));

            telemetry.addData("Phase 3", "Approaching Tag %d", targetAprilTagId);
            telemetry.addData("TA", ta);
            telemetry.update();
        }
    }
    
    // PHASE 4 — Spin 180 degrees
    private void phase4_rotate180() {
        leftRearWheel.setPower(ROTATE_POWER);
        rightRearWheel.setPower(-ROTATE_POWER);
        sleep(ROTATE_180_MS);
        stopDrive();
    }
    
    // PHASE 5 — Launch sequence
    private void phase5_launchSequence() {
        launcher.setPower(1.0);
        sleep(2500);
        next.setPower(1.0); // Feeds the launcher
        sleep(2000);
        launcher.setPower(0);
        next.setPower(0);
    }

    private void spinToSearch(String msg) {
        leftRearWheel.setPower(TURN_SPEED * 1.5);
        rightRearWheel.setPower(-(TURN_SPEED * 1.5));
        telemetry.addData("Searching", msg);
        telemetry.update();
    }

    private void stopDrive() {
        leftRearWheel.setPower(0);
        rightRearWheel.setPower(0);
    }

    private double clamp(double val) {
        return Math.max(-1.0, Math.min(1.0, val));
    }
}
