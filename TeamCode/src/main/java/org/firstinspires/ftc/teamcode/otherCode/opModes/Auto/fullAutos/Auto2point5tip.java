package org.firstinspires.ftc.teamcode.otherCode.opModes.Auto.fullAutos;

import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.ivy.commands.Commands;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.otherCode.CompleteRobot;
import org.firstinspires.ftc.teamcode.otherCode.opModes.Auto.Paths.MainAutoPositions;
import org.firstinspires.ftc.teamcode.otherCode.opModes.Auto.Commands.AutoCommands;
import org.firstinspires.ftc.teamcode.otherCode.utilNextFTCcopy.MiscVar;

import dev.nextftc.robot.opmode.NextAutonomous;
import dev.nextftc.robot.opmode.NextOpMode;

@NextAutonomous(name = "2.5 tip Auto", group = "Main Auto")
public class Auto2point5tip extends NextOpMode {
    private final CompleteRobot bot;
    private final Follower follower;
    private final MainAutoPositions paths;
    private final AutoCommands commands;


    public Auto2point5tip(CompleteRobot robot) {
        super(robot);
        this.bot = robot;
        follower = bot.getFollower(hardwareMap);
        bot.turret.configureEncoder();
        this.paths = new MainAutoPositions();
        this.commands = new AutoCommands(follower, paths, bot);
        Scheduler.reset();
    }   //Tells the code to look at the robot setup in CompleteRobot

    @Override
    public void disabledPeriodic(){
        telemetry.addData("starting Pose", paths.rightStart); // tells driver where to put bot
        telemetry.addLine("Starts on right wall facing our alliance with the back of the bot on the second tile line");
        telemetry.update();
        bot.hood.hoodUpDistance();

    }
    @Override
    public void start(){
        bot.initNormal(hardwareMap);
        if (bot.getFollower() != null) {
            bot.getFollower().setPose(paths.rightStart);
        }
        bot.turret.setGoal(MiscVar.rightGoal);
        bot.intake.flowerArmDeploy(false);
        schedule(completeAuto()); //tells robot to run program underneath
    }

    @Override
    public void periodic(){
        if (bot.getFollower() != null) {
            bot.getFollower().update();
            Pose pose = bot.getFollower().pose();
            if (pose != null) {
                bot.fullAiming(pose);
            }
        }
        Scheduler.execute(); // Code to make the Auto run properly
    }

    @Override
    public void end(){
        if (follower != null) {
            follower.stop();
        }
        Commands.instant(()->MiscVar.shootSpeedRPM = 135);
        Commands.instant(()->bot.hood.hoodAngle = 0.44);
    }

    public Command completeAuto(){
        return sequential( //Sequential means it goes in order down the list
                Commands.instant(()->MiscVar.shootSpeedRPM = 137.5),
                bot.shootFull(),
                commands.drivePath(paths.startToIntake(),0.3),
                Commands.instant(()->MiscVar.shootSpeedRPM = 135),
                waitMs(600),
                commands.drivePath(paths.intakeToFirstShoot()), //tells it to run this path first and shoot, goes all the way to being ready 4 2nd shoot
                bot.intake.flowerArmDeploy(true),
                Commands.instant(()->bot.hood.hoodAngle = 0.36),
                bot.shootFull(),
                commands.drivePath(paths.shoot1LeftFlower()), //once the first path is done, this one runs after
                waitMs(400),
                Commands.instant(()->bot.hood.hoodAngle = 0.38),
                bot.shootFull(),
                Commands.instant(()->bot.hood.hoodAngle = 0.44),
                commands.drivePath(paths.leftFlowerMiddleFlower()),
                waitMs(800),
                commands.drivePath(paths.middleFlowerShoot2()),
                bot.shootFull(),
                bot.intake.intake(false),
                bot.intake.flowerArmDeploy(false),
                commands.drivePath(paths.toPark()),
                Commands.instant(() -> {
                    if (follower != null) {
                        follower.stop();
                    }
                })
        );
    }
}
