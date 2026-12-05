package org.firstinspires.ftc.teamcode.drive.opmode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name="Robot: opmode_one_gamepad", group="Robot")

public class opmode_one_gamepad extends LinearOpMode {

    // Declare OpMode members for each of the motors.
    private ElapsedTime runtime = new ElapsedTime();

    @Override
    public void runOpMode() {

        // Initialize the hardware variables. Note that the strings used here must correspond
        // to the names assigned during the robot configuration step on the DS or RC devices.
        DcMotor frontL = hardwareMap.get(DcMotor.class, "flm");
        DcMotor backL = hardwareMap.get(DcMotor.class, "blm");
        DcMotor frontR = hardwareMap.get(DcMotor.class, "frm");
        DcMotor backR = hardwareMap.get(DcMotor.class, "brm");

        DcMotor intake = hardwareMap.get(DcMotor.class, "intake");
        DcMotorEx pass = hardwareMap.get(DcMotorEx.class, "passthru");
        DcMotorEx launch = hardwareMap.get(DcMotorEx.class, "launch");

        Servo DTI = hardwareMap.get(Servo.class, "dti");
        Servo STP = hardwareMap.get(Servo.class, "stp");

        IMU imu = hardwareMap.get(IMU.class, "imu");

        frontL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        pass.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        DTI.setPosition(0.45);
        STP.setPosition(0);

        frontL.setDirection(DcMotor.Direction.REVERSE);
        backL.setDirection(DcMotor.Direction.REVERSE);
        frontR.setDirection(DcMotor.Direction.FORWARD);
        backR.setDirection(DcMotor.Direction.FORWARD);

        intake.setDirection(DcMotor.Direction.REVERSE);
        pass.setDirection(DcMotor.Direction.FORWARD);

        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.RIGHT,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD));
        imu.initialize(parameters);

        // Wait for the game to start (driver presses PLAY)

        FtcDashboard dashboard = FtcDashboard.getInstance();
        Telemetry dashboardTelemetry = dashboard.getTelemetry();

        telemetry.addData("Status", "Initialized");
        telemetry.update();

        waitForStart();
        runtime.reset();

        double speeddiv = 2;

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
            // POV Mode uses left joystick to go forward & strafe, and right joystick to rotate.
            double axial    = -gamepad1.left_stick_y;  // Note: pushing stick forward gives negative value
            double lateral  =  gamepad1.left_stick_x;
            double yaw      =  gamepad1.right_stick_x * 1.1;
            double lateralx = lateral * Math.cos(-botHeading) - axial * Math.sin(-botHeading);
            double axialy   = lateral * Math.sin(-botHeading) + axial * Math.cos(-botHeading);
            double denominator = Math.max(Math.abs(axialy) + Math.abs(lateralx) + Math.abs(yaw), 1);

            double leftFrontPower = (axialy + lateralx + yaw) / denominator;
            double leftBackPower = (axialy - lateralx + yaw) / denominator;
            double rightFrontPower = (axialy - lateralx - yaw) / denominator;
            double rightBackPower = (axialy + lateralx - yaw) / denominator;

            lateralx = lateralx * 1.1;

            if (gamepad1.options) {
                imu.resetYaw();
            }

            if (gamepad1.y && speeddiv == 4) {
                speeddiv = 2;
                sleep(100);
            }

            if (gamepad1.y && speeddiv == 2) {
                speeddiv = 4;
                sleep(100);
            }

            if (STP.getPosition() == 0.2) {
                gamepad1.rumble(10);
            }

            if (gamepad1.dpad_up) {
                intake.setPower(1);
                pass.setVelocity(200);
            }

            if (gamepad1.dpad_right) {
                intake.setPower(-1);
                pass.setVelocity(-300);
            }

            if (gamepad1.dpad_down) {
                intake.setPower(0);
            }

            if (gamepad1.right_trigger >= 0.5) {
                pass.setVelocity(200);
            }

            if (gamepad1.left_trigger >= 0.5) {
                pass.setVelocity(0);
            }

            if (gamepad1.a) {
                launch.setVelocity(1200);
            }

            if (gamepad1.b) {
                launch.setVelocity(0);
            }

            if (gamepad1.left_bumper) {
                STP.setPosition(0);
                pass.setVelocity(200);
            }

            if (gamepad1.right_bumper) {
                STP.setPosition(0.2);
                pass.setVelocity(300);
            }

            if (gamepad1.x) {
                DTI.setPosition(0);
                sleep(3000);
                DTI.setPosition(0.45);
            }

            // Send calculated power to wheels
            frontL.setPower(leftFrontPower / speeddiv);
            frontR.setPower(rightFrontPower / speeddiv);
            backL.setPower(leftBackPower / speeddiv);
            backR.setPower(rightBackPower / speeddiv);

            // Show the elapsed game time and wheel power.
            telemetry.addData("Status", "Run Time: " + runtime.toString());
            telemetry.addData("Front left/Right", "%4.2f, %4.2f", leftFrontPower, rightFrontPower);
            telemetry.addData("Back  left/Right", "%4.2f, %4.2f", leftBackPower, rightBackPower);
            telemetry.addData("Axial  ", "%4.2f", axial);
            telemetry.addData("lateral  ", "%4.2f", lateral);
            telemetry.addData("yaw  ", "%4.2f", yaw);
            telemetry.addData("launch speed", launch.getVelocity());
            telemetry.addData("speed", speeddiv);
            telemetry.update();

            dashboardTelemetry.addData("Front left", "%4.2f", leftFrontPower);
            dashboardTelemetry.addData("Front Right", "%4.2f", rightFrontPower);
            dashboardTelemetry.addData("Back  left", "%4.2f", leftBackPower);
            dashboardTelemetry.addData("Back  Right", "%4.2f", rightBackPower);
            dashboardTelemetry.addData("Axial  ", "%4.2f", axial);
            dashboardTelemetry.addData("lateral  ", "%4.2f", lateral);
            dashboardTelemetry.addData("yaw  ", "%4.2f", yaw);
            dashboardTelemetry.addData("launch speed", launch.getVelocity());
            dashboardTelemetry.addData("speed", speeddiv);
            dashboardTelemetry.addData("space", 0);
            dashboardTelemetry.addData("in", intake.getPower());
            dashboardTelemetry.addData("passthru", pass.getVelocity());
            dashboardTelemetry.update();

        }
    }}