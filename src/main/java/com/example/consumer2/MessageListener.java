package com.example.consumer2;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.*;
import java.time.Instant;
import java.util.Map;

@Component
public class MessageListener {

  private final ObjectMapper objectMapper;
  private final Path outputDir;

  public MessageListener(ObjectMapper objectMapper,
                                @Value("${app.output.dir}") String outputDir) {
    this.objectMapper = objectMapper;
    this.outputDir = Paths.get(outputDir);
  }

  @RabbitListener(queues = "${app.rabbit.queue}")
  public void onMessage(Map<String, Object> payload) throws Exception {    
    Files.createDirectories(outputDir);    
    String busCode = payload.getOrDefault("codigoVehiculo", "unknown").toString();
    String ts = payload.getOrDefault("timestamp", Instant.now().toString()).toString();    
    String safeBus = busCode.replaceAll("[^a-zA-Z0-9_-]", "_");
    String safeTs = ts.replaceAll("[:.]", "-");
    String filename = "schedule_" + safeBus + "_" + safeTs + ".json";
    Path filePath = outputDir.resolve(filename);    
    String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(payload);
    Files.writeString(filePath, json, StandardOpenOption.CREATE_NEW);

    System.out.println("Archivo generado: " + filePath);
  }
}