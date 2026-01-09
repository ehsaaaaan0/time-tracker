package dev.timetracker.Activities.Timer;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.graphics.Canvas;
import android.os.Bundle;
import android.widget.Toast;

import dev.timetracker.Adapters.DurationsAdapter;
import dev.timetracker.LocaleUtils;
import dev.timetracker.R;
import it.xabaras.android.recyclerview.swipedecorator.RecyclerViewSwipeDecorator;

public class CurrentTimerActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    private String project_id;

    public CurrentTimerActivity()
    {        LocaleUtils.updateConfig(this);

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_current_timer);

        recyclerView = findViewById(R.id.current_rv);
        project_id = getIntent().getStringExtra("project_id");
        if (project_id == null || project_id.isEmpty())
        {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT)
                 .show();
            return;
        }

        DurationsAdapter adapter = new DurationsAdapter(this, project_id);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        ItemTouchHelper touchHelper = new ItemTouchHelper(callback);
        touchHelper.attachToRecyclerView(recyclerView);

    }

    ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0,ItemTouchHelper.LEFT) {
        @Override
        public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {

            final int position = viewHolder.getAdapterPosition();
            // yhn pa bhai jan array pass karva ka item ko delete archive karva sakty hain

        }

        @Override
        public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {

            new RecyclerViewSwipeDecorator.Builder(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
                    .addBackgroundColor(ContextCompat.getColor(CurrentTimerActivity.this, R.color.bg_color))
                    .addSwipeLeftActionIcon(R.drawable.ic_delete)
                    .addActionIcon(R.drawable.ic_create)
                    .addActionIcon(R.drawable.ic_archive)
                    .create().decorate();


            super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
        }
    };

}