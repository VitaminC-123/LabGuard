package com.labguard.monitoring.infrastructure;

import com.labguard.monitoring.application.TelemetryService;
import org.eclipse.paho.client.mqttv3.*;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class MqttSubscriber {
    private static final Logger log = LoggerFactory.getLogger(MqttSubscriber.class);
    private static final String TOPIC = "labguard/devices/+/telemetry";

    private final TelemetryService telemetry;
    private final String url;
    private MqttAsyncClient client;

    public MqttSubscriber(TelemetryService telemetry,
                          @Value("${app.mqtt-url:tcp://127.0.0.1:1883}") String url) {
        this.telemetry = telemetry;
        this.url = url;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void start() throws MqttException {
        client = new MqttAsyncClient(url, "labguard-core", new MemoryPersistence());
        client.setCallback(new MqttCallbackExtended() {
            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                try {
                    client.subscribe(TOPIC, 1);
                    log.info("MQTT connected, subscribed to {}", TOPIC);
                } catch (MqttException e) {
                    log.error("MQTT subscribe failed", e);
                }
            }

            @Override
            public void messageArrived(String topic, MqttMessage message) {
                try {
                    telemetry.handle(topic.split("/")[2], message.getPayload());
                } catch (Exception e) {
                    log.error("Cannot process message from {}", topic, e);
                }
            }

            @Override
            public void connectionLost(Throwable cause) {
                log.warn("MQTT connection lost");
            }

            @Override
            public void deliveryComplete(IMqttDeliveryToken token) {
            }
        });
        var options = new MqttConnectOptions();
        options.setAutomaticReconnect(true);
        client.connect(options).waitForCompletion();
    }
}
