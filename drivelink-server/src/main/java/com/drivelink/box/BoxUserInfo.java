package com.drivelink.box;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BoxUserInfo(String id, String name, String login) {
}
