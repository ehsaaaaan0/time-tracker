package dev.timetracker.Helpers;

/**
 * @Developer: Mubashar Hussain
 * @Email: contact@microprogramers.org
 * @WhatsApp: +923436465898
 * @Team: MicroProgramers, Inc.
 * @Website: https://microprogramers.org
 * @Date: 22/08/2021
 * --------------------------------------
 * Do not try to copy the code.
 * © 2021 MicroProgramers, Inc. All rights reserved.
 */

public class LoginSharedPreferences
{

    private String user_id;

    public LoginSharedPreferences(String user_id)
    {
        this.user_id = user_id;
    }

    public String getUser_id()
    {
        return user_id;
    }

    public void setUser_id(String user_id)
    {
        this.user_id = user_id;
    }
}
