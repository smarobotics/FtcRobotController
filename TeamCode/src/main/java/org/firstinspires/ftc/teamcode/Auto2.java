package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import java.util.List;

/**
 * Auto2 - Revised Autonomous for BioBuzz 2026.
 * Derived from oldAuto and updated with TeleOp1 hardware configuration.
 */
@Autonomous(name = "Auto2")
public class Auto2 extends LinearOpMode {

    //conf
    // AI Model classes: "Yellow" (Pollen), "Blue" (Nectar), "Red" (Nectar)
    private static final String TARGET_OBJECT_CLASS = "Yellow"; 
    
    // AprilTag IDs:  20 for Blue Alliance, 24 for Red Alliance
    private static final int TARGET_APRIL_TAG_ID = 20; 

    //hardware
    private DcMotor launcher;
    private DcMotor intake;
    private DcMotor leftRearWheel;
    private DcMotor rightRearWheel;
    private Limelight3A limelight;

    // Tuning Constants
    private static final double DRIVE_SPEED = 0.4;
    private static final double TURN_SPEED = 0.15;
    private static final double STEER_GAIN = 0.05;
    private static final double INTAKE_POWER = 1.0;
    private static final double OBJECT_CLOSE_TA = 4.0;
    private static final long BLIND_DRIVE_MS = 3500;

    private static final double AT_STOP_TA = 0.5; // ta value = ~3 ft from tag
    private static final double AT_DRIVE_SPEED = 0.35;
    private static final double AT_TURN_SPEED = 0.25;
    private static final double AT_STEER_GAIN = 0.04;
    private static final double ROTATE_POWER = 0.3;
    private static final long ROTATE_180_MS = 2500; // tune until 180 is accurate
    private static final long SCAN_TIMEOUT_MS = 10000; // spin-to-search timeout

    @Override
    public void runOpMode() {
        // hardware map
        intake = hardwareMap.get(DcMotor.class, "motor00");
        leftRearWheel = hardwareMap.get(DcMotor.class, "motor01");
        rightRearWheel = hardwareMap.get(DcMotor.class, "motor02");
        launcher = hardwareMap.get(DcMotor.class, "motor03");
        
        // Limelight stuff
        limelight = hardwareMap.get(Limelight3A.class, "limelight");

        // motor directions
        intake.setDirection(DcMotor.Direction.REVERSE);
        launcher.setDirection(DcMotor.Direction.REVERSE);
        rightRearWheel.setDirection(DcMotor.Direction.FORWARD);
        leftRearWheel.setDirection(DcMotor.Direction.FORWARD);

        // zero evrything
        intake.setPower(0);
        leftRearWheel.setPower(0);
        rightRearWheel.setPower(0);
        launcher.setPower(0);

        // Start Limelight on pipeline 0 Pollen/Nectar detection
        limelight.pipelineSwitch(0);
        limelight.start();

        telemetry.addData("Status", "Initialized - Auto2 BioBuzz Ready");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;
        
        // PHASE 1 — Active tracking: drive toward Pollen/Nectar
        phase1_trackObjectToRange();
        if (isStopRequested()) return;
        
        // PHASE 2 — Blind drive: intake running to grab object
        phase2_blindDrivePickup();
        if (isStopRequested()) return;
        
        // PHASE 3 — Switch to pipeline 1, search for AprilTag
        limelight.pipelineSwitch(1);
        sleep(300); // short settle after pipeline switch

        phase3_findAndApproachTag();
        if (isStopRequested()) return;
        
        // PHASE 4 — Spin 180 degrees to prepare for launch
        // phase4_rotate180();
        // if (isStopRequested()) return;
        
        // PHASE 5 — Launch sequence using launcher
        phase5_launchSequence();
    }
    
    // PHASE 1 — Track Pollen/Nectar with Limelight
    private void phase1_trackObjectToRange() {
        while (opModeIsActive()) {
            LLResult result = limelight.getLatestResult();

            if (result == null || !result.isValid()) {
                // No target — spin slowly to search
                leftRearWheel.setPower(TURN_SPEED * 1.5);
                rightRearWheel.setPower(-(TURN_SPEED * 1.5));
                telemetry.addData("Phase 1", "Searching for " + TARGET_OBJECT_CLASS + "...");
                telemetry.update();
                continue;
            }

            // Iterate through detector results to find the target class
            List<LLResultTypes.DetectorResult> detectorResults = result.getDetectorResults();
            LLResultTypes.DetectorResult target = null;
            for (LLResultTypes.DetectorResult dr : detectorResults) {
                if (dr.getClassName().equalsIgnoreCase(TARGET_OBJECT_CLASS)) {
                    target = dr;
                    break;
                }
            }

            if (target == null) {
                // Target class not found in current results — spin slowly to search
                leftRearWheel.setPower(TURN_SPEED * 1.5);
                rightRearWheel.setPower(-(TURN_SPEED * 1.5));
                telemetry.addData("Phase 1", "Looking for " + TARGET_OBJECT_CLASS + "...");
                telemetry.update();
                continue;
            }

            double tx = target.getTargetXDegrees();
            double ta = target.getTargetArea();

            telemetry.addData("Phase 1", "Tracking " + TARGET_OBJECT_CLASS + " | tx= " + tx + " ta= " + ta);
            telemetry.update();

            // Steer toward target
            double steer = tx * STEER_GAIN;
            leftRearWheel.setPower(clamp(DRIVE_SPEED + steer));
            rightRearWheel.setPower(clamp(DRIVE_SPEED - steer));

            if (ta >= OBJECT_CLOSE_TA) {
                stopDrive();
                telemetry.addData("Phase 1", "Object in range, moving to intake.");
                telemetry.update();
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

        telemetry.addData("Phase 2", "Pickup complete");
        telemetry.update();
    }
    
    // PHASE 3 — Find and approach AprilTag
    private void phase3_findAndApproachTag() {
        long searchStart = System.currentTimeMillis();
        boolean tagFound = false;

        while (opModeIsActive()) {
            if (System.currentTimeMillis() - searchStart > SCAN_TIMEOUT_MS) {
                telemetry.addData("Phase 3", "Tag search timed out");
                stopDrive();
                return;
            }

            LLResult result = limelight.getLatestResult();
            if (result != null && result.isValid()) {
                List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
                for (LLResultTypes.FiducialResult tag : tags) {
                    if (tag.getFiducialId() == TARGET_APRIL_TAG_ID) {
                        tagFound = true;
                        telemetry.addData("Phase 3", "Found tag ID " + TARGET_APRIL_TAG_ID);
                        break;
                    }
                }
            }

            if (tagFound) {
                stopDrive();
                break;
            }

            leftRearWheel.setPower(AT_TURN_SPEED * 2);
            rightRearWheel.setPower(-(AT_TURN_SPEED * 2));
            telemetry.addData("Phase 3", "Spinning to find tag " + TARGET_APRIL_TAG_ID + "...");
            telemetry.update();
        }

        while (opModeIsActive()) {
            LLResult result = limelight.getLatestResult();

            if (result == null || !result.isValid()) {
                stopDrive();
                continue;
            }

            List<LLResultTypes.FiducialResult> tags = result.getFiducialResults();
            LLResultTypes.FiducialResult target = null;
            for (LLResultTypes.FiducialResult tag : tags) {
                if (tag.getFiducialId() == TARGET_APRIL_TAG_ID) {
                    target = tag;
                    break;
                }
            }

            if (target == null) {
                stopDrive();
                continue;
            }

            double tx = target.getTargetXDegrees();
            double ta = target.getTargetArea(); // Use individual target area if available

            if (ta >= AT_STOP_TA) {
                stopDrive();
                telemetry.addData("Phase 3", "Arrived at tag. ta=" + ta);
                return;
            }

            double steer = tx * AT_STEER_GAIN;
            leftRearWheel.setPower(clamp(AT_DRIVE_SPEED + steer));
            rightRearWheel.setPower(clamp(AT_DRIVE_SPEED - steer));

            telemetry.addData("Phase 3", "Approaching tag | tx=" + tx + " ta=" + ta);
            telemetry.update();
        }
    }
    
    // PHASE 4 — Spin 180 degrees
    private void phase4_rotate180() {
        telemetry.addData("Phase 4", "Rotating to firing stance");
        leftRearWheel.setPower(ROTATE_POWER);
        rightRearWheel.setPower(-ROTATE_POWER);
        sleep(ROTATE_180_MS);
        stopDrive();
        telemetry.update();
    }
    
    // PHASE 5 — Launch sequence (Adapted for launcher)
    private void phase5_launchSequence() {
        // Spin up launcher
        launcher.setPower(1.0);
        sleep(4000);

        // Wait for launch completion (adjust timing as needed)
        sleep(3000);

        launcher.setPower(0);

        telemetry.addData("Phase 5", "Launch complete! Score it!");
        telemetry.update();
    }

    private void stopDrive() {
        leftRearWheel.setPower(0);
        rightRearWheel.setPower(0);
    }

    private double clamp(double value) {
        return Math.max(-1.0, Math.min(1.0, value));
    }
}
