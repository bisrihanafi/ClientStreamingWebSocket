/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.hanafi.streamclientws;

import javax.sound.sampled.*;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.nio.ByteBuffer;

public class AudioWsClient extends Thread {

    private final String wsUrl;

    public AudioWsClient(String wsUrl) {
        this.wsUrl = wsUrl;
    }

    @Override
    public void run() {

        try {
            // === AUDIO FORMAT ===
            AudioFormat format = new AudioFormat(
                    44100f, // sample rate
                    16, // sample size
                    1, // mono
                    true, // signed
                    false // little endian
            );

            TargetDataLine mic = AudioSystem.getTargetDataLine(format);
            mic.open(format);
            mic.start();

            WebSocketClient wsClient = new WebSocketClient(new URI(wsUrl)) {

                @Override
                public void onOpen(ServerHandshake handshake) {
                    System.out.println("🎤 Audio WS connected");
                }

                @Override
                public void onMessage(String message) {
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    System.out.println("🎤 Audio WS closed");
                }

                @Override
                public void onError(Exception ex) {
                    ex.printStackTrace();
                }
            };

            wsClient.connectBlocking();

            byte[] buffer = new byte[4096];

            while (true) {
                int bytesRead = mic.read(buffer, 0, buffer.length);

                if (bytesRead > 0 && wsClient.isOpen()) {
                    wsClient.send(ByteBuffer.wrap(buffer, 0, bytesRead));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

