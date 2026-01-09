package dev.timetracker.Models;

import java.util.ArrayList;

public class Project
{
    private String id, name, description,purpose, name1, details1, name2, details2, name3, details3;
    boolean archived;
    private ArrayList<String> tags;

    public Project()
    {
    }

    public Project(String id, String name, String description, String purpose, boolean archived, ArrayList<String> tags, String name1, String details1, String name2, String details2, String name3, String details3)
    {
        this.id = id;
        this.name = name;
        this.description = description;
        this.purpose = purpose;
        this.archived = archived;
        this.tags = tags;
        this.name1 = name1!= null ? name1 : "";
        this.details1 = details1!= null ? details1 : "";
        this.name2 = name2!= null ? name2 : "";
        this.details2 = details2!= null ? details2 : "";
        this.name3 = name3!= null ? name3 : "";
        this.details3 = details3!= null ? details3 : "";
    }


    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getId()
    {
        return id;
    }

    public void setId(String id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getDescription()
    {
        return description;
    }

    public void setDescription(String description)
    {
        this.description = description;
    }

    public ArrayList<String> getTags()
    {
        return tags;
    }

    public void setTags(ArrayList<String> tags)
    {
        this.tags = tags;
    }

    public boolean isArchived()
    {
        return archived;
    }

    public void setArchived(boolean archived)
    {
        this.archived = archived;
    }

    public String getName1() {
        return name1;
    }

    public void setName1(String name1) {
        this.name1 = name1;
    }

    public String getDetails1() {
        return details1;
    }

    public void setDetails1(String details1) {
        this.details1 = details1;
    }

    public String getName2() {
        return name2;
    }

    public void setName2(String name2) {
        this.name2 = name2;
    }

    public String getDetails2() {
        return details2;
    }

    public void setDetails2(String details2) {
        this.details2 = details2;
    }

    public String getName3() {
        return name3;
    }

    public void setName3(String name3) {
        this.name3 = name3;
    }

    public String getDetails3() {
        return details3;
    }

    public void setDetails3(String details3) {
        this.details3 = details3;
    }
}