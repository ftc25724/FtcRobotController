package org.firstinspires.ftc.teamcode.drive.opmode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.hardware.limelightvision.Limelight3A;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.hardware.camera.BuiltinCameraDirection;
import org.firstinspires.ftc.robotcore.external.hardware.camera.CameraName;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes.FiducialResult;

@TeleOp(name="Robot: camera_test", group="Robot")

public class camera_test extends LinearOpMode {

    private final ElapsedTime runtime = new ElapsedTime();

    Limelight3A limelight;

    @Override
    public void runOpMode() {
        // set up limelight
        limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(1);
        limelight.setPollRateHz(90); // This sets how often we ask Limelight for data (100 times per second)
        limelight.start(); // This tells Limelight to start looking!

        // set up wheels
        DcMotor frontL = hardwareMap.get(DcMotor.class, "flm");
        DcMotor backL = hardwareMap.get(DcMotor.class, "blm");
        DcMotor frontR = hardwareMap.get(DcMotor.class, "frm");
        DcMotor backR = hardwareMap.get(DcMotor.class, "brm");
        for (DcMotor motor: new DcMotor[] {frontL, backL, frontR, backR}) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        frontL.setDirection(DcMotor.Direction.REVERSE);
        backL.setDirection(DcMotor.Direction.REVERSE);
        frontR.setDirection(DcMotor.Direction.FORWARD);
        backR.setDirection(DcMotor.Direction.FORWARD);

        // set up imu
        IMU imu = hardwareMap.get(IMU.class, "imu");
        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));
        imu.initialize(parameters);

        FtcDashboard dashboard = FtcDashboard.getInstance();
        Telemetry dashboardTelemetry = dashboard.getTelemetry();


        // ---
        // Wait for the game to start (driver presses PLAY)
        telemetry.addData("Status", "Initialized");
        telemetry.update();
        waitForStart();
        runtime.reset();

        int speeddiv = 1;

        final int CLUSTER_PIPELINE = 1;
        final double CAMERA_PITCH_DEG = 45.0;
        final double ANY = 0, BLUE = 1, RED = 2;
        final int CLUSTER_ID = 0, NUM_TAGS = 1, RANGE = 2, BEARING = 3,
                HEIGHT = 4, ELEVATION = 5, STICKER_PITCH = 6, ROLL = 7;


        AprilTagProcessor aprilTag;
        VisionPortal visionPortal;

        double alliance = RED;

        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");
        limelight.pipelineSwitch(CLUSTER_PIPELINE);
        limelight.start();


        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral = gamepad1.left_stick_x;
            double yaw = gamepad1.right_stick_x * 0.7;
            double lateralx = lateral * Math.cos(-botHeading) - axial * Math.sin(-botHeading);
            double axialy = lateral * Math.sin(-botHeading) + axial * Math.cos(-botHeading);
            double denominator = Math.max(Math.abs(axialy) + Math.abs(lateralx) + Math.abs(yaw), 1);

            double leftFrontPower = (axialy + lateralx + yaw) / denominator;
            double leftBackPower = (axialy - lateralx + yaw) / denominator;
            double rightFrontPower = (axialy - lateralx - yaw) / denominator;
            double rightBackPower = (axialy + lateralx - yaw) / denominator;

            // Inputs: [0] 1 = inputs valid (0 makes the script use its own defaults),
            // [1] alliance, [2] camera pitch in degrees
            limelight.updatePythonInputs(new double[] {1, alliance, CAMERA_PITCH_DEG, 0, 0, 0, 0, 0});

            while (opModeIsActive()) {
                LLResult result = limelight.getLatestResult();
                double[] py = (result != null) ? result.getPythonOutput() : null;

                if (py != null && py.length >= 8 && py[CLUSTER_ID] >= 0) {
                    dashboardTelemetry.addData("Cluster", "%d  (%d/4 tags)", (int) py[CLUSTER_ID], (int) py[NUM_TAGS]);
                    dashboardTelemetry.addData("Range (in)", "%.1f", py[RANGE]);
                    dashboardTelemetry.addData("Bearing (+ left)", "%.2f°", py[BEARING]);
                    dashboardTelemetry.addData("Height (in)", "%.1f", py[HEIGHT]);
                    dashboardTelemetry.addData("Elevation", "%.2f°", py[ELEVATION]);
                    dashboardTelemetry.addData("Sticker pitch", "%.1f°", py[STICKER_PITCH]);
                    dashboardTelemetry.addData("Roll", "%.1f°  %s", py[ROLL],
                            Math.abs(py[ROLL]) < 90 ? "right-side up" : "upside down");
                } else {
                    dashboardTelemetry.addLine("No cluster");
                }
                dashboardTelemetry.update();
            }
            limelight.stop();

            // Send calculated power to wheels
            frontL.setPower(leftFrontPower / speeddiv);
            frontR.setPower(rightFrontPower / speeddiv);
            backL.setPower(leftBackPower / speeddiv);
            backR.setPower(rightBackPower / speeddiv);

            // Show the elapsed game time and wheel power.
//            telemetry.addData("Status", "Run Time: " + runtime.toString());
            dashboardTelemetry.addData("Front left/Right", "%4.2f, %4.2f", leftFrontPower, rightFrontPower);
            dashboardTelemetry.addData("Back  left/Right", "%4.2f, %4.2f", leftBackPower, rightBackPower);
            dashboardTelemetry.addData("Axial  ", "%4.2f", axial);
            dashboardTelemetry.addData("lateral  ", "%4.2f", lateral);
            dashboardTelemetry.addData("yaw  ", "%4.2f", yaw);
            dashboardTelemetry.update();
        }
    }
}