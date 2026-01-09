package dev.timetracker.Adapters;


import static dev.timetracker.Helpers.StaticConfig.*;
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

public class ProjectsAdapter extends RecyclerView.Adapter<ProjectsAdapter.ViewHolder> implements Filterable
{

    Context context;
    List<Project> projectsListFull;

    public ProjectsAdapter(Context context)
    {
        this.context = context;
        projectsListFull = new ArrayList<>(projectsList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType)
    {
        View layout = LayoutInflater.from(parent.getContext())
                                    .inflate(R.layout.item_layout_project, parent, false);
        return new ViewHolder(layout);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position)
    {
        Project project = projectsList.get(position);
        holder.title.setText(project.getName());
        holder.content_tv.setText(project.getDescription());

        String date = getDateByTimestamp(Long.parseLong(project.getId()), "yyyy-MM-dd");
        String time = getDateByTimestamp(Long.parseLong(project.getId()), "hh:mm:ss");

        holder.time_duration2.setText(date + " at " + time);

        String more = project.getName1()!=null? project.getName1() :"";
        String moreD = project.getDetails1()!=null? project.getDetails1():"";
        String more2 = project.getName2()!=null? project.getName2() :"";
        String moreD2 = project.getDetails2()!=null? project.getDetails2():"";
        String more3 = project.getName3()!=null? project.getName3() :"";
        String moreD3 = project.getDetails3()!=null? project.getDetails3():"";
        holder.name1.setText(more);
        holder.details1.setText(moreD);
        holder.name2.setText(more2);
        holder.details2.setText(moreD2);
        holder.name3.setText(more3);
        holder.details3.setText(moreD3);
        if (moreD.isEmpty()){
            holder.layout1.setVisibility(View.GONE);
        }
        if (moreD2.isEmpty()){
            holder.layout2.setVisibility(View.GONE);
        }
        if (moreD3.isEmpty()){
            holder.layout3.setVisibility(View.GONE);
        }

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
        return projectsList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder
    {

        TextView title, content_tv, time_duration2, name1, details1, name2, details2, name3, details3;
        LinearLayout rowFG, layout1, layout2, layout3;

        public ViewHolder(@NonNull View itemView)
        {
            super(itemView);
            name1 = itemView.findViewById(R.id.name1);
            name2 = itemView.findViewById(R.id.name2);
            name3 = itemView.findViewById(R.id.name3);
            details1 = itemView.findViewById(R.id.details1);
            details2 = itemView.findViewById(R.id.details2);
            details3 = itemView.findViewById(R.id.details3);
            layout1 = itemView.findViewById(R.id.details_layout1);
            layout2 = itemView.findViewById(R.id.details_layout2);
            layout3 = itemView.findViewById(R.id.details_layout3);
            title = itemView.findViewById(R.id.title2);
            content_tv = itemView.findViewById(R.id.content_tv2);
            time_duration2 = itemView.findViewById(R.id.time_duration2);
            rowFG = itemView.findViewById(R.id.rowFG);
        }
    }


    @Override
    public Filter getFilter()
    {
        return resultsFilter;
    }

    private Filter resultsFilter = new Filter()
    {
        @Override
        protected FilterResults performFiltering(CharSequence constraint)
        {

            List<Project> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0)
            {
                filteredList.addAll(projectsListFull);
            }
            else
            {
                String filterPattern = constraint.toString()
                                                 .toLowerCase()
                                                 .trim();

                for (Project project : projectsListFull)
                {
                    if (project.getName()
                               .toLowerCase()
                               .trim()
                               .startsWith(filterPattern.trim()) || project.getDescription()
                                                                           .toLowerCase()
                                                                           .trim()
                                                                           .startsWith(filterPattern.trim()))
                    {
                        filteredList.add(project);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;

            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results)
        {

            projectsList.clear();
            projectsList.addAll((ArrayList) results.values);
            notifyDataSetChanged();
        }
    };
}
