package dev.timetracker.Helpers;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Environment;
import android.widget.Toast;

import com.google.android.material.chip.Chip;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;


public class Utils
{
    public static void showAlertDialog(Context context, String title, String message, int iconRes, DialogInterface.OnClickListener positiveListener, DialogInterface.OnClickListener negativeListener)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setIcon(iconRes);
        if (positiveListener != null)
        {
            builder.setPositiveButton("Yes", positiveListener);
        }
        if (negativeListener != null)
        {
            builder.setNegativeButton("No", negativeListener);
        }
        builder.show();
    }

    public static double secondsBetweenTimestamps(long t1, long t2, String hashPattern)
    {
        Date d1 = new Date(t1);
        Date d2 = new Date(t2);

        DecimalFormat df = new DecimalFormat(hashPattern);
        double value = (d2.getTime() - d1.getTime()) / 1000.0;
        String temp = String.valueOf(value);
        temp.replace(",", ".");

        temp = df.format(Double.parseDouble(temp));
        temp.replace(',', '.');
        temp.replaceAll(",", ".");

        return Double.parseDouble(temp);
    }

    public static String secondsBetweenTimestampsString(long t1, long t2, String hashPattern)
    {
        Date d1 = new Date(t1);
        Date d2 = new Date(t2);

        DecimalFormat df = new DecimalFormat(hashPattern);
        long value = (d2.getTime() - d1.getTime());
        String hms = String.format("%02d:%02d:%02d", TimeUnit.MILLISECONDS.toHours(value),
                TimeUnit.MILLISECONDS.toMinutes(value) % TimeUnit.HOURS.toMinutes(1),
                TimeUnit.MILLISECONDS.toSeconds(value) % TimeUnit.MINUTES.toSeconds(1));
//        String temp = String.valueOf(value);
//        temp.replace(",", ".");
//
//        temp = df.format(Double.parseDouble(temp));
//        temp.replace(',', '.');
//        temp.replaceAll(",", ".");

        return hms;
    }

    public static void showAlertDialogWithButtons(Context context, String title, String message, int iconRes, String positiveBtn, DialogInterface.OnClickListener positiveListener, String negativeBtn, DialogInterface.OnClickListener negativeListener)
    {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(title);
        builder.setMessage(message);
//        builder.setIcon(iconRes);
        if (positiveListener != null)
        {
            builder.setPositiveButton(positiveBtn, positiveListener);
        }
        if (negativeListener != null)
        {
            builder.setNegativeButton(negativeBtn, negativeListener);
        }
        builder.show();
    }

    public static void showCustomDialog(Context context, int layoutResId)
    {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(layoutResId);
        dialog.getWindow()
              .setBackgroundDrawable(new ColorDrawable((Color.TRANSPARENT)));
        dialog.show();
    }

    public static double meterDistanceBetweenPoints(float lat_a, float lng_a, float lat_b, float lng_b)
    {
        float pk = (float) (180.f / Math.PI);

        float a1 = lat_a / pk;
        float a2 = lng_a / pk;
        float b1 = lat_b / pk;
        float b2 = lng_b / pk;

        double t1 = Math.cos(a1) * Math.cos(a2) * Math.cos(b1) * Math.cos(b2);
        double t2 = Math.cos(a1) * Math.sin(a2) * Math.cos(b1) * Math.sin(b2);
        double t3 = Math.sin(a1) * Math.sin(b1);
        double tt = Math.acos(t1 + t2 + t3);

        double distance = 6366000 * tt;
        return (Math.round(distance * 100.0) / 100.0);
    }

    public static String getDateByTimestamp(long timestamp, String format)
    {
        SimpleDateFormat formatter = new SimpleDateFormat(format);
        String dateString = formatter.format(new Date(timestamp));
        return dateString;
    }


    public static class DownloadImage extends AsyncTask<String, Void, Void>
    {

        Context context;

        public DownloadImage(Context context)
        {
            this.context = context;
        }

        @Override
        protected Void doInBackground(String... strings)
        {
            URL url = null;
            try
            {
                url = new URL(strings[0]);
            } catch (MalformedURLException e)
            {
                e.printStackTrace();
            }
            Bitmap bm = null;
            try
            {
                bm = BitmapFactory.decodeStream(url.openConnection()
                                                   .getInputStream());
            } catch (IOException e)
            {
                e.printStackTrace();
            }

            //Create Path to save Image
            File path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS + "/Society Connect/"); //Creates app specific folder

            if (!path.exists())
            {
                path.mkdirs();
            }

            File imageFile = new File(path, String.valueOf(System.currentTimeMillis()) + ".png"); // Imagename.png
            FileOutputStream out = null;
            try
            {
                out = new FileOutputStream(imageFile);
            } catch (FileNotFoundException e)
            {
                e.printStackTrace();
            }
            try
            {
                bm.compress(Bitmap.CompressFormat.PNG, 100, out); // Compress Image
                out.flush();
                out.close();
                // Tell the media scanner about the new file so that it is
                // immediately available to the user.
                MediaScannerConnection.scanFile(context, new String[]{imageFile.getAbsolutePath()}, null, new MediaScannerConnection.OnScanCompletedListener()
                {
                    public void onScanCompleted(String path, Uri uri)
                    {
                        // Log.i("ExternalStorage", "Scanned " + path + ":");
                        //    Log.i("ExternalStorage", "-> uri=" + uri);
                    }
                });
            } catch (Exception e)
            {
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid)
        {
            super.onPostExecute(aVoid);
            Toast.makeText(context, "Image Saved", Toast.LENGTH_SHORT)
                 .show();
        }
    }


    public static String convertTimeToText(long timestamp)
    {

        String convTime = null;

        String prefix = "";
        String suffix = "";

        //            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
//            Date pasTime = dateFormat.parse(dataDate);

//            Date nowTime = new Date();

        long dateDiff = System.currentTimeMillis() - timestamp;

        long second = TimeUnit.MILLISECONDS.toSeconds(dateDiff);
        long minute = TimeUnit.MILLISECONDS.toMinutes(dateDiff);
        long hour = TimeUnit.MILLISECONDS.toHours(dateDiff);
        long day = TimeUnit.MILLISECONDS.toDays(dateDiff);

        if (second < 60)
        {
            convTime = second + "s " + suffix;
        }
        else if (minute < 60)
        {
            convTime = minute + "m " + suffix;
        }
        else if (hour < 24)
        {
            convTime = hour + "h " + suffix;
        }
        else if (day >= 7)
        {
            if (day > 360)
            {
                convTime = (day / 360) + "y " + suffix;
            }
            else if (day > 30)
            {
                convTime = (day / 30) + "mon " + suffix;
            }
            else
            {
                convTime = (day / 7) + "w " + suffix;
            }
        }
        else if (day < 7)
        {
            convTime = day + "d " + suffix;
        }

        return convTime;
    }


    public static ArrayList<Chip> getChips(Context context, List<String> tags)
    {
        ArrayList<Chip> chips = new ArrayList<>();
        for (int i = 0; i < tags.size(); i++)
        {
            String tag = tags.get(i);
            Chip chip = new Chip(context);
            chip.setText(tag);
            chip.setCheckable(false);
            chips.add(chip);
        }

        return chips;
    }



    public static long getDateDiff(SimpleDateFormat format, String oldDate, String newDate) {
        try {
            return TimeUnit.DAYS.convert(format.parse(newDate).getTime() - format.parse(oldDate).getTime(), TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }


    public static String formatToYesterdayOrToday(long timestamp, String elseFormat)
    {
        Date dateTime = new Date(timestamp);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(dateTime);
        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DATE, -1);
        DateFormat timeFormatter = new SimpleDateFormat("hh:mma");

        if (calendar.get(Calendar.YEAR) == today.get(Calendar.YEAR) && calendar.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR))
        {
            return "Today";
        }
        else if (calendar.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) && calendar.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR))
        {
            return "Yesterday";
        }
        else
        {
            return getDateByTimestamp(timestamp, elseFormat);
        }
    }
}
