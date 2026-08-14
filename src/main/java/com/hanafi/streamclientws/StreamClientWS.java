/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.hanafi.streamclientws;

import com.github.sarxos.webcam.Webcam;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;

public class StreamClientWS {

    public static void main(String[] args) throws Exception {

//        // === START AUDIO THREAD ===
//        AudioWsClient audioThread = new AudioWsClient("ws://localhost:8081/audio");
//        audioThread.start();
        // === VIDEO STREAM ===
        Webcam webcam = Webcam.getDefault();
        webcam.open();
//        Robot robot = new Robot();
//        Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());

        WebSocketClient wsClient = new WebSocketClient(new URI("ws://34.123.111.219:7707/ws")) {

            @Override
            public void onOpen(ServerHandshake handshake) {
                System.out.println("📹 Video WS connected");
            }

            @Override
            public void onMessage(String message) {
            }

            @Override
            public void onClose(int code, String reason, boolean remote) {
                System.out.println("📹 Video WS closed");
            }

            @Override
            public void onError(Exception ex) {
                ex.printStackTrace();
            }
        };

        wsClient.connectBlocking();

        while (true) {
            BufferedImage image = webcam.getImage();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "jpg", baos);

            wsClient.send(baos.toByteArray());
            Thread.sleep(100); // ~10 FPS
        }
//        while (true) {
//
//            if (!wsClient.isOpen()) {
//                System.out.println("WS closed, stop streaming");
//                break;
//            }
//
//            BufferedImage raw = robot.createScreenCapture(screenRect);
//
//            BufferedImage scaled = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_RGB);
//
//            Graphics2D g = scaled.createGraphics();
//            g.drawImage(raw, 0, 0, 1280, 720, null);
//            g.dispose();
//
//            ByteArrayOutputStream baos = new ByteArrayOutputStream();
//            ImageIO.write(scaled, "jpg", baos);
//
//            wsClient.send(baos.toByteArray());
//            Thread.sleep(200); // 5 FPS
//        }

    }
}
