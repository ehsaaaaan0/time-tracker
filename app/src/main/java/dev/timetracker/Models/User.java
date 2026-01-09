package dev.timetracker.Models;

/**
 * @Developer: Mubashar Hussain
 * @Email: contact@microprogramers.org
 * @WhatsApp: +923436465898
 * @Team: MicroProgramers, Inc.
 * @Website: https://microprogramers.org
 * @Date: 21/08/2021
 * --------------------------------------
 * Do not try to copy the code.
 * © 2021 MicroProgramers, Inc. All rights reserved.
 */
public class User
{
    private String uid, name, email, pic_url, accountType;

    public User()
    {
    }

    public User(String uid, String name, String email, String pic_url, String accountType)
    {
        this.uid = uid;
        this.name = name;
        this.email = email;
        this.pic_url = pic_url;
        this.accountType = accountType;
    }

    public String getAccountType()
    {
        return accountType;
    }

    public void setAccountType(String accountType)
    {
        this.accountType = accountType;
    }

    public String getUid()
    {
        return uid;
    }

    public void setUid(String uid)
    {
        this.uid = uid;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getEmail()
    {
        return email;
    }

    public void setEmail(String email)
    {
        this.email = email;
    }

    public String getPic_url()
    {
        return pic_url;
    }

    public void setPic_url(String pic_url)
    {
        this.pic_url = pic_url;
    }
}
