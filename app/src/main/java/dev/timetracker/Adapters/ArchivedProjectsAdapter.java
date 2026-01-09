package dev.timetracker.Adapters;


import static dev.timetracker.Helpers.StaticConfig.archivedProjectsList;
import static dev.timetracker.Helpers.StaticConfig.projectsList;
import static dev.timetracker.Helpers.Utils.getDateByTimestamp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import dev.timetracker.Activities.Timer.ProjectsDurationsActivity;
import dev.timetracker.Models.Project;
import dev.timetracker.R;

public class ArchivedProjectsAdapter extends RecyclerView.Adapter<ArchivedProjectsAdapter.ViewHolder>
{

    Context context;

    public ArchivedProjectsAdapter(Context context)
    {
        this.context = context;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View layout = LayoutInflater.from(parent.getContext())
                                    .inflate(R.layout.item_layout_project_archived, parent, false);
        return new ViewHolder(layout);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position)
    {
        Project project = archivedProjectsList.get(position);
        holder.title.setText(project.getName());
        holder.content_tv.setText(project.getDescription());

        String date = getDateByTimestamp(Long.parseLong(project.getId()), "yyyy-MM-dd");
        String time = getDateByTimestamp(Long.parseLong(project.getId()), "hh:mm:ss");

        holder.time_duration2.setText(date + " at " + time);

        holder.rowFG.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View view)
            {
                context.startActivity(new Intent(context, ProjectsDurationsActivity.class).putExtra("project_id", project.getId()));
            }
        });
    }

    @Override
    public int getItemCount()
    {
        return archivedProjectsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder
    {

        TextView title, content_tv, time_duration2;
        LinearLayout rowFG;

        public ViewHolder(@NonNull View itemView)
        {
            super(itemView);

            title = itemView.findViewById(R.id.title2);
            content_tv = itemView.findViewById(R.id.content_tv2);
            time_duration2 = itemView.findViewById(R.id.time_duration2);
            rowFG = itemView.findViewById(R.id.rowFG);
        }
    }


}
