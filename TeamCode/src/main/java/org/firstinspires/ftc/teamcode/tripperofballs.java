package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import org.firstinspires.ftc.robotcore.external.JavaUtil;

@Autonomous(name = "tripperofballs (Blocks to Java)")
public class tripperofballs extends LinearOpMode {


    private DcMotor motor00;
    private DcMotor motor01;
    private DcMotor motor02;
    private DcMotor motor03;
    private DcMotor motor04;

    @Override
    public void runOpMode() {
        motor02 = hardwareMap.get(DcMotor.class, "motor02");
        motor01 = hardwareMap.get(DcMotor.class, "motor01");
        motor03 = hardwareMap.get(DcMotor.class, "motor03");
        motor04 = hardwareMap.get(DcMotor.class, "motor04");
        motor00 = hardwareMap.get(DcMotor.class, "motor00");

        motor02.setDirection(DcMotor.Direction.REVERSE);
        waitForStart();
        if (opModeIsActive()) {
            motor01launcher.setPower(-1);
            while (opModeIsActive()) {
                motor02.setPower(JavaUtil.randomInt(-1, 1));
                motor01.setPower(JavaUtil.randomInt(-1, 1));
                motor03.setPower(JavaUtil.randomInt(-1, 1));
                motor04.setPower(JavaUtil.randomInt(-1, 1));
                motor00.setPower(JavaUtil.randomInt(-1,1));
            }
        }
    }
}

