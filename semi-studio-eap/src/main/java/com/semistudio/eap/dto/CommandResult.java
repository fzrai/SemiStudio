package com.semistudio.eap.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommandResult {

    private boolean success;
    private String deviceId;
    private String command;
    private Map<String, Object> responseData;
    private String message;

    public static CommandResult success(String deviceId, String command, Map<String, Object> responseData) {
        return CommandResult.builder()
                .success(true)
                .deviceId(deviceId)
                .command(command)
                .responseData(responseData)
                .message("Command executed successfully")
                .build();
    }

    public static CommandResult failure(String deviceId, String command, String message) {
        return CommandResult.builder()
                .success(false)
                .deviceId(deviceId)
                .command(command)
                .message(message)
                .build();
    }
}
