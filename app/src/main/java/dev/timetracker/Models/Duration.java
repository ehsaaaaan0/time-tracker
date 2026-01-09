package dev.timetracker.Models;

import java.util.ArrayList;

public class Duration
{
    private String duration_id, project_id, location, text, name, details,name2, details2,name3, details3;
    private long start_time, end_time, startDate, endDate;
    private ArrayList<String> tags;
    private boolean archived;

    public Duration()
    {
    }

    public Duration(String duration_id, String project_id, long start_time, long end_time, long startDate, long endDate,
                    ArrayList<String> tags, boolean archived, String location, String text, String name, String details, String name2, String details2, String name3, String details3)
    {
        this.duration_id = duration_id;
        this.project_id = project_id;
        this.start_time = start_time;
        this.end_time = end_time;
        this.startDate = startDate;
        this.endDate = endDate;
        this.tags = tags;
        this.archived = archived;
        this.location = location != null ? location : "";
        this.text = text != null ? text : "";
        this.name = name!= null? name:"";
        this.details = details!=null?details:"";
        this.name2 = name!=null?name:"";
        this.details2 = details2!=null?details2:"";
        this.name3 = name3!=null?name3:"";
        this.details3 = details3!=null?details3:"";
    }



    public String getText()
    {
        return text != null ? text : "";
    }

    public void setText(String text)
    {
        this.text = text;
    }

    public String getLocation()
    {
        return location != null ? location : "";
    }

    public void setLocation(String location)
    {
        this.location = location;
    }

    public String getDuration_id()
    {
        return duration_id;
    }

    public void setDuration_id(String duration_id)
    {
        this.duration_id = duration_id;
    }

    public String getProject_id()
    {
        return project_id;
    }

    public void setProject_id(String project_id)
    {
        this.project_id = project_id;
    }

    public long getStart_time()
    {
        return start_time;
    }

    public void setStart_time(long start_time)
    {
        this.start_time = start_time;
    }

    public long getEnd_time()
    {
        return end_time;
    }

    public void setEnd_time(long end_time)
    {
        this.end_time = end_time;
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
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

    public long getStartDate() {
        return startDate;
    }

    public void setStartDate(long startDate) {
        this.startDate = startDate;
    }

    public long getEndDate() {
        return endDate;
    }

    public void setEndDate(long endDate) {
        this.endDate = endDate;
    }
}