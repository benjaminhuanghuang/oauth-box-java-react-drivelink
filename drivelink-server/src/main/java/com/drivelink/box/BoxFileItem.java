package com.drivelink.box;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BoxFileItem(String id, String type, String name, Long size) {
}
