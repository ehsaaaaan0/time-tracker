package dev.timetracker.Adapters;

import static dev.timetracker.Helpers.Utils.getChips;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import dev.timetracker.Helpers.StaticConfig;
import dev.timetracker.Helpers.Utils;
import dev.timetracker.Models.Duration;
import dev.timetracker.R;

public class DurationsAdapter extends RecyclerView.Adapter<DurationsAdapter.ViewHolder>
{

    Context context;
    String project_id;

    public DurationsAdapter(Context context, String project_id)
    {
        this.context = context;
        this.project_id = project_id;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View view = LayoutInflater.from(parent.getContext())
                                  .inflate(R.layout.item_layout_duration, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position)
    {
        Duration duration = StaticConfig.durationsMap.get(project_id).get(position);
        List<String> tags = duration.getTags();
        Log.d("statDate","StatdDate: "+duration.getStartDate());
        Log.d("endDate","endDatwe: "+duration.getEndDate());
        String seconds = Utils.secondsBetweenTimestampsString(duration.getStart_time(), duration.getEnd_time(), "#.#");
        SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
        String dateStart = formatter.format(new Date(duration.getStartDate()));
        String endDate = formatter.format(new Date(duration.getEndDate()));
        int diff = (int) Utils.getDateDiff(new SimpleDateFormat("dd/MM/yyyy"), dateStart,endDate);

        String[] split1 = seconds.split(":");
        String hours = split1[0]+"h ";
        String mins = split1[1]+"m ";
        String secs = split1[2]+"s";
        String d = diff+"d ";
        if (d.equals("0d ")){
            d = "";
        }
        if (hours.equals("00h ")){
            hours = "";
        }
        if (mins.equals("00m ")){
            mins="";
        }
        if (secs.equals("00s")){
            secs="";
        }
        holder.duration_tv.setText(d+""+hours+""+mins+""+secs);


        holder.date_tv.setText(Utils.formatToYesterdayOrToday(duration.getStartDate(), "yyyy-MM-dd"));
        holder.end_date.setText(Utils.formatToYesterdayOrToday(duration.getEndDate(), "yyyy-MM-dd"));
//        holder.duration_tv.setText(seconds.replaceAll(",", ".") + " sec");
        holder.start_time.setText(Utils.getDateByTimestamp(duration.getStart_time(), "kk:mm:ss"));
        holder.end_time.setText(Utils.getDateByTimestamp(duration.getEnd_time(), "kk:mm:ss"));
        holder.chip_group.removeAllViews();

        if (tags != null)
        {
            for (Chip chip : getChips(context, tags))
            {
                holder.chip_group.addView(chip);
            }
        }
        else
        {
            holder.chip_group.removeAllViews();
        }

        String location = duration.getLocation() != null ? duration.getLocation() : "";
        String des = duration.getText() != null ? duration.getText() : "";
        String more = duration.getName()!=null? duration.getName() :"";
        String moreD = duration.getDetails()!=null? duration.getDetails():"";
        String more2 = duration.getName2()!=null? duration.getName2() :"";
        String moreD2 = duration.getDetails2()!=null? duration.getDetails2():"";
        String more3 = duration.getName3()!=null? duration.getName3() :"";
        String moreD3 = duration.getDetails3()!=null? duration.getDetails3():"";

        holder.tv_location.setText(location);
        holder.tv_description.setText(des);
        holder.location_layout.setVisibility(location.isEmpty() ? View.GONE : View.VISIBLE);
        holder.text_layout.setVisibility(des.isEmpty() ? View.GONE : View.VISIBLE);
        holder.moreName.setText(more);
        holder.moreDetails.setText(moreD);
        holder.more_layout.setVisibility(more.isEmpty()?View.GONE : View.VISIBLE);
        holder.moreName2.setText(more2);
        holder.moreDetails2.setText(moreD2);
        holder.more_layout2.setVisibility(more2.isEmpty()?View.GONE : View.VISIBLE);
        holder.moreName3.setText(more3);
        holder.moreDetails3.setText(moreD3);
        holder.more_layout3.setVisibility(more3.isEmpty()?View.GONE : View.VISIBLE);

    }

    @Override
    public int getItemCount()
    {
        ArrayList<Duration> durations = StaticConfig.durationsMap.get(project_id);
        if (durations != null)
        {
            return durations.size();
        }
        return 0;
    }

    public class ViewHolder extends RecyclerView.ViewHolder
    {
        TextView date_tv,
                start_time,
                end_time,
                duration_tv, tv_location, tv_description, end_date, moreName, moreDetails,moreName2, moreDetails2,moreName3, moreDetails3;
        ChipGroup chip_group;
        LinearLayout location_layout, text_layout,more_layout,more_layout2,more_layout3;

        public ViewHolder(@NonNull View itemView)
        {
            super(itemView);

            more_layout = itemView.findViewById(R.id.more_layout);
            moreName = itemView.findViewById(R.id.text_More);
            moreDetails = itemView.findViewById(R.id.more_detials);
            more_layout2 = itemView.findViewById(R.id.more_layout2);
            moreName2 = itemView.findViewById(R.id.text_More2);
            moreDetails2 = itemView.findViewById(R.id.more_detials2);
            more_layout3 = itemView.findViewById(R.id.more_layout3);
            moreName3 = itemView.findViewById(R.id.text_More3);
            moreDetails3 = itemView.findViewById(R.id.more_detials3);
            date_tv = itemView.findViewById(R.id.start_date);
            end_date = itemView.findViewById(R.id.end_date);
            start_time = itemView.findViewById(R.id.start_time);
            end_time = itemView.findViewById(R.id.end_time);
            duration_tv = itemView.findViewById(R.id.duration_tv);
            chip_group = itemView.findViewById(R.id.chip_group);
            tv_location = itemView.findViewById(R.id.tv_location);
            tv_description = itemView.findViewById(R.id.tv_description);
            location_layout = itemView.findViewById(R.id.location_layout);
            text_layout = itemView.findViewById(R.id.text_layout);
        }
    }


}
