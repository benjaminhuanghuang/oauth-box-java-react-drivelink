package com.drivelink.box;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BoxFolderListing(
        @JsonProperty("total_count") int totalCount, @JsonProperty("entries") List<BoxFileItem> entries) {
}
