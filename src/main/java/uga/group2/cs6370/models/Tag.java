package uga.group2.cs6370.models;

public class Tag {

    private final int tagId;
    private final String tagName;

    public Tag(int tagId, String tagName) {
        this.tagId = tagId;
        this.tagName = tagName;
    }

    public int getTagId() { return tagId; }

    public String getTagName() { return tagName; }

}
