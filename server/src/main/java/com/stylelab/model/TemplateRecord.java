package com.stylelab.model;

public record TemplateRecord(String id, String name, String category, String description, String coverUrl, String exampleUrl, String referenceImageId, String version, boolean enabled, boolean complete, String configJson) {}
